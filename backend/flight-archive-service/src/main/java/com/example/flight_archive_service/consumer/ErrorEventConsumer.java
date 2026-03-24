package com.example.flight_archive_service.consumer;

import com.example.flight_archive_service.dto.ErrorEventDTO;
import com.example.flight_archive_service.service.FlightArchiveService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ErrorEventConsumer {

    private final FlightArchiveService archiveService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "error.logs", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String rawPayload) {
        log.info("Hata logu alındı: {}", rawPayload);
        try {
            ErrorEventDTO errorEvent = objectMapper.readValue(rawPayload, ErrorEventDTO.class);
            archiveService.archiveError(errorEvent);
        } catch (Exception e) {
            log.error("Hata logu işlenirken sorun: {}", e.getMessage());
        }
    }
}
