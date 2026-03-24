package com.example.flight_service.scheduler;

import com.example.flight_service.entity.Flight;
import com.example.flight_service.entity.FlightStatus;
import com.example.flight_service.event.EventType;
import com.example.flight_service.event.FlightEvent;
import com.example.flight_service.repository.FlightRepository;
import com.example.flight_service.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class FlightStatusScheduler {

    private final FlightRepository flightRepository;
    private final OutboxService outboxService;

    /**
     * Her dakika çalışır.
     * Uçuş durumlarını zamana göre günceller.
     */
    @Scheduled(fixedRate = 60000) // 1 dakika
    @Transactional
    public void updateFlightStatuses() {
        log.info("Uçuş durumu kontrolü başlatılıyor...");
        Instant now = Instant.now();

        // 1. SCHEDULED/BOARDING -> DEPARTED
        // Kalkış saati geçmiş ama hala kalkmamış uçaklar
        List<Flight> departingFlights = flightRepository.findByStatusInAndDepartureTimeBefore(
                List.of(FlightStatus.SCHEDULED, FlightStatus.BOARDING), now);

        for (Flight flight : departingFlights) {
            log.info("Uçuş kalktı olarak işaretleniyor: {}", flight.getFlightNumber());
            updateStatus(flight, FlightStatus.DEPARTED, EventType.UPDATED);
        }

        // 2. DEPARTED/DELAYED -> ARRIVED
        // Varış saati geçmiş ama hala havada olan uçaklar
        List<Flight> arrivingFlights = flightRepository.findByStatusInAndArrivalTimeBefore(
                List.of(FlightStatus.DEPARTED, FlightStatus.DELAYED), now);

        for (Flight flight : arrivingFlights) {
            log.info("Uçuş vardı olarak işaretleniyor: {}", flight.getFlightNumber());
            updateStatus(flight, FlightStatus.ARRIVED, EventType.UPDATED);
        }

        // 3. ARRIVED -> COMPLETED
        // Varıştan 30 dakika geçmiş uçaklar tamamlandı sayılır
        Instant thirtyMinutesAgo = now.minus(30, ChronoUnit.MINUTES);
        List<Flight> completedFlights = flightRepository.findByStatusInAndArrivalTimeBefore(
                List.of(FlightStatus.ARRIVED), thirtyMinutesAgo);

        for (Flight flight : completedFlights) {
            log.info("Uçuş tamamlandı (arşivlenebilir) olarak işaretleniyor: {}", flight.getFlightNumber());
            updateStatus(flight, FlightStatus.COMPLETED, EventType.UPDATED);
        }
    }

    private void updateStatus(Flight flight, FlightStatus newStatus, EventType eventType) {
        flight.setStatus(newStatus);
        flightRepository.save(flight);

        // Event yayınla
        FlightEvent event = FlightEvent.builder()
                .eventId(UUID.randomUUID())
                .flightId(flight.getId())
                .eventType(eventType)
                .payload(flight)
                .createdAt(Instant.now())
                .producer("flight-service")
                .build();

        outboxService.saveEvent("flight.events", flight.getId().toString(), eventType.name(), event);
    }
}
