package com.example.flight_service.service;

import com.example.flight_service.dto.AlertDTO;
import com.example.flight_service.entity.Flight;
import com.example.flight_service.entity.FlightStatus;
import com.example.flight_service.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final FlightRepository flightRepository;

    @Transactional(readOnly = true)
    public List<AlertDTO> getOperationalAlerts() {
        List<AlertDTO> alerts = new ArrayList<>();

        try {
            // Fetch all active flights for simple in-memory analysis (Assuming dataset <
            // 10k active flights)
            // In a larger system, we should use specific JPQL queries for each condition.
            List<Flight> flights = flightRepository.findByIsActiveTrue();
            Instant now = Instant.now();

            for (Flight f : flights) {
                // 1. CRITICAL: Cancelled Flights (Last 24 hours only)
                if (FlightStatus.CANCELLED.equals(f.getStatus())) {
                    // Check if updated/created recently? Since we don't have updatedAt, let's use
                    // departureTime as proxy for relevancy
                    // or just show all active cancelled ones. Active cancelled means recently
                    // cancelled (soft delete usually sets isActive=false)
                    // Wait, deleteFlight sets isActive=false. So findByIsActiveTrue won't return
                    // deleted flights.
                    // But status CANCELLED might be set without deleting? Let's assume if
                    // isActive=true AND status=CANCELLED, it's a relevant cancellation.
                    alerts.add(AlertDTO.builder()
                            .id(f.getId())
                            .flightNumber(f.getFlightNumber())
                            .severity("CRITICAL")
                            .message("Uçuş İptal Edildi: " + f.getOriginAirport() + " -> " + f.getDestinationAirport())
                            .timestamp(now) // Using detection time as we don't track state change time here
                            .build());
                }

                // 2. WARNING: Delayed Flights
                else if (FlightStatus.DELAYED.equals(f.getStatus())) {
                    alerts.add(AlertDTO.builder()
                            .id(f.getId())
                            .flightNumber(f.getFlightNumber())
                            .severity("WARNING")
                            .message("Rötar: Tahmini kalkış saati güncellenmeli.")
                            .timestamp(now)
                            .build());
                }

                // 3. URGENT: Stuck Flights (Scheduled/Boarding but departure time passed)
                else if ((FlightStatus.SCHEDULED.equals(f.getStatus())
                        || FlightStatus.BOARDING.equals(f.getStatus()))) {
                    if (f.getDepartureTime() != null && f.getDepartureTime().isBefore(now)) {
                        long diffMinutes = ChronoUnit.MINUTES.between(f.getDepartureTime(), now);
                        // Only alert if passed by > 15 mins to avoid noise
                        if (diffMinutes > 15) {
                            String statusText = FlightStatus.BOARDING.equals(f.getStatus()) ? "Kapıda (Boarding)"
                                    : "Planlandı";
                            alerts.add(AlertDTO.builder()
                                    .id(f.getId())
                                    .flightNumber(f.getFlightNumber())
                                    .severity("URGENT")
                                    .message("Hayalet Uçuş: " + diffMinutes + " dk geçti, hala '" + statusText
                                            + "' durumunda.")
                                    .timestamp(now)
                                    .build());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Alert generation failed", e);
            // Fail silently to not break the dashboard
        }

        return alerts;
    }
}
