package com.example.reference_manager.service;

import com.example.reference_manager.event.EventType;
import com.example.reference_manager.event.ReferenceEvent;
import com.example.reference_manager.exception.ResourceNotFoundException;
import com.example.reference_manager.model.Airline;
import com.example.reference_manager.repository.AirlineRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AirlineService Unit Tests")
@SuppressWarnings("null")
class AirlineServiceTest {

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private AirlineService airlineService;

    private Airline testAirline;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        testAirline = new Airline();
        testAirline.setId(1L);
        testAirline.setIcao("THY");
        testAirline.setIata("TK");
        testAirline.setName("Turkish Airlines");
        testAirline.setIsActive(true);
    }

    // ─────────── CREATE / UPSERT TESTS ───────────

    @Nested
    @DisplayName("createAirline() — Upsert Logic")
    class CreateAirlineTests {

        @Test
        @DisplayName("Yeni havayolu başarıyla oluşturulmalı")
        void shouldCreateNewAirline() {
            when(airlineRepository.findByIata("TK")).thenReturn(Optional.empty());
            when(airlineRepository.save(any(Airline.class))).thenReturn(testAirline);

            Airline result = airlineService.createAirline(testAirline);

            assertThat(result).isNotNull();
            assertThat(result.getIata()).isEqualTo("TK");
            verify(airlineRepository).save(any(Airline.class));
            verify(valueOperations).set(eq("ref:airline:TK"), any(Airline.class), any(Duration.class));
            verify(kafkaProducerService).sendMessage(any(ReferenceEvent.class));
        }

        @Test
        @DisplayName("Mevcut IATA kodu ile upsert yapılmalı")
        void shouldUpsertExistingAirline() {
            Airline existingAirline = new Airline();
            existingAirline.setId(1L);
            existingAirline.setIata("TK");
            existingAirline.setName("Old Name");
            existingAirline.setIsActive(true);

            when(airlineRepository.findByIata("TK")).thenReturn(Optional.of(existingAirline));
            when(airlineRepository.save(any(Airline.class))).thenReturn(testAirline);

            Airline result = airlineService.createAirline(testAirline);

            assertThat(result).isNotNull();
            verify(airlineRepository).save(any(Airline.class));
        }

        @Test
        @DisplayName("Redis yazım hatası servisi engellememeli")
        void shouldNotFailWhenRedisWriteFails() {
            when(airlineRepository.findByIata("TK")).thenReturn(Optional.empty());
            when(airlineRepository.save(any(Airline.class))).thenReturn(testAirline);
            doThrow(new RuntimeException("Redis down")).when(valueOperations)
                    .set(anyString(), any(), any(Duration.class));

            // Redis hatası olsa bile airline kaydedilmeli
            assertThatCode(() -> airlineService.createAirline(testAirline))
                    .doesNotThrowAnyException();
        }
    }

    // ─────────── READ TESTS ───────────

    @Nested
    @DisplayName("getById() & getByIata()")
    class ReadTests {

        @Test
        @DisplayName("ID ile havayolu başarıyla getirilmeli")
        void shouldReturnAirlineById() {
            when(airlineRepository.findById(1L)).thenReturn(Optional.of(testAirline));

            Airline result = airlineService.getById(1L);

            assertThat(result.getIata()).isEqualTo("TK");
        }

        @Test
        @DisplayName("Olmayan ID ile ResourceNotFoundException fırlatılmalı")
        void shouldThrowWhenAirlineNotFoundById() {
            when(airlineRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> airlineService.getById(999L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("IATA kodu ile havayolu başarıyla getirilmeli")
        void shouldReturnAirlineByIata() {
            when(airlineRepository.findByIata("TK")).thenReturn(Optional.of(testAirline));

            Airline result = airlineService.getByIata("TK");

            assertThat(result.getName()).isEqualTo("Turkish Airlines");
        }

        @Test
        @DisplayName("Olmayan IATA kodu ile ResourceNotFoundException fırlatılmalı")
        void shouldThrowWhenAirlineNotFoundByIata() {
            when(airlineRepository.findByIata("XX")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> airlineService.getByIata("XX"))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Tüm havayolları başarıyla getirilmeli")
        void shouldReturnAllAirlines() {
            when(airlineRepository.findAll()).thenReturn(List.of(testAirline));

            List<Airline> result = airlineService.getAllAirlines();

            assertThat(result).hasSize(1);
        }
    }

    // ─────────── DELETE TESTS ───────────

    @Nested
    @DisplayName("deleteAirline()")
    class DeleteTests {

        @Test
        @DisplayName("Havayolu soft delete ile silinmeli")
        void shouldSoftDeleteAirline() {
            when(airlineRepository.findById(1L)).thenReturn(Optional.of(testAirline));

            airlineService.deleteAirline(1L);

            ArgumentCaptor<Airline> captor = ArgumentCaptor.forClass(Airline.class);
            verify(airlineRepository).save(captor.capture());
            assertThat(captor.getValue().getIsActive()).isFalse();

            verify(redisTemplate).delete("ref:airline:TK");
            verify(kafkaProducerService).sendMessage(any(ReferenceEvent.class));
        }

        @Test
        @DisplayName("Silindiğinde DELETED event yayınlanmalı")
        void shouldPublishDeletedEvent() {
            when(airlineRepository.findById(1L)).thenReturn(Optional.of(testAirline));

            airlineService.deleteAirline(1L);

            ArgumentCaptor<ReferenceEvent> eventCaptor = ArgumentCaptor.forClass(ReferenceEvent.class);
            verify(kafkaProducerService).sendMessage(eventCaptor.capture());
            assertThat(eventCaptor.getValue().getEventType()).isEqualTo(EventType.DELETED);
        }
    }
}
