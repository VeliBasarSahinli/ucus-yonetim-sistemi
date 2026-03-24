package com.example.flight_archive_service.service;

import com.example.flight_archive_service.dto.FlightEventDTO;
import com.example.flight_archive_service.entity.FlightArchive;
import com.example.flight_archive_service.repository.FlightArchiveRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class FlightArchiveService {

    private final FlightArchiveRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void archiveEvent(FlightEventDTO eventDTO) {
        log.debug("archiveEvent çağrıldı: eventId={}", eventDTO.getEventId());
        try {
            log.info("Olay arşivleniyor: eventId={}, type={}", eventDTO.getEventId(), eventDTO.getEventType());

            // 0. Idempotency Check: Bu olay daha önce işlendi mi?
            if (repository.existsByEventId(eventDTO.getEventId().toString())) {
                log.warn("DUPLICATE EVENT: Bu olay zaten arşivlenmiş, işlem atlanıyor. EventID: {}",
                        eventDTO.getEventId());
                return;
            }

            // 1. Entity oluştur ve alanları eşleştir
            FlightArchive archive = new FlightArchive();
            archive.setEventId(eventDTO.getEventId().toString());
            archive.setFlightId(eventDTO.getFlightId());
            archive.setEventType(eventDTO.getEventType());
            archive.setCreatedAt(eventDTO.getCreatedAt());
            archive.setProducer(eventDTO.getProducer());

            // 2. Payload'u JSON String'e çevir (Jackson işi)
            String jsonPayload = objectMapper.writeValueAsString(eventDTO.getPayload());
            archive.setPayload(jsonPayload);

            // 3. Veritabanına kaydet
            repository.save(archive);

            log.info("Olay başarıyla arşivlendi: {}", eventDTO.getEventId());

        } catch (Exception e) {
            log.error("Olay arşivlenirken hata oluştu: {}", e.getMessage(), e);
            // Hata fırlatmalıyız ki @Transactional rollback yapabilsin!
            throw new RuntimeException("Arşivleme başarısız!", e);
        }
    }

    @Transactional
    public void archiveError(com.example.flight_archive_service.dto.ErrorEventDTO errorEvent) {
        try {
            FlightArchive archive = new FlightArchive();
            archive.setEventId(java.util.UUID.randomUUID().toString());
            archive.setFlightId(-1L); // SYSTEM ERROR
            archive.setEventType("ERROR");
            archive.setCreatedAt(
                    errorEvent.getTimestamp() != null ? errorEvent.getTimestamp() : java.time.Instant.now());
            archive.setProducer(errorEvent.getServiceName());

            // Payload
            String jsonPayload = objectMapper.writeValueAsString(errorEvent);
            archive.setPayload(jsonPayload);

            repository.save(archive);
            log.info("Hata logu arşivlendi: {}", errorEvent.getMessage());
        } catch (Exception e) {
            log.error("Hata logu arşivlenemedi: {}", e.getMessage());
        }
    }
}