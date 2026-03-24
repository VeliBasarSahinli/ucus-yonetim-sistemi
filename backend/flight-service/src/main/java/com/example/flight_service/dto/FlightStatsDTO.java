package com.example.flight_service.dto;

import java.time.LocalDate;

public interface FlightStatsDTO {
    LocalDate getFlightDate();

    Long getCount();

    Long getScheduled();

    Long getCompleted();

    Long getDelayed();
}
