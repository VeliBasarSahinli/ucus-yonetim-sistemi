package com.example.flight_service.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.flight_service.dto.FlightRequest;
import com.example.flight_service.entity.Flight;
import com.example.flight_service.event.EventType;
import com.example.flight_service.event.FlightEvent;
import com.example.flight_service.exception.FlightNotFoundException;
import com.example.flight_service.exception.ReferenceNotFoundException;
import com.example.flight_service.repository.FlightRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;
    private final OutboxService outboxService; // Replaces KafkaProducerService
    private final ReferenceDataClient referenceDataClient;

    // ───────────── CREATE ─────────────
    @Transactional
    public Flight createFlight(FlightRequest request) {

        // 1. Referans verisi validasyonu (Redis-first, REST-fallback)
        validateReferenceData(request);

        // 2. Dönüşüm: DTO -> Entity
        Flight flight = new Flight();
        flight.setFlightNumber(request.getFlightNumber());
        flight.setOriginAirport(request.getOriginAirport());
        flight.setDestinationAirport(request.getDestinationAirport());
        flight.setAirlineCode(request.getAirlineCode());
        flight.setAircraftType(request.getAircraftType());
        flight.setFlightDate(request.getFlightDate());
        flight.setFlightType(request.getFlightType());
        flight.setDepartureTime(request.getDepartureTime());
        flight.setArrivalTime(request.getArrivalTime());

        if (request.getStatus() != null) {
            try {
                flight.setStatus(com.example.flight_service.entity.FlightStatus.valueOf(request.getStatus()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Geçersiz uçuş durumu: " + request.getStatus() +
                        ". Geçerli değerler: "
                        + java.util.Arrays.toString(com.example.flight_service.entity.FlightStatus.values()));
            }
        } else {
            flight.setStatus(com.example.flight_service.entity.FlightStatus.SCHEDULED);
        }
        flight.setIsActive(true);

        // 3. Kayıt: Veritabanına yaz
        Flight savedFlight = flightRepository.save(flight);
        log.info("[CREATE] Uçuş oluşturuldu. ID: {}, No: {}", savedFlight.getId(),
                savedFlight.getFlightNumber());

        // 4. Olay: Kafka'ya yapısal event gönder
        publishFlightEvent(savedFlight, EventType.CREATED);

        return savedFlight;
    }

    // ───────────── READ (ALL) ─────────────
    // 1.2 FIX: Only return active flights
    public List<Flight> getAllFlights() {
        return flightRepository.findByIsActiveTrue();
    }

    // ───────────── READ (BY ID) ─────────────
    // Y4 FIX: Exclude soft-deleted flights
    public Flight getById(Long id) {
        Flight flight = flightRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new FlightNotFoundException(id));
        if (!Boolean.TRUE.equals(flight.getIsActive())) {
            throw new FlightNotFoundException(id);
        }
        return flight;
    }

    // ───────────── UPDATE ─────────────
    @Transactional
    public Flight updateFlight(Long id, FlightRequest request) {
        Flight existingFlight = flightRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new FlightNotFoundException(id));

        // Referans validasyonları (Redis-first, REST-fallback)
        validateReferenceData(request);

        // Alanları güncelle
        existingFlight.setFlightNumber(request.getFlightNumber());
        existingFlight.setOriginAirport(request.getOriginAirport());
        existingFlight.setDestinationAirport(request.getDestinationAirport());
        existingFlight.setAirlineCode(request.getAirlineCode());
        existingFlight.setAircraftType(request.getAircraftType());
        existingFlight.setFlightDate(request.getFlightDate());
        existingFlight.setFlightType(request.getFlightType());
        existingFlight.setDepartureTime(request.getDepartureTime());
        existingFlight.setArrivalTime(request.getArrivalTime());

        if (request.getStatus() != null) {
            // Logic Check: Cannot set status to SCHEDULED if flight date is in the past
            if ("SCHEDULED".equals(request.getStatus())
                    && existingFlight.getFlightDate().isBefore(java.time.LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Geçmiş tarihli bir uçuş 'SCHEDULED' (Planlandı) statüsüne alınamaz.");
            }
            try {
                existingFlight.setStatus(com.example.flight_service.entity.FlightStatus.valueOf(request.getStatus()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Geçersiz uçuş durumu: " + request.getStatus() +
                        ". Geçerli değerler: "
                        + java.util.Arrays.toString(com.example.flight_service.entity.FlightStatus.values()));
            }
        }

        Flight savedFlight = flightRepository.save(existingFlight);
        log.info("[UPDATE] Uçuş güncellendi. ID: {}, No: {}", savedFlight.getId(),
                savedFlight.getFlightNumber());

        publishFlightEvent(savedFlight, EventType.UPDATED);

        return savedFlight;
    }

    // ───────────── DELETE (Soft) ─────────────
    @Transactional
    public void deleteFlight(Long id) {
        Flight flight = flightRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new FlightNotFoundException(id));

        flight.setIsActive(false);
        flight.setStatus(com.example.flight_service.entity.FlightStatus.CANCELLED);
        flightRepository.save(flight);

        log.info("[DELETE] Uçuş iptal edildi (soft delete). ID: {}, No: {}", flight.getId(),
                flight.getFlightNumber());

        publishFlightEvent(flight, EventType.CANCELLED);
    }

    // ───────────── STATS ─────────────
    public java.util.List<java.util.Map<String, Object>> getWeeklyFlightStats(java.time.LocalDate startDate) {
        // Eğer tarih verilmezse, bugünden başla
        if (startDate == null) {
            startDate = java.time.LocalDate.now();
        }
        // 7 günlük veri getir
        java.time.LocalDate endDate = startDate.plusDays(7);
        return flightRepository.findWeeklyFlightStats(startDate, endDate);
    }

    public java.util.Map<String, Long> getDashboardStats() {
        return flightRepository.getDashboardStats();
    }

    // ───────────── READ (PAGINATED) ─────────────
    // 1.2 FIX: Only return active flights
    public org.springframework.data.domain.Page<Flight> getAllFlights(
            @org.springframework.lang.NonNull org.springframework.data.domain.Pageable pageable) {
        return flightRepository.findByIsActiveTrue(pageable);
    }

    // ───────────── BULK UPLOAD ─────────────
    // NOT @Transactional — each row runs in its own tx via createFlight()
    public java.util.Map<String, Object> bulkUploadFlights(org.springframework.web.multipart.MultipartFile file) {
        java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
        java.util.List<String> errors = new java.util.ArrayList<>();
        int successCount = 0;
        int failedCount = 0;

        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(file.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                result.put("error", "Dosya boş veya geçersiz");
                return result;
            }

            // Expected CSV:
            // flightNumber,originAirport,destinationAirport,airlineCode,aircraftType,flightDate,flightType,departureTime,arrivalTime,status
            String line;
            int rowNum = 1;
            while ((line = reader.readLine()) != null) {
                rowNum++;
                try {
                    String[] cols = line.split(",", -1);
                    if (cols.length < 9) {
                        errors.add("Satır " + rowNum + ": Yetersiz sütun sayısı (" + cols.length + ")");
                        failedCount++;
                        continue;
                    }

                    FlightRequest req = new FlightRequest();
                    req.setFlightNumber(cols[0].trim());
                    req.setOriginAirport(cols[1].trim());
                    req.setDestinationAirport(cols[2].trim());
                    req.setAirlineCode(cols[3].trim());
                    req.setAircraftType(cols[4].trim());
                    req.setFlightDate(java.time.LocalDate.parse(cols[5].trim()));
                    req.setFlightType(cols[6].trim());
                    req.setDepartureTime(Instant.parse(cols[7].trim()));
                    req.setArrivalTime(Instant.parse(cols[8].trim()));
                    req.setStatus(cols.length > 9 ? cols[9].trim() : "SCHEDULED");

                    createFlight(req);
                    successCount++;
                } catch (Exception e) {
                    errors.add("Satır " + rowNum + ": " + e.getMessage());
                    failedCount++;
                }
            }

        } catch (Exception e) {
            log.error("Bulk upload hatası: {}", e.getMessage(), e);
            result.put("error", "Dosya okunamadı: " + e.getMessage());
            return result;
        }

        result.put("totalSuccess", successCount);
        result.put("totalFailed", failedCount);
        if (!errors.isEmpty()) {
            result.put("errors", errors);
        }
        log.info("[BULK] Upload tamamlandı. Başarılı: {}, Hatalı: {}", successCount, failedCount);
        return result;
    }

    // ───────────── HELPERS ─────────────

    /**
     * Referans verilerini doğrular.
     * Strateji: Redis-first, RM REST API fallback.
     *
     * Airline, Origin, Destination, Aircraft Type ve Flight Type kontrolü yapar.
     */
    private void validateReferenceData(FlightRequest request) {
        // İş kuralı: Kalkış ve varış meydanı aynı olamaz
        if (request.getOriginAirport().equals(request.getDestinationAirport())) {
            throw new IllegalArgumentException("Kalkış ve varış meydanı aynı olamaz.");
        }

        // İş kuralı: Varış saati kalkış saatinden önce olamaz
        if (request.getArrivalTime().isBefore(request.getDepartureTime())) {
            throw new IllegalArgumentException("Varış saati, kalkış saatinden önce olamaz.");
        }

        // Referans veri validasyonları (Redis-first, REST-fallback)
        if (!referenceDataClient.validateAirline(request.getAirlineCode())) {
            throw new ReferenceNotFoundException("Geçersiz Havayolu Kodu: " + request.getAirlineCode());
        }
        if (!referenceDataClient.validateStation(request.getOriginAirport())) {
            throw new ReferenceNotFoundException("Geçersiz Kalkış Meydanı: " + request.getOriginAirport());
        }
        if (!referenceDataClient.validateStation(request.getDestinationAirport())) {
            throw new ReferenceNotFoundException("Geçersiz Varış Meydanı: " + request.getDestinationAirport());
        }
        if (!referenceDataClient.validateAircraft(request.getAircraftType())) {
            throw new ReferenceNotFoundException("Geçersiz Uçak Tipi: " + request.getAircraftType());
        }
        if (!referenceDataClient.validateFlightType(request.getFlightType())) {
            throw new ReferenceNotFoundException("Geçersiz Uçuş Tipi: " + request.getFlightType());
        }
    }

    /**
     * Spec §5.4.1 uyumlu yapısal Kafka event'i oluşturur ve yayınlar.
     *
     * Zorunlu alanlar: eventId, flightId, eventType, payload, createdAt, producer
     */
    /**
     * Outbox Pattern ile event kaydeder.
     * Kafka'ya gönderim asenkron olarak OutboxScheduler tarafından yapılacaktır.
     */
    private void publishFlightEvent(Flight flight, EventType eventType) {
        FlightEvent event = FlightEvent.builder()
                .eventId(UUID.randomUUID())
                .flightId(flight.getId())
                .eventType(eventType)
                .payload(flight)
                .createdAt(Instant.now())
                .producer("flight-service")
                .build();

        // Transactional Outbox Kaydı (DB'ye yazılır)
        outboxService.saveEvent("flight.events", flight.getId().toString(), eventType.name(), event);
    }
}
