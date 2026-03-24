package com.example.reference_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.reference_manager.repository.AirlineRepository;
import com.example.reference_manager.model.Airline;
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
public class AirlineService {

    private static final String REDIS_PREFIX = "ref:airline:";
    private static final Duration REDIS_TTL = Duration.ofHours(24);

    private final AirlineRepository airlineRepository;
    private final KafkaProducerService kafkaProducerService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public Airline createAirline(Airline airline) {
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null");
        }

        // UPSERT MANTIĞI: IATA koduyla daha önce biri eklenmiş mi?
        java.util.Optional<Airline> existing = airlineRepository.findByIata(airline.getIata());

        Airline airlineToSave;
        EventType eventType;

        if (existing.isPresent()) {
            airlineToSave = existing.get();
            airlineToSave.setIcao(airline.getIcao());
            airlineToSave.setName(airline.getName());
            airlineToSave.setIsActive(true);
            eventType = EventType.UPDATED;
            log.info("[UPSERT] Havayolu güncellendi: {}", airlineToSave.getIata());
        } else {
            airlineToSave = airline;
            eventType = EventType.CREATED;
            log.info("[UPSERT] Yeni havayolu oluşturuldu: {}", airlineToSave.getIata());
        }

        Airline savedAirline = Objects.requireNonNull(airlineRepository.save(airlineToSave));

        writeToRedis(savedAirline);
        publishEvent(savedAirline, eventType); // Try Catch lazım.

        return savedAirline;
    }

    public List<Airline> getAllAirlines() {
        return airlineRepository.findAll();
    }

    public Airline getById(Long id) {
        return airlineRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Havayolu", id));
    }

    public Airline getByIata(String iata) {
        return airlineRepository.findByIata(Objects.requireNonNull(iata))
                .orElseThrow(() -> new ResourceNotFoundException("Havayolu IATA kodu bulunamadı: " + iata));
    }

    @Transactional
    public Airline updateAirline(Long id, Airline updatedAirline) {
        Airline existingAirline = airlineRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Havayolu", id));

        existingAirline.setIcao(updatedAirline.getIcao());
        existingAirline.setIata(updatedAirline.getIata());
        existingAirline.setName(updatedAirline.getName());

        Airline savedAirline = airlineRepository.save(existingAirline);

        writeToRedis(savedAirline);
        publishEvent(savedAirline, EventType.UPDATED);

        return savedAirline;
    }

    @Transactional
    public void deleteAirline(Long id) {
        Airline airline = airlineRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Havayolu", id));

        airline.setIsActive(false);
        airlineRepository.save(airline);

        deleteFromRedis(airline.getIata());
        publishEvent(airline, EventType.DELETED);
    }

    // ───────────── HELPERS ─────────────

    private void writeToRedis(Airline airline) {
        try {
            redisTemplate.opsForValue().set(REDIS_PREFIX + airline.getIata(), airline, REDIS_TTL);
        } catch (Exception e) {
            log.warn("[AirlineService] Redis yazma hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void deleteFromRedis(String iata) {
        try {
            redisTemplate.delete(REDIS_PREFIX + iata);
        } catch (Exception e) {
            log.warn("[AirlineService] Redis silme hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void publishEvent(Airline airline, EventType eventType) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventId(UUID.randomUUID())
                .entityType("AIRLINE")
                .entityId(airline.getId())
                .eventType(eventType)
                .payload(airline)
                .createdAt(Instant.now())
                .producer("reference-manager")
                .build();

        kafkaProducerService.sendMessage(event);
    }
}
