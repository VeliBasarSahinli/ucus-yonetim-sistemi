package com.example.flight_archive_service;

import com.example.flight_archive_service.dto.FlightEventDTO;
import com.example.flight_archive_service.entity.FlightArchive;
import com.example.flight_archive_service.repository.FlightArchiveRepository;
import com.example.flight_archive_service.service.FlightArchiveService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class FlightArchiveServiceTest {

    @Mock
    private FlightArchiveRepository repository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private FlightArchiveService service;

    private FlightEventDTO eventDTO;

    @BeforeEach
    void setUp() {
        // Manually inject real ObjectMapper to avoid Mockito Inline issues with Java 25
        service = new FlightArchiveService(repository, objectMapper);

        eventDTO = new FlightEventDTO();
        eventDTO.setEventId(UUID.randomUUID());
        eventDTO.setFlightId(100L);
        eventDTO.setEventType("CREATED");
        eventDTO.setCreatedAt(Instant.now());
        eventDTO.setProducer("test-producer");
        // Use a Map instead of new Object() so Jackson can serialize it
        java.util.Map<String, String> payload = new java.util.HashMap<>();
        payload.put("key", "value");
        eventDTO.setPayload(payload);
    }

    @Test
    @SuppressWarnings("null")
    void shouldArchiveEvent_WhenEventIsNew() {
        // Arrange
        when(repository.existsByEventId(eventDTO.getEventId().toString())).thenReturn(false);

        // Act
        service.archiveEvent(eventDTO);

        // Assert
        ArgumentCaptor<FlightArchive> flightArchiveCaptor = ArgumentCaptor.forClass(FlightArchive.class);
        verify(repository, times(1)).save(flightArchiveCaptor.capture());
    }

    @Test
    void shouldNotArchiveEvent_WhenEventIsDuplicate() {
        // Arrange
        when(repository.existsByEventId(eventDTO.getEventId().toString())).thenReturn(true);

        // Act
        service.archiveEvent(eventDTO);

        // Assert
        verify(repository, times(1)).existsByEventId(eventDTO.getEventId().toString());
        verifyNoMoreInteractions(repository);
    }
}
