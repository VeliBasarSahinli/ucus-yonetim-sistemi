package com.example.reference_manager.config;

import com.example.reference_manager.model.*;
import com.example.reference_manager.repository.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * Uygulama başladığında tüm aktif referans verilerini Redis'e yükler.
 *
 * Flight Service, referans verilerini Redis üzerinden doğrular.
 * Eğer Redis boşsa (cold-start senaryosu), hiçbir uçuş kaydı yapılamaz.
 * Bu bileşen, RM ayağa kalktığında tüm aktif verileri cache'e yazarak
 * bu sorunu ortadan kaldırır.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class RedisCacheWarmup {

    private static final Duration REDIS_TTL = Duration.ofHours(24);

    private final RedisTemplate<String, Object> redisTemplate;
    private final AirlineRepository airlineRepository;
    private final StationRepository stationRepository;
    private final AircraftRepository aircraftRepository;
    private final FlightTypeRepository flightTypeRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void warmUp() {
        log.info("[WARM-UP] Redis cache yükleniyor...");

        int totalCount = 0;
        totalCount += loadAirlines();
        totalCount += loadStations();
        totalCount += loadAircraft();
        totalCount += loadFlightTypes();

        log.info("[WARM-UP] Redis cache yüklendi. Toplam {} kayıt yazıldı.", totalCount);
    }

    private int loadAirlines() {
        List<Airline> airlines = airlineRepository.findAll();
        int count = 0;
        for (Airline airline : airlines) {
            if (Boolean.TRUE.equals(airline.getIsActive())) {
                try {
                    redisTemplate.opsForValue().set("ref:airline:" + airline.getIata(), airline, REDIS_TTL);
                    count++;
                } catch (Exception e) {
                    log.warn("[WARM-UP] Airline yazılamadı: {} - {}", airline.getIata(), e.getMessage());
                }
            }
        }
        log.info("[WARM-UP] {} aktif havayolu yüklendi.", count);
        return count;
    }

    private int loadStations() {
        List<Station> stations = stationRepository.findAll();
        int count = 0;
        for (Station station : stations) {
            if (Boolean.TRUE.equals(station.getIsActive())) {
                try {
                    redisTemplate.opsForValue().set("ref:station:" + station.getIata(), station, REDIS_TTL);
                    count++;
                } catch (Exception e) {
                    log.warn("[WARM-UP] Station yazılamadı: {} - {}", station.getIata(), e.getMessage());
                }
            }
        }
        log.info("[WARM-UP] {} aktif istasyon yüklendi.", count);
        return count;
    }

    private int loadAircraft() {
        List<Aircraft> aircrafts = aircraftRepository.findAll();
        int count = 0;
        for (Aircraft aircraft : aircrafts) {
            if (Boolean.TRUE.equals(aircraft.getIsActive())) {
                try {
                    redisTemplate.opsForValue().set("ref:aircraft:" + aircraft.getTypeCode(), aircraft, REDIS_TTL);
                    count++;
                } catch (Exception e) {
                    log.warn("[WARM-UP] Aircraft yazılamadı: {} - {}", aircraft.getTypeCode(), e.getMessage());
                }
            }
        }
        log.info("[WARM-UP] {} aktif uçak tipi yüklendi.", count);
        return count;
    }

    private int loadFlightTypes() {
        List<FlightType> flightTypes = flightTypeRepository.findAll();
        int count = 0;
        for (FlightType flightType : flightTypes) {
            if (Boolean.TRUE.equals(flightType.getIsActive())) {
                try {
                    redisTemplate.opsForValue().set("ref:flightType:" + flightType.getCode(), flightType, REDIS_TTL);
                    count++;
                } catch (Exception e) {
                    log.warn("[WARM-UP] FlightType yazılamadı: {} - {}", flightType.getCode(), e.getMessage());
                }
            }
        }
        log.info("[WARM-UP] {} aktif uçuş tipi yüklendi.", count);
        return count;
    }
}
