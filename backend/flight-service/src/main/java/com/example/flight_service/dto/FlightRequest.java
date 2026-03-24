package com.example.flight_service.dto;

import lombok.Data;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.Instant;
import java.time.LocalDate;

@Data
public class FlightRequest {

    @Pattern(regexp = "^[A-Z]{2}\\d{1,4}$", message = "Uçuş numarası AA9999 formatında olmalı (Örn: TK1903)")
    @NotNull(message = "Uçuş numarası boş olamaz")
    private String flightNumber;

    @NotNull(message = "Kalkış havaalanı boş olamaz")
    private String originAirport;

    @NotNull(message = "Varış havaalanı boş olamaz")
    private String destinationAirport;

    @NotNull(message = "Havayolu kodu boş olamaz")
    private String airlineCode;

    @NotNull(message = "Uçak tipi boş olamaz")
    private String aircraftType;

    @FutureOrPresent(message = "Uçuş tarihi bugün veya gelecekte olmalıdır")
    @NotNull(message = "Uçuş tarihi boş olamaz")
    private LocalDate flightDate;

    @NotNull(message = "Uçuş tipi boş olamaz")
    private String flightType;

    @NotNull(message = "Kalkış saati boş olamaz")
    private Instant departureTime;

    @NotNull(message = "Varış saati boş olamaz")
    private Instant arrivalTime;

    @jakarta.validation.constraints.Pattern(regexp = "SCHEDULED|BOARDING|DEPARTED|ARRIVED|DELAYED|CANCELLED", message = "Geçersiz uçuş durumu. Geçerli değerler: SCHEDULED, BOARDING, DEPARTED, ARRIVED, DELAYED, CANCELLED")
    private String status;

}
