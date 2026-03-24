package com.example.flight_service.service;

import com.example.flight_service.dto.FlightRequest;
import com.example.flight_service.entity.Flight;
import com.example.flight_service.event.EventType;
import com.example.flight_service.exception.FlightNotFoundException;
import com.example.flight_service.exception.ReferenceNotFoundException;
import com.example.flight_service.repository.FlightRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FlightService Unit Tests")
@SuppressWarnings("null")
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private OutboxService outboxService;

    @Mock
    private ReferenceDataClient referenceDataClient;

    @InjectMocks
    private FlightService flightService;

    private FlightRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new FlightRequest();
        validRequest.setFlightNumber("TK1903");
        validRequest.setAirlineCode("TK");
        validRequest.setOriginAirport("IST");
        validRequest.setDestinationAirport("ESB");
        validRequest.setAircraftType("B738");
        validRequest.setFlightType("J");
        validRequest.setFlightDate(LocalDate.now().plusDays(1));
        validRequest.setDepartureTime(Instant.now().plus(1, ChronoUnit.DAYS));
        validRequest.setArrivalTime(Instant.now().plus(1, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS));
    }

    // ─────────── CREATE TESTS ───────────

    @Nested
    @DisplayName("createFlight()")
    class CreateFlightTests {

        @Test
        @DisplayName("Tüm validasyonlar geçtiğinde uçuş başarıyla oluşturulmalı")
        void shouldCreateFlightSuccessfully() {
            // given
            stubAllReferencesValid();
            Flight savedFlight = buildFlightFromRequest(1L);
            when(flightRepository.save(any(Flight.class))).thenReturn(savedFlight);

            // when
            Flight result = flightService.createFlight(validRequest);

            // then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFlightNumber()).isEqualTo("TK1903");
            assertThat(result.getStatus()).isEqualTo(com.example.flight_service.entity.FlightStatus.SCHEDULED);
            assertThat(result.getIsActive()).isTrue();

            verify(flightRepository).save(any(Flight.class));
            verify(outboxService).saveEvent(eq("flight.events"), eq("1"), eq("CREATED"), any());
        }

        @Test
        @DisplayName("Geçersiz havayolu kodu ile uçuş oluşturulamamalı")
        void shouldThrowWhenAirlineInvalid() {
            when(referenceDataClient.validateAirline("TK")).thenReturn(false);

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(ReferenceNotFoundException.class)
                    .hasMessageContaining("Havayolu Kodu");

            verify(flightRepository, never()).save(any());
            verify(outboxService, never()).saveEvent(anyString(), anyString(), anyString(), any());
        }

        @Test
        @DisplayName("Geçersiz kalkış meydanı ile uçuş oluşturulamamalı")
        void shouldThrowWhenOriginInvalid() {
            when(referenceDataClient.validateAirline("TK")).thenReturn(true);
            when(referenceDataClient.validateStation("IST")).thenReturn(false);

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(ReferenceNotFoundException.class)
                    .hasMessageContaining("Kalkış Meydanı");
        }

        @Test
        @DisplayName("Geçersiz varış meydanı ile uçuş oluşturulamamalı")
        void shouldThrowWhenDestinationInvalid() {
            when(referenceDataClient.validateAirline("TK")).thenReturn(true);
            when(referenceDataClient.validateStation("IST")).thenReturn(true);
            when(referenceDataClient.validateStation("ESB")).thenReturn(false);

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(ReferenceNotFoundException.class)
                    .hasMessageContaining("Varış Meydanı");
        }

        @Test
        @DisplayName("Geçersiz uçak tipi ile uçuş oluşturulamamalı")
        void shouldThrowWhenAircraftInvalid() {
            when(referenceDataClient.validateAirline("TK")).thenReturn(true);
            when(referenceDataClient.validateStation(anyString())).thenReturn(true);
            when(referenceDataClient.validateAircraft("B738")).thenReturn(false);

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(ReferenceNotFoundException.class)
                    .hasMessageContaining("Uçak Tipi");
        }

        @Test
        @DisplayName("Geçersiz uçuş tipi ile uçuş oluşturulamamalı")
        void shouldThrowWhenFlightTypeInvalid() {
            when(referenceDataClient.validateAirline("TK")).thenReturn(true);
            when(referenceDataClient.validateStation(anyString())).thenReturn(true);
            when(referenceDataClient.validateAircraft("B738")).thenReturn(true);
            when(referenceDataClient.validateFlightType("J")).thenReturn(false);

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(ReferenceNotFoundException.class)
                    .hasMessageContaining("Uçuş Tipi");
        }

        @Test
        @DisplayName("Kalkış ve varış meydanı aynı olduğunda hata fırlatılmalı")
        void shouldThrowWhenSameOriginAndDestination() {
            validRequest.setDestinationAirport("IST"); // Origin ile aynı

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("aynı olamaz");
        }

        @Test
        @DisplayName("Varış saati kalkış saatinden önce olduğunda hata fırlatılmalı")
        void shouldThrowWhenArrivalBeforeDeparture() {
            validRequest.setArrivalTime(validRequest.getDepartureTime().minus(1, ChronoUnit.HOURS));

            assertThatThrownBy(() -> flightService.createFlight(validRequest))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("önce olamaz");
        }

        @Test
        @DisplayName("Uçuş oluşturulduğunda Kafka event yayınlanmalı")
        void shouldPublishKafkaEventOnCreate() {
            stubAllReferencesValid();
            Flight savedFlight = buildFlightFromRequest(1L);
            when(flightRepository.save(any(Flight.class))).thenReturn(savedFlight);

            flightService.createFlight(validRequest);

            verify(outboxService).saveEvent(eq("flight.events"), eq("1"), eq("CREATED"), argThat(event -> {
                if (event instanceof com.example.flight_service.event.FlightEvent fe) {
                    return fe.getEventType() == EventType.CREATED
                            && fe.getFlightId().equals(1L);
                }
                return false;
            }));
        }
    }

    // ─────────── READ TESTS ───────────

    @Nested
    @DisplayName("getById()")
    class GetByIdTests {

        @Test
        @DisplayName("Mevcut uçuş ID ile başarıyla getirilmeli")
        void shouldReturnFlightById() {
            Flight flight = buildFlightFromRequest(1L);
            when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

            Flight result = flightService.getById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFlightNumber()).isEqualTo("TK1903");
        }

        @Test
        @DisplayName("Olmayan ID ile FlightNotFoundException fırlatılmalı")
        void shouldThrowWhenFlightNotFound() {
            when(flightRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> flightService.getById(999L))
                    .isInstanceOf(FlightNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    // ─────────── UPDATE TESTS ───────────

    @Nested
    @DisplayName("updateFlight()")
    class UpdateFlightTests {

        @Test
        @DisplayName("Mevcut uçuş başarıyla güncellenmeli")
        void shouldUpdateFlightSuccessfully() {
            Flight existingFlight = buildFlightFromRequest(1L);
            stubAllReferencesValid();
            when(flightRepository.findById(1L)).thenReturn(Optional.of(existingFlight));
            when(flightRepository.save(any(Flight.class))).thenReturn(existingFlight);

            validRequest.setFlightNumber("TK1904");
            Flight result = flightService.updateFlight(1L, validRequest);

            assertThat(result).isNotNull();
            verify(outboxService).saveEvent(eq("flight.events"), eq("1"), eq("UPDATED"), any());
        }

        @Test
        @DisplayName("Olmayan uçuş güncellenmeye çalışıldığında hata fırlatılmalı")
        void shouldThrowWhenUpdatingNonExistentFlight() {
            when(flightRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> flightService.updateFlight(999L, validRequest))
                    .isInstanceOf(FlightNotFoundException.class);
        }
    }

    // ─────────── DELETE TESTS ───────────

    @Nested
    @DisplayName("deleteFlight()")
    class DeleteFlightTests {

        @Test
        @DisplayName("Uçuş soft delete ile iptal edilmeli")
        void shouldSoftDeleteFlight() {
            Flight flight = buildFlightFromRequest(1L);
            when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

            flightService.deleteFlight(1L);

            ArgumentCaptor<Flight> captor = ArgumentCaptor.forClass(Flight.class);
            verify(flightRepository).save(captor.capture());

            Flight deletedFlight = captor.getValue();
            assertThat(deletedFlight.getIsActive()).isFalse();
            assertThat(deletedFlight.getStatus()).isEqualTo(com.example.flight_service.entity.FlightStatus.CANCELLED);
        }

        @Test
        @DisplayName("Silindiğinde CANCELLED event yayınlanmalı")
        void shouldPublishCancelledEvent() {
            Flight flight = buildFlightFromRequest(1L);
            when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

            flightService.deleteFlight(1L);

            verify(outboxService).saveEvent(eq("flight.events"), eq("1"), eq("CANCELLED"), argThat(event -> {
                if (event instanceof com.example.flight_service.event.FlightEvent fe) {
                    return fe.getEventType() == EventType.CANCELLED;
                }
                return false;
            }));
        }

        @Test
        @DisplayName("Olmayan uçuş silinmeye çalışıldığında hata fırlatılmalı")
        void shouldThrowWhenDeletingNonExistentFlight() {
            when(flightRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> flightService.deleteFlight(999L))
                    .isInstanceOf(FlightNotFoundException.class);
        }
    }

    // ─────────── HELPER METHODS ───────────

    private void stubAllReferencesValid() {
        when(referenceDataClient.validateAirline(anyString())).thenReturn(true);
        when(referenceDataClient.validateStation(anyString())).thenReturn(true);
        when(referenceDataClient.validateAircraft(anyString())).thenReturn(true);
        when(referenceDataClient.validateFlightType(anyString())).thenReturn(true);
    }

    private Flight buildFlightFromRequest(Long id) {
        Flight flight = new Flight();
        flight.setId(id);
        flight.setFlightNumber(validRequest.getFlightNumber());
        flight.setOriginAirport(validRequest.getOriginAirport());
        flight.setDestinationAirport(validRequest.getDestinationAirport());
        flight.setAirlineCode(validRequest.getAirlineCode());
        flight.setAircraftType(validRequest.getAircraftType());
        flight.setFlightDate(validRequest.getFlightDate());
        flight.setFlightType(validRequest.getFlightType());
        flight.setDepartureTime(validRequest.getDepartureTime());
        flight.setArrivalTime(validRequest.getArrivalTime());
        flight.setStatus(com.example.flight_service.entity.FlightStatus.SCHEDULED);
        flight.setIsActive(true);
        return flight;
    }
}
