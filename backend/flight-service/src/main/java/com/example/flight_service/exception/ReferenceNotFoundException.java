package com.example.flight_service.exception;

public class ReferenceNotFoundException extends RuntimeException {

    public ReferenceNotFoundException(String message) {
        super(message);
    }
}
