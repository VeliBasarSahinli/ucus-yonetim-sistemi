package com.example.reference_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.reference_manager.repository.AircraftRepository;
import com.example.reference_manager.model.Aircraft;
import com.example.reference_manager.event.ReferenceEvent;
import com.example.reference_manager.event.EventType;
import com.example.reference_manager.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@SuppressWarnings("null")
public class AircraftService {

    private static final String REDIS_PREFIX = "ref:aircraft:";
    private static final Duration REDIS_TTL = Duration.ofHours(24);

    private final AircraftRepository aircraftRepository;
    private final KafkaProducerService kafkaProducerService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public Aircraft createAircraft(Aircraft aircraft) {
        if (aircraft == null) {
            throw new IllegalArgumentException("Aircraft cannot be null");
        }

        java.util.Optional<Aircraft> existing = aircraftRepository.findByTypeCode(aircraft.getTypeCode());

        Aircraft aircraftToSave;
        EventType eventType;

        if (existing.isPresent()) {
            aircraftToSave = existing.get();
            aircraftToSave.setManufacturer(aircraft.getManufacturer());
            aircraftToSave.setSeats(aircraft.getSeats());
            aircraftToSave.setModel(aircraft.getModel());
            aircraftToSave.setIsActive(true);
            eventType = EventType.UPDATED;
            log.info("[UPSERT] Uçak güncellendi: {}", aircraftToSave.getTypeCode());
        } else {
            aircraftToSave = aircraft;
            eventType = EventType.CREATED;
            log.info("[UPSERT] Yeni uçak oluşturuldu: {}", aircraftToSave.getTypeCode());
        }

        Aircraft savedAircraft = Objects.requireNonNull(aircraftRepository.save(aircraftToSave));

        writeToRedis(savedAircraft);
        publishEvent(savedAircraft, eventType);

        return savedAircraft;
    }

    public List<Aircraft> getAllAircraft() {
        return aircraftRepository.findAll();
    }

    public Aircraft getById(Long id) {
        return aircraftRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Uçak", id));
    }

    public Aircraft getByTypeCode(String typeCode) {
        return aircraftRepository.findByTypeCode(Objects.requireNonNull(typeCode))
                .orElseThrow(() -> new ResourceNotFoundException("Uçak tipi bulunamadı: " + typeCode));
    }

    @Transactional
    public Aircraft updateAircraft(Long id, Aircraft updatedAircraft) {
        Aircraft existingAircraft = aircraftRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Uçak", id));

        existingAircraft.setTypeCode(updatedAircraft.getTypeCode());
        existingAircraft.setManufacturer(updatedAircraft.getManufacturer());
        existingAircraft.setSeats(updatedAircraft.getSeats());
        existingAircraft.setModel(updatedAircraft.getModel());

        Aircraft savedAircraft = aircraftRepository.save(existingAircraft);

        writeToRedis(savedAircraft);
        publishEvent(savedAircraft, EventType.UPDATED);

        return savedAircraft;
    }

    @Transactional
    public void deleteAircraft(Long id) {
        Aircraft aircraft = aircraftRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Uçak", id));

        aircraft.setIsActive(false);
        aircraftRepository.save(aircraft);

        deleteFromRedis(aircraft.getTypeCode());
        publishEvent(aircraft, EventType.DELETED);
    }

    // ───────────── HELPERS ─────────────

    private void writeToRedis(Aircraft aircraft) {
        try {
            redisTemplate.opsForValue().set(REDIS_PREFIX + aircraft.getTypeCode(), aircraft, REDIS_TTL);
        } catch (Exception e) {
            log.warn("[AircraftService] Redis yazma hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void deleteFromRedis(String typeCode) {
        try {
            redisTemplate.delete(REDIS_PREFIX + typeCode);
        } catch (Exception e) {
            log.warn("[AircraftService] Redis silme hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void publishEvent(Aircraft aircraft, EventType eventType) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventId(UUID.randomUUID())
                .entityType("AIRCRAFT")
                .entityId(aircraft.getId())
                .eventType(eventType)
                .payload(aircraft)
                .createdAt(Instant.now())
                .producer("reference-manager")
                .build();

        kafkaProducerService.sendMessage(event);
    }
}
