package com.example.flight_service.service;

import com.example.flight_service.entity.Outbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class OutboxScheduler {

    private final JdbcTemplate jdbcTemplate;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final int MAX_RETRIES = 5;

    @Scheduled(fixedDelay = 500)
    @Transactional
    @SuppressWarnings("null")
    public void processOutbox() {
        // 1. Fetch with Lock (SKIP LOCKED for concurrency)
        String sql = """
                    SELECT * FROM outbox
                    WHERE status = 'PENDING'
                    ORDER BY created_at ASC
                    LIMIT 50
                    FOR UPDATE SKIP LOCKED
                """;

        List<Outbox> events = jdbcTemplate.query(sql, (rs, rowNum) -> Outbox.builder()
                .id(rs.getString("id"))
                .topic(rs.getString("topic"))
                .aggregateId(rs.getString("aggregate_id"))
                .payload(rs.getString("payload"))
                .retryCount(rs.getInt("retry_count"))
                .build());

        if (events.isEmpty())
            return;

        log.debug("[Relay] Found {} events to process", events.size());

        for (Outbox event : events) {
            try {
                // 2. Publish (Blocking wait to ensure send before delete)
                if (event.getTopic() != null && event.getAggregateId() != null && event.getPayload() != null) {
                    // FIX: Parse JSON String to Object to avoid double serialization by
                    // JsonSerializer
                    Object payloadObj = objectMapper.readTree(event.getPayload());
                    kafkaTemplate.send(event.getTopic(), event.getAggregateId(), payloadObj).get();

                    // 3. Delete immediately after success
                    jdbcTemplate.update("DELETE FROM outbox WHERE id = ?", event.getId());
                } else {
                    log.error("Skipping event with null fields. ID: {}", event.getId());
                    jdbcTemplate.update("DELETE FROM outbox WHERE id = ?", event.getId()); // Delete invalid event
                }

            } catch (Exception e) {
                int newRetryCount = event.getRetryCount() + 1;
                if (newRetryCount >= MAX_RETRIES) {
                    log.error("[Relay] Max retries ({}) reached for event ID: {}. Marking as FAILED.",
                            MAX_RETRIES, event.getId(), e);
                    jdbcTemplate.update("UPDATE outbox SET status = 'FAILED', retry_count = ? WHERE id = ?",
                            newRetryCount, event.getId());
                } else {
                    log.warn("[Relay] Retry {}/{} for event ID: {}", newRetryCount, MAX_RETRIES, event.getId());
                    jdbcTemplate.update("UPDATE outbox SET retry_count = ? WHERE id = ?",
                            newRetryCount, event.getId());
                }
            }
        }
    }
}
