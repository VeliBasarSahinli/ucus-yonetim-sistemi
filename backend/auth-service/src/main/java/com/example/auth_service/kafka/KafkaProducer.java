package com.example.auth_service.kafka;

import com.example.auth_service.event.UserCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @NonNull
    private final String topicName;

    public KafkaProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @NonNull @Value("${app.kafka.topics.user-events}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    // D4 FIX: Added error handling for Kafka send failures
    public void sendUserCreatedEvent(UserCreatedEvent event) {
        logger.info("Sending UserCreatedEvent to topic '{}': {}", topicName, event.getUsername());
        kafkaTemplate.send(topicName, event).whenComplete((result, ex) -> {
            if (ex != null) {
                logger.error("ALERT: Kafka mesajı gönderilemedi - Topic: {}, User: {}, Hata: {}",
                        topicName, event.getUsername(), ex.getMessage(), ex);
            } else {
                logger.debug("Kafka mesajı başarıyla gönderildi - Topic: {}, Partition: {}, Offset: {}",
                        topicName,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
