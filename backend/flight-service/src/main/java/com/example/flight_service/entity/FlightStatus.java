package com.example.flight_service.entity;

/**
 * D2 FIX: Type-safe enum for flight status values.
 * Stored as String in the database via @Enumerated(STRING).
 */
public enum FlightStatus {
    SCHEDULED,
    BOARDING,
    DEPARTED,
    ARRIVED,
    DELAYED,
    CANCELLED,
    COMPLETED
}
