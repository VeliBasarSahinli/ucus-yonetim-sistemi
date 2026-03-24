package com.example.reference_manager.service;

import com.example.reference_manager.event.ReferenceEvent;
import com.example.reference_manager.event.ErrorEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaProducerService {

    private static final String REFERENCE_TOPIC = "reference.events";
    private static final String ERROR_TOPIC = "error.logs";
    private static final String CORRELATION_HEADER = "X-Correlation-ID";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Referans event'i anlamlı bir message key ile yayınlar.
     * Message key = entityType (örn: "AIRLINE")
     * Aynı entity type'a ait mesajlar aynı partition'a düşer → sıralama garantisi.
     */
    public void sendMessage(ReferenceEvent event) {
        String messageKey = event.getEntityType();
        ProducerRecord<String, Object> record = new ProducerRecord<>(REFERENCE_TOPIC, messageKey, event);
        addCorrelationIdHeader(record);

        kafkaTemplate.send(record)
                .thenAccept(result -> log.info("[Kafka] Event gönderildi: key={}, entityType={}, eventType={}",
                        messageKey, event.getEntityType(), event.getEventType()))
                .exceptionally(ex -> {
                    log.error("[Kafka] Event gönderilemedi: {}", ex.getMessage());
                    return null;
                });
    }

    /**
     * Hata event'i yayınlar.
     */
    public void sendErrorMessage(ErrorEvent errorEvent) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(ERROR_TOPIC, null, errorEvent);
        addCorrelationIdHeader(record);

        kafkaTemplate.send(record)
                .thenAccept(result -> log.info("[Kafka] Error event gönderildi"))
                .exceptionally(ex -> {
                    log.error("[Kafka] Error event gönderilemedi: {}", ex.getMessage());
                    return null;
                });
    }

    private void addCorrelationIdHeader(ProducerRecord<String, Object> record) {
        String correlationId = MDC.get("correlationId");
        if (correlationId != null) {
            record.headers().add(new RecordHeader(CORRELATION_HEADER,
                    correlationId.getBytes(StandardCharsets.UTF_8)));
        }
    }
}
