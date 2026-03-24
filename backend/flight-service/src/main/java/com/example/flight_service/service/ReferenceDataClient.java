package com.example.flight_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Referans verilerini doğrulamak için Redis-first, REST-fallback stratejisi
 * uygular.
 *
 * Akış:
 * 1. Redis'te key var mı kontrol et
 * 2. Yoksa → RM REST API'ye git
 * 3. API'den gelen veriyi Redis'e yaz (cache-aside pattern)
 * 4. Her iki kaynakta da yoksa → false döndür
 */
@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class ReferenceDataClient {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RestTemplate restTemplate;

    @org.springframework.beans.factory.annotation.Value("${app.reference-manager.url}")
    private String rmBaseUrl;

    private static final Duration REDIS_TTL = Duration.ofHours(24);

    /**
     * Havayolu kodunu doğrular. Önce Redis, sonra RM API.
     */
    public boolean validateAirline(String iataCode) {
        return validateReference("ref:airline:" + iataCode,
                rmBaseUrl + "/api/airlines/byIata/" + iataCode,
                "Airline");
    }

    /**
     * İstasyon (havalimanı) kodunu doğrular. Önce Redis, sonra RM API.
     */
    public boolean validateStation(String iataCode) {
        return validateReference("ref:station:" + iataCode,
                rmBaseUrl + "/api/stations/byIata/" + iataCode,
                "Station");
    }

    /**
     * Uçak tipi kodunu doğrular. Önce Redis, sonra RM API.
     */
    public boolean validateAircraft(String typeCode) {
        return validateReference("ref:aircraft:" + typeCode,
                rmBaseUrl + "/api/aircrafts/byTypeCode/" + typeCode,
                "Aircraft");
    }

    /**
     * Uçuş tipi kodunu doğrular. Önce Redis, sonra RM API.
     */
    public boolean validateFlightType(String code) {
        return validateReference("ref:flightType:" + code,
                rmBaseUrl + "/api/flighttypes/byCode/" + code,
                "FlightType");
    }

    /**
     * Ortak validasyon mantığı: Redis → REST fallback → Cache write-back.
     */
    private boolean validateReference(String redisKey, String rmApiUrl, String entityName) {
        // 1. Redis kontrolü
        try {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                log.debug("[Redis HIT] {} key: {}", entityName, redisKey);
                return true;
            }
        } catch (Exception e) {
            log.warn("[Redis HATA] {} kontrolünde hata: {}", entityName, e.getMessage());
            // Redis hata verirse fallback'e devam et
        }

        // 2. REST fallback
        log.info("[Redis MISS] {} için RM API'ye fallback yapılıyor: {}", entityName, rmApiUrl);
        try {
            ResponseEntity<Object> response = restTemplate.getForEntity(rmApiUrl, Object.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // 3. Başarılı yanıtı Redis'e yaz (cache-aside)
                try {
                    redisTemplate.opsForValue().set(redisKey, response.getBody(), REDIS_TTL);
                    log.info("[Cache Write-Back] {} Redis'e yazıldı: {}", entityName, redisKey);
                } catch (Exception e) {
                    log.warn("[Cache Write-Back HATA] Redis yazılamadı: {}", e.getMessage());
                }
                return true;
            }
        } catch (Exception e) {
            log.warn("[REST Fallback HATA] RM API erişilemedi ({}): {}", rmApiUrl, e.getMessage());
        }

        log.warn("[Validasyon BAŞARISIZ] {} doğrulanamadı. Key: {}", entityName, redisKey);
        return false;
    }
}
