package com.example.reference_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.reference_manager.repository.StationRepository;
import com.example.reference_manager.model.Station;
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
public class StationService {

    private static final String REDIS_PREFIX = "ref:station:";
    private static final Duration REDIS_TTL = Duration.ofHours(24);

    private final StationRepository stationRepository;
    private final KafkaProducerService kafkaProducerService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public Station createStation(Station station) {
        if (station == null) {
            throw new IllegalArgumentException("Station cannot be null");
        }

        java.util.Optional<Station> existing = stationRepository.findByIata(station.getIata());

        Station stationToSave;
        EventType eventType;

        if (existing.isPresent()) {
            stationToSave = existing.get();
            stationToSave.setIcao(station.getIcao());
            stationToSave.setName(station.getName());
            stationToSave.setCountry(station.getCountry());
            stationToSave.setIsActive(true);
            eventType = EventType.UPDATED;
            log.info("[UPSERT] İstasyon güncellendi: {}", stationToSave.getIata());
        } else {
            stationToSave = station;
            eventType = EventType.CREATED;
            log.info("[UPSERT] Yeni istasyon oluşturuldu: {}", stationToSave.getIata());
        }

        Station savedStation = Objects.requireNonNull(stationRepository.save(stationToSave));

        writeToRedis(savedStation);
        publishEvent(savedStation, eventType);

        return savedStation;
    }

    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    public Station getById(Long id) {
        return stationRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("İstasyon", id));
    }

    public Station getByIata(String iata) {
        return stationRepository.findByIata(Objects.requireNonNull(iata))
                .orElseThrow(() -> new ResourceNotFoundException("İstasyon IATA kodu bulunamadı: " + iata));
    }

    @Transactional
    public Station updateStation(Long id, Station updatedStation) {
        Station existingStation = stationRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("İstasyon", id));

        existingStation.setIcao(updatedStation.getIcao());
        existingStation.setIata(updatedStation.getIata());
        existingStation.setName(updatedStation.getName());
        existingStation.setCountry(updatedStation.getCountry());

        Station savedStation = stationRepository.save(existingStation);

        writeToRedis(savedStation);
        publishEvent(savedStation, EventType.UPDATED);

        return savedStation;
    }

    @Transactional
    public void deleteStation(Long id) {
        Station station = stationRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("İstasyon", id));

        station.setIsActive(false);
        stationRepository.save(station);

        deleteFromRedis(station.getIata());
        publishEvent(station, EventType.DELETED);
    }

    // ───────────── HELPERS ─────────────

    private void writeToRedis(Station station) {
        try {
            redisTemplate.opsForValue().set(REDIS_PREFIX + station.getIata(), station, REDIS_TTL);
        } catch (Exception e) {
            log.warn("[StationService] Redis yazma hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void deleteFromRedis(String iata) {
        try {
            redisTemplate.delete(REDIS_PREFIX + iata);
        } catch (Exception e) {
            log.warn("[StationService] Redis silme hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void publishEvent(Station station, EventType eventType) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventId(UUID.randomUUID())
                .entityType("STATION")
                .entityId(station.getId())
                .eventType(eventType)
                .payload(station)
                .createdAt(Instant.now())
                .producer("reference-manager")
                .build();

        kafkaProducerService.sendMessage(event);
    }
}
