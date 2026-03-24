package com.example.flight_service.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReferenceDataClient Unit Tests")
@SuppressWarnings("null")
class ReferenceDataClientTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ReferenceDataClient referenceDataClient;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    // ─────────── REDIS HIT TESTS ───────────

    @Nested
    @DisplayName("Redis Cache HIT Senaryoları")
    class RedisHitTests {

        @Test
        @DisplayName("Airline Redis'te varsa true dönmeli, API çağrılmamalı")
        void shouldReturnTrueWhenAirlineInRedis() {
            when(redisTemplate.hasKey("ref:airline:TK")).thenReturn(true);

            boolean result = referenceDataClient.validateAirline("TK");

            assertThat(result).isTrue();
            verifyNoInteractions(restTemplate);
        }

        @Test
        @DisplayName("Station Redis'te varsa true dönmeli")
        void shouldReturnTrueWhenStationInRedis() {
            when(redisTemplate.hasKey("ref:station:IST")).thenReturn(true);

            boolean result = referenceDataClient.validateStation("IST");

            assertThat(result).isTrue();
            verifyNoInteractions(restTemplate);
        }

        @Test
        @DisplayName("Aircraft Redis'te varsa true dönmeli")
        void shouldReturnTrueWhenAircraftInRedis() {
            when(redisTemplate.hasKey("ref:aircraft:B738")).thenReturn(true);

            boolean result = referenceDataClient.validateAircraft("B738");

            assertThat(result).isTrue();
            verifyNoInteractions(restTemplate);
        }

        @Test
        @DisplayName("FlightType Redis'te varsa true dönmeli")
        void shouldReturnTrueWhenFlightTypeInRedis() {
            when(redisTemplate.hasKey("ref:flightType:J")).thenReturn(true);

            boolean result = referenceDataClient.validateFlightType("J");

            assertThat(result).isTrue();
            verifyNoInteractions(restTemplate);
        }
    }

    // ─────────── REST FALLBACK TESTS ───────────

    @Nested
    @DisplayName("REST Fallback Senaryoları")
    class RestFallbackTests {

        @Test
        @DisplayName("Redis MISS → REST başarılı → true dönmeli + Redis'e yazmalı")
        void shouldFallbackToRestAndCacheResult() {
            when(redisTemplate.hasKey("ref:airline:TK")).thenReturn(false);

            Map<String, Object> responseBody = Map.of("iata", "TK", "name", "Turkish Airlines");
            when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                    .thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

            boolean result = referenceDataClient.validateAirline("TK");

            assertThat(result).isTrue();
            verify(valueOperations).set(eq("ref:airline:TK"), eq(responseBody), any(Duration.class));
        }

        @Test
        @DisplayName("Redis MISS → REST 404 → false dönmeli")
        void shouldReturnFalseWhenRestReturns404() {
            when(redisTemplate.hasKey("ref:station:XYZ")).thenReturn(false);

            when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                    .thenThrow(new RestClientException("404 Not Found"));

            boolean result = referenceDataClient.validateStation("XYZ");

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Redis HATA → REST başarılı → true dönmeli")
        void shouldFallbackToRestWhenRedisThrows() {
            when(redisTemplate.hasKey("ref:airline:TK")).thenThrow(new RuntimeException("Redis bağlantı hatası"));

            Map<String, Object> responseBody = Map.of("iata", "TK");
            when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                    .thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

            boolean result = referenceDataClient.validateAirline("TK");

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Redis MISS → REST HATA → false dönmeli")
        void shouldReturnFalseWhenBothFail() {
            when(redisTemplate.hasKey("ref:aircraft:XXX")).thenReturn(false);
            when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                    .thenThrow(new RestClientException("Connection refused"));

            boolean result = referenceDataClient.validateAircraft("XXX");

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("REST başarılı ancak body null → false dönmeli")
        void shouldReturnFalseWhenRestBodyIsNull() {
            when(redisTemplate.hasKey("ref:flightType:X")).thenReturn(false);

            when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                    .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

            boolean result = referenceDataClient.validateFlightType("X");

            assertThat(result).isFalse();
        }
    }
}
