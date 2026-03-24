package com.example.reference_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.reference_manager.repository.FlightTypeRepository;
import com.example.reference_manager.model.FlightType;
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
public class FlightTypeService {

    private static final String REDIS_PREFIX = "ref:flightType:";
    private static final Duration REDIS_TTL = Duration.ofHours(24);

    private final FlightTypeRepository flightTypeRepository;
    private final KafkaProducerService kafkaProducerService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public FlightType createOrUpdateFlightType(FlightType flightType) {
        // 1. Check if exists by code
        return flightTypeRepository.findByCode(flightType.getCode())
                .map(existing -> {
                    // UPDATE
                    existing.setDescription(flightType.getDescription());
                    // Diğer alanlar varsa buraya eklenir

                    FlightType saved = flightTypeRepository.save(existing);
                    writeToRedis(saved);
                    publishEvent(saved, EventType.UPDATED);
                    return saved;
                })
                .orElseGet(() -> {
                    // CREATE
                    FlightType saved = flightTypeRepository.save(flightType);
                    writeToRedis(saved);
                    publishEvent(saved, EventType.CREATED);
                    return saved;
                });
    }

    public List<FlightType> getAllFlightTypes() {
        return flightTypeRepository.findAll();
    }

    public FlightType getById(Long id) {
        return flightTypeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Uçuş Tipi", id));
    }

    public FlightType getByCode(String code) {
        return flightTypeRepository.findByCode(Objects.requireNonNull(code))
                .orElseThrow(() -> new ResourceNotFoundException("Uçuş tipi kodu bulunamadı: " + code));
    }

    @Transactional
    public FlightType updateFlightType(Long id, FlightType updatedFlightType) {
        FlightType existingFlightType = flightTypeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Uçuş Tipi", id));

        existingFlightType.setCode(updatedFlightType.getCode());
        existingFlightType.setDescription(updatedFlightType.getDescription());

        FlightType savedFlightType = flightTypeRepository.save(existingFlightType);

        writeToRedis(savedFlightType);
        publishEvent(savedFlightType, EventType.UPDATED);

        return savedFlightType;
    }

    @Transactional
    public void deleteFlightType(Long id) {
        FlightType flightType = flightTypeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Uçuş Tipi", id));

        flightType.setIsActive(false);
        flightTypeRepository.save(flightType);

        deleteFromRedis(flightType.getCode());
        publishEvent(flightType, EventType.DELETED);
    }

    // ───────────── HELPERS ─────────────

    private void writeToRedis(FlightType flightType) {
        try {
            redisTemplate.opsForValue().set(REDIS_PREFIX + flightType.getCode(), flightType, REDIS_TTL);
        } catch (Exception e) {
            log.warn("[FlightTypeService] Redis yazma hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void deleteFromRedis(String code) {
        try {
            redisTemplate.delete(REDIS_PREFIX + code);
        } catch (Exception e) {
            log.warn("[FlightTypeService] Redis silme hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void publishEvent(FlightType flightType, EventType eventType) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventId(UUID.randomUUID())
                .entityType("FLIGHT_TYPE")
                .entityId(flightType.getId())
                .eventType(eventType)
                .payload(flightType)
                .createdAt(Instant.now())
                .producer("reference-manager")
                .build();

        kafkaProducerService.sendMessage(event);
    }
}
