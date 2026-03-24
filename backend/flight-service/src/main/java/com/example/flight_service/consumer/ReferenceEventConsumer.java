package com.example.flight_service.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * RM'den gelen referans veri değişikliklerini dinler ve FS tarafındaki
 * Redis cache'ini günceller/siler.
 *
 * Bu sayede RM'de yapılan CRUD işlemleri anında FS cache'ine yansır
 * (event-driven cache invalidation).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReferenceEventConsumer {

    private final RedisTemplate<String, Object> redisTemplate;

    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @KafkaListener(topics = "reference.events", groupId = "flight-service")
    public void handleReferenceEvent(ConsumerRecord<String, String> record) {
        try {
            String jsonPayload = record.value();
            if (jsonPayload == null) {
                log.warn("[Kafka Consumer] Null event alındı, atlanıyor.");
                return;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(jsonPayload, Map.class);

            String entityType = (String) event.get("entityType");
            String eventType = (String) event.get("eventType");
            Object payload = event.get("payload");

            if (entityType == null || eventType == null) {
                log.warn("[Kafka Consumer] Eksik alan: entityType={}, eventType={}", entityType, eventType);
                return;
            }

            String redisKey = buildRedisKey(entityType, payload);
            if (redisKey == null) {
                log.warn("[Kafka Consumer] Redis key oluşturulamadı. entityType={}", entityType);
                return;
            }

            // CACHE INVALIDATION STRATEGY
            // Her türlü değişiklikte (UPDATED, DELETED hatta CREATED) cache'i temizle.
            // Böylece bir sonraki okumada RM API'den en güncel ve tutarlı veri çekilir.
            // Bu, serialization hatalarını ve race condition riskini ortadan kaldırır.
            redisTemplate.delete(redisKey);
            log.info("[Kafka Consumer] Cache invalidate edildi: {} (event: {})", redisKey, eventType);

        } catch (Exception e) {
            log.error("[Kafka Consumer] Event işlenirken hata: {}", e.getMessage(), e);
        }
    }

    /**
     * EntityType ve payload'dan Redis key oluşturur.
     * Key şeması: ref:{entityType}:{code}
     */
    @SuppressWarnings("unchecked")
    private String buildRedisKey(String entityType, Object payload) {
        if (payload == null)
            return null;

        Map<String, Object> data;
        try {
            data = (Map<String, Object>) payload;
        } catch (ClassCastException e) {
            log.warn("[Kafka Consumer] Payload Map'e cast edilemedi: {}", payload.getClass());
            return null;
        }

        return switch (entityType.toUpperCase()) {
            case "AIRLINE" -> "ref:airline:" + data.get("iata");
            case "STATION" -> "ref:station:" + data.get("iata");
            case "AIRCRAFT" -> "ref:aircraft:" + data.get("typeCode");
            case "FLIGHTTYPE", "FLIGHT_TYPE" -> "ref:flightType:" + data.get("code");
            default -> {
                log.warn("[Kafka Consumer] Bilinmeyen entityType: {}", entityType);
                yield null;
            }
        };
    }
}
