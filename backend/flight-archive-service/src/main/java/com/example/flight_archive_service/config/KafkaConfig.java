package com.example.flight_archive_service.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class KafkaConfig {

    private final MeterRegistry meterRegistry;

    @org.springframework.beans.factory.annotation.Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Bean
    public org.apache.kafka.clients.admin.NewTopic dltTopic() {
        // Orijinal topic ile aynı partition sayısında olması önerilir
        return org.springframework.kafka.config.TopicBuilder.name("flight.events.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public CommonErrorHandler errorHandler(KafkaOperations<Object, Object> template) {
        // Prometheus sayacı oluştur (Döküman isteği: Alerting için)
        Counter dltCounter = Counter.builder("flight_archive_dlt_total")
                .description("DLT'ye gönderilen hatalı mesaj sayısı")
                .register(meterRegistry);

        // 1. DLT Kurtarıcısı: 5 deneme başarısız olursa mesajı .DLT topic'ine atar
        @SuppressWarnings("null")
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template,
                (record, ex) -> {
                    log.error(
                            "ALERT: DLT_PUSHED - Mesaj işlenemedi ve DLT'ye gönderiliyor. Topic: {}, Offset: {}, Hata: {}",
                            record.topic(), record.offset(), ex.getMessage());
                    dltCounter.increment();
                    return new TopicPartition(record.topic() + ".DLT", record.partition());
                });

        // 2. Hata Yöneticisi: 5 Deneme (Döküman Madde 5.4.5) - 2 saniye aralıklarla
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, new FixedBackOff(2000L, 5L));

        // 3. Veritabanı Kesintisi Kontrolü (Senin isteğin: Uyku Modu)
        errorHandler.setRetryListeners((record, ex, deliveryAttempt) -> {
            if (ex.getCause() instanceof DataAccessResourceFailureException ||
                    ex.getMessage().contains("Connection refused")) {

                log.error("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                log.error("CRITICAL ERROR: VERİTABANI BAĞLANTISI KOPUK!");
                log.error("Sistem 'Uyku Modu'na geçiyor. Kafka tüketimi durdurulacak.");
                log.error("Lütfen veritabanını kontrol edin ve sorunu çözdükten sonra servisi YENİDEN BAŞLATIN.");
                log.error("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

                // Konteyneri (Listener) durdur
                throw new RuntimeException("DB_DOWN_CRITICAL_STOP");
            }
        });

        // Deserialization hatalarını (o sonsuz akışı) doğrudan DLT'ye gönder, deneme
        // yapma!
        errorHandler
                .addNotRetryableExceptions(org.springframework.kafka.support.serializer.DeserializationException.class);
        errorHandler.addNotRetryableExceptions(com.fasterxml.jackson.core.JsonProcessingException.class);
        errorHandler.addNotRetryableExceptions(org.apache.kafka.common.errors.SerializationException.class);

        return errorHandler;
    }
}
