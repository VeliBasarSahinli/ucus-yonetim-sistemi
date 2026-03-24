package com.example.flight_archive_service.dto;

import java.time.Instant;
import java.util.UUID;
import lombok.Data;

@Data
public class FlightEventDTO {
    private UUID eventId;
    private Long flightId;
    private String eventType;
    private Object payload;
    private Instant createdAt;
    private String producer;
}
// Trigger IDE re-indexing
