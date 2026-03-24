package com.example.flight_service.exception;

public class FlightNotFoundException extends RuntimeException {

    public FlightNotFoundException(Long id) {
        super("Uçuş bulunamadı. ID: " + id);
    }

    public FlightNotFoundException(String message) {
        super(message);
    }
}
