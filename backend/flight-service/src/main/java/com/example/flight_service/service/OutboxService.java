package com.example.flight_service.service;

import com.example.flight_service.entity.Outbox;
import com.example.flight_service.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRED)
    public void saveEvent(String topic, String aggregateId, String type, Object payloadData) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(payloadData);

            Outbox outbox = Outbox.builder()
                    .aggregateType("FLIGHT")
                    .aggregateId(aggregateId)
                    .type(type)
                    .topic(topic)
                    .payload(jsonPayload)
                    .createdAt(LocalDateTime.now())
                    .status("PENDING")
                    .build();

            @SuppressWarnings("null")
            Outbox savedOutbox = outboxRepository.save(outbox);
            log.info("[Outbox] Event saved. ID: {}, Type: {}", savedOutbox.getId(), savedOutbox.getType());

        } catch (Exception e) {
            log.error("[Outbox] Failed to save event", e);
            throw new RuntimeException("Failed to save outbox event", e);
        }
    }
}
