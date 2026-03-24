package com.example.reference_manager.event;

import lombok.Data;
import java.time.Instant;

@Data
public class ErrorEvent {

    private String message;
    private int status;
    private String serviceName;
    private Instant timestamp;
}
