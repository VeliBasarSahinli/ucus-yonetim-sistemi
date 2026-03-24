package com.example.reference_manager.config;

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

    @Value("${app.kafka.topics.reference-events}")
    private String referenceEventsTopic;

    // 14 gün = 14 * 24 * 60 * 60 * 1000 ms
    private static final String RETENTION_14_DAYS = String.valueOf(14L * 24 * 60 * 60 * 1000);

    @Bean
    public NewTopic referenceEventsTopic() {
        return TopicBuilder.name(Objects.requireNonNull(referenceEventsTopic, "Topic name cannot be null"))
                .partitions(3)
                .replicas(1) // 1 node Kafka ortamı
                .config(TopicConfig.RETENTION_MS_CONFIG, RETENTION_14_DAYS)
                .build();
    }
}
