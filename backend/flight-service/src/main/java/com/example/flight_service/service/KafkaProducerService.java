package com.example.flight_service.service;

import com.example.flight_service.event.FlightEvent;
import com.example.flight_service.event.ErrorEvent;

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

    private static final String ERROR_TOPIC = "error.logs";
    private static final String CORRELATION_HEADER = "X-Correlation-ID";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Uçuş event'i anlamlı bir message key ile yayınlar.
     * Message key = flightId (aynı uçuşa ait eventler aynı partition'da sıralı).
     */
    public void sendMessage(String topic, FlightEvent event) {
        String messageKey = String.valueOf(event.getFlightId());
        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, messageKey, event);
        addCorrelationIdHeader(record);

        kafkaTemplate.send(record)
                .thenAccept(result -> log.info("[Kafka] Flight event gönderildi: key={}, type={}",
                        messageKey, event.getEventType()))
                .exceptionally(ex -> {
                    log.error("[Kafka] Flight event gönderilemedi: {}", ex.getMessage());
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
