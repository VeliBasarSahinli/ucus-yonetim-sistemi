package com.example.flight_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson konfigürasyonu.
 * ObjectMapper bean'ini Spring konteynerine kayıt eder.
 * LocalDateTime gibi Java 8 tarih tiplerini düzgün serialize/deserialize eder.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // Java 8 tarih/saat tiplerini destekle (LocalDateTime vb.)
        mapper.registerModule(new JavaTimeModule());
        // Tarihleri [2026,5,20,10,0] gibi array yerine "2026-05-20T10:00:00" string
        // olarak yaz
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
