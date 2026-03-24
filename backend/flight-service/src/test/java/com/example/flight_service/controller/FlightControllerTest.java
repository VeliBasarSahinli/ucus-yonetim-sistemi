package com.example.flight_service.controller;

import com.example.flight_service.dto.FlightRequest;
import com.example.flight_service.entity.Flight;
import com.example.flight_service.exception.FlightNotFoundException;
import com.example.flight_service.exception.GlobalExceptionHandler;
import com.example.flight_service.exception.ReferenceNotFoundException;
import com.example.flight_service.service.FlightService;
import com.example.flight_service.service.KafkaProducerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FlightController Unit Tests")
@SuppressWarnings("null")
class FlightControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private FlightService flightService;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @InjectMocks
    private FlightController flightController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(flightController)
                .setControllerAdvice(new GlobalExceptionHandler(kafkaProducerService))
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    private FlightRequest buildValidRequest() {
        FlightRequest req = new FlightRequest();
        req.setFlightNumber("TK1903");
        req.setAirlineCode("TK");
        req.setOriginAirport("IST");
        req.setDestinationAirport("ESB");
        req.setAircraftType("B738");
        req.setFlightType("J");
        req.setFlightDate(LocalDate.now().plusDays(1));
        req.setDepartureTime(Instant.now().plus(1, ChronoUnit.DAYS));
        req.setArrivalTime(Instant.now().plus(1, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS));
        return req;
    }

    private Flight buildFlight(Long id) {
        Flight f = new Flight();
        f.setId(id);
        f.setFlightNumber("TK1903");
        f.setAirlineCode("TK");
        f.setOriginAirport("IST");
        f.setDestinationAirport("ESB");
        f.setAircraftType("B738");
        f.setFlightType("J");
        f.setFlightDate(LocalDate.now().plusDays(1));
        f.setDepartureTime(Instant.now().plus(1, ChronoUnit.DAYS));
        f.setArrivalTime(Instant.now().plus(1, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS));
        f.setStatus(com.example.flight_service.entity.FlightStatus.SCHEDULED);
        f.setIsActive(true);
        return f;
    }

    // ─────────── POST /api/flights ───────────

    @Nested
    @DisplayName("POST /api/flights")
    class CreateTests {

        @Test
        @DisplayName("201 CREATED — geçerli istek ile uçuş oluşturulmalı")
        void shouldReturn201WhenValid() throws Exception {
            FlightRequest req = buildValidRequest();
            Flight saved = buildFlight(1L);
            when(flightService.createFlight(any(FlightRequest.class))).thenReturn(saved);

            mockMvc.perform(post("/api/flights")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.flightNumber").value("TK1903"));
        }

        @Test
        @DisplayName("400 BAD REQUEST — boş flightNumber")
        void shouldReturn400WhenFlightNumberNull() throws Exception {
            FlightRequest req = buildValidRequest();
            req.setFlightNumber(null);

            mockMvc.perform(post("/api/flights")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("400 BAD REQUEST — yanlış formatlı flightNumber")
        void shouldReturn400WhenFlightNumberInvalidFormat() throws Exception {
            FlightRequest req = buildValidRequest();
            req.setFlightNumber("tk1903"); // küçük harf — regex'e uymuyor

            mockMvc.perform(post("/api/flights")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("400 BAD REQUEST — geçersiz referans verisi")
        void shouldReturn400WhenReferenceInvalid() throws Exception {
            FlightRequest req = buildValidRequest();
            when(flightService.createFlight(any(FlightRequest.class)))
                    .thenThrow(new ReferenceNotFoundException("Geçersiz Havayolu Kodu: XX"));

            mockMvc.perform(post("/api/flights")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ─────────── GET /api/flights ───────────

    @Nested
    @DisplayName("GET /api/flights")
    class GetAllTests {

        @Test
        @DisplayName("200 OK — tüm uçuşlar getirilmeli")
        void shouldReturn200WithFlights() throws Exception {
            when(flightService.getAllFlights()).thenReturn(List.of(buildFlight(1L), buildFlight(2L)));

            mockMvc.perform(get("/api/flights"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }

    // ─────────── GET /api/flights/{id} ───────────

    @Nested
    @DisplayName("GET /api/flights/{id}")
    class GetByIdTests {

        @Test
        @DisplayName("200 OK — uçuş ID ile getirilmeli")
        void shouldReturn200WhenFound() throws Exception {
            when(flightService.getById(1L)).thenReturn(buildFlight(1L));

            mockMvc.perform(get("/api/flights/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.flightNumber").value("TK1903"));
        }

        @Test
        @DisplayName("404 NOT FOUND — olmayan uçuş")
        void shouldReturn404WhenNotFound() throws Exception {
            when(flightService.getById(999L)).thenThrow(new FlightNotFoundException(999L));

            mockMvc.perform(get("/api/flights/999"))
                    .andExpect(status().isNotFound());
        }
    }

    // ─────────── PUT /api/flights/{id} ───────────

    @Nested
    @DisplayName("PUT /api/flights/{id}")
    class UpdateTests {

        @Test
        @DisplayName("200 OK — uçuş başarıyla güncellenmeli")
        void shouldReturn200WhenUpdated() throws Exception {
            FlightRequest req = buildValidRequest();
            Flight updated = buildFlight(1L);
            when(flightService.updateFlight(eq(1L), any(FlightRequest.class))).thenReturn(updated);

            mockMvc.perform(put("/api/flights/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("404 NOT FOUND — olmayan uçuş güncellenememeli")
        void shouldReturn404WhenUpdatingNonExistent() throws Exception {
            FlightRequest req = buildValidRequest();
            when(flightService.updateFlight(eq(999L), any(FlightRequest.class)))
                    .thenThrow(new FlightNotFoundException(999L));

            mockMvc.perform(put("/api/flights/999")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }
    }

    // ─────────── DELETE /api/flights/{id} ───────────

    @Nested
    @DisplayName("DELETE /api/flights/{id}")
    class DeleteTests {

        @Test
        @DisplayName("204 NO CONTENT — uçuş başarıyla silinmeli")
        void shouldReturn204WhenDeleted() throws Exception {
            doNothing().when(flightService).deleteFlight(1L);

            mockMvc.perform(delete("/api/flights/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("404 NOT FOUND — olmayan uçuş silinemez")
        void shouldReturn404WhenDeletingNonExistent() throws Exception {
            doThrow(new FlightNotFoundException(999L)).when(flightService).deleteFlight(999L);

            mockMvc.perform(delete("/api/flights/999"))
                    .andExpect(status().isNotFound());
        }
    }
}
