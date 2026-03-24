package com.example.reference_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.reference_manager.repository.RouteRepository;
import com.example.reference_manager.model.Route;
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
public class RouteService {

    private static final String REDIS_PREFIX = "ref:route:";
    private static final Duration REDIS_TTL = Duration.ofHours(24);

    private final RouteRepository routeRepository;
    private final KafkaProducerService kafkaProducerService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public Route createOrUpdateRoute(Route route) {
        // 1. Check if exists by Origin + Destination
        return routeRepository.findByOriginAndDestination(route.getOrigin(), route.getDestination())
                .map(existing -> {
                    // UPDATE (Route tablosunda güncellenecek alan yok ama işlem idempotent olmalı)
                    // Eğer başka alanlar olsaydı (süre, mesafe vb.) burada set ederdik.

                    Route saved = routeRepository.save(existing); // updatedAt güncellenir
                    writeToRedis(saved);
                    publishEvent(saved, EventType.UPDATED);
                    return saved;
                })
                .orElseGet(() -> {
                    // CREATE
                    Route saved = routeRepository.save(route);
                    writeToRedis(saved);
                    publishEvent(saved, EventType.CREATED);
                    return saved;
                });
    }

    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    public Route getById(Long id) {
        return routeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Rota", id));
    }

    @Transactional
    public Route updateRoute(Long id, Route updatedRoute) {
        Route existingRoute = routeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Rota", id));

        existingRoute.setOrigin(updatedRoute.getOrigin());
        existingRoute.setDestination(updatedRoute.getDestination());

        Route savedRoute = routeRepository.save(existingRoute);

        writeToRedis(savedRoute);
        publishEvent(savedRoute, EventType.UPDATED);

        return savedRoute;
    }

    @Transactional
    public void deleteRoute(Long id) {
        Route route = routeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Rota", id));

        route.setIsActive(false);
        routeRepository.save(route);

        deleteFromRedis(route.getId());
        publishEvent(route, EventType.DELETED);
    }

    // ───────────── HELPERS ─────────────

    private void writeToRedis(Route route) {
        try {
            redisTemplate.opsForValue().set(REDIS_PREFIX + route.getId(), route, REDIS_TTL);
        } catch (Exception e) {
            log.warn("[RouteService] Redis yazma hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void deleteFromRedis(Long id) {
        try {
            redisTemplate.delete(REDIS_PREFIX + id);
        } catch (Exception e) {
            log.warn("[RouteService] Redis silme hatası, devam ediliyor: {}", e.getMessage());
        }
    }

    private void publishEvent(Route route, EventType eventType) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventId(UUID.randomUUID())
                .entityType("ROUTE")
                .entityId(route.getId())
                .eventType(eventType)
                .payload(route)
                .createdAt(Instant.now())
                .producer("reference-manager")
                .build();

        kafkaProducerService.sendMessage(event);
    }
}
