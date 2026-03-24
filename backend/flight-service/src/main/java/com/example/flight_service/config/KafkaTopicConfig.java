package com.example.flight_service.config;

import java.util.Objects;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@SuppressWarnings("null")
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.flight-events}")
    private String flightEventsTopic;

    // 14 gün = 14 * 24 * 60 * 60 * 1000 ms
    private static final String RETENTION_14_DAYS = String.valueOf(14L * 24 * 60 * 60 * 1000);

    @Bean
    public NewTopic flightEventsTopic() {
        return TopicBuilder.name(Objects.requireNonNull(flightEventsTopic, "Topic name cannot be null"))
                .partitions(3)
                .replicas(1) // 1 node Kafka ortamı
                .config(TopicConfig.RETENTION_MS_CONFIG, RETENTION_14_DAYS)
                .build();
    }

    @Bean
    public NewTopic flightEventsDltTopic() {
        return TopicBuilder.name(flightEventsTopic + ".DLT")
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, RETENTION_14_DAYS)
                .build();
    }
}
