package com.example.flight_archive_service.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.flight_archive_service.dto.FlightEventDTO;
import com.example.flight_archive_service.service.FlightArchiveService;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class FlightEventConsumer {

    private final FlightArchiveService archiveService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "flight.events", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String rawPayload) {
        log.info("Kafka mesajı alındı. Uzunluk: {}", rawPayload.length());
        log.debug("Raw payload: {}", rawPayload);

        try {
            FlightEventDTO eventDTO = objectMapper.readValue(rawPayload, FlightEventDTO.class);
            log.info("Olay deserialize edildi: eventId={}, type={}", eventDTO.getEventId(), eventDTO.getEventType());
            archiveService.archiveEvent(eventDTO);
        } catch (Exception e) {
            log.error("Olay işlenirken hata: {}", e.getMessage(), e);
            throw new RuntimeException("Kafka mesaj işleme hatası", e);
        }
    }
}
