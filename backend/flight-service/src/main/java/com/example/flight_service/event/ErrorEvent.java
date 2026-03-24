package com.example.flight_service.event;

import lombok.Data;
import java.time.Instant;

@Data // Lombok mucizesi: Getter/Setter yazmamıza gerek kalmaz
public class ErrorEvent {
    private String message;
    private int status;
    private String serviceName;
    private Instant timestamp;
}