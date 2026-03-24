package com.example.flight_service.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class AlertDTO {
    private Long id; // Flight ID to link back
    private String flightNumber; // For display
    private String severity; // CRITICAL, WARNING, URGENT
    private String message; // User friendly message
    private Instant timestamp; // Detection time
}
