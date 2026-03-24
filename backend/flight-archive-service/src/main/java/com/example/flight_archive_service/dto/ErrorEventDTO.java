package com.example.flight_archive_service.dto;

import lombok.Data;
import java.time.Instant;

@Data
public class ErrorEventDTO {
    private String message;
    private int status;
    private String serviceName;
    private Instant timestamp;
}
