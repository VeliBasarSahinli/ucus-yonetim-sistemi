package com.example.flight_service.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "flights", uniqueConstraints = {
        @UniqueConstraint(name = "uk_flight_number_date", columnNames = { "flight_number", "flight_date" })
})
@Data
@EqualsAndHashCode(callSuper = true)
public class Flight extends BaseEntity {

    // Örn: TK1920
    @Column(name = "flight_number", nullable = false)
    private String flightNumber;

    // Örn: IST, SAW (ICAO Kodları)
    @Column(name = "origin_airport", nullable = false)
    private String originAirport;

    // Örn: JFK, LHR
    @Column(name = "destination_airport", nullable = false)
    private String destinationAirport;

    // Örn: TK (THY), LH (Lufthansa)
    @Column(name = "airline_code", nullable = false)
    private String airlineCode;

    // Örn: B737, A320
    @Column(name = "aircraft_type", nullable = false)
    private String aircraftType;

    // Örn: 2024-06-01 (Uçuş Tarihi - Yeni Alan)
    @Column(name = "flight_date", nullable = false)
    private LocalDate flightDate;

    // Örn: J (Jet), P (Pervaneli) - Yeni Alan
    @Column(name = "flight_type", nullable = false)
    private String flightType;

    // Örn: 2024-06-01T10:00:00Z
    @Column(name = "departure_time", nullable = false)
    private Instant departureTime;

    // Örn: 2024-06-01T14:30:00Z
    @Column(name = "arrival_time", nullable = false)
    private Instant arrivalTime;

    // Örn: SCHEDULED, CANCELLED, DELAYED
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FlightStatus status;

}
