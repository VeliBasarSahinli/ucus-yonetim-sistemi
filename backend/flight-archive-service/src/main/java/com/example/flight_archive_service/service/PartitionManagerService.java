package com.example.flight_archive_service.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class PartitionManagerService {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        log.info("Veritabanı bölümleme (partitioning) kontrolü başlatılıyor...");

        // 1. Ana tabloyu oluştur (e意 if not exists)
        createBaseTable();

        // 2. Bu ayın partisyonunu oluştur
        createPartitionForDate(LocalDate.now());

        // 3. Bir sonraki ayın partisyonunu oluştur (Önleyici)
        createPartitionForDate(LocalDate.now().plusMonths(1));
    }

    private void createBaseTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS archive_flights (
                    id BIGINT NOT NULL,
                    created_at TIMESTAMPTZ NOT NULL,
                    event_id VARCHAR(255) NOT NULL,
                    flight_id BIGINT NOT NULL,
                    event_type VARCHAR(50) NOT NULL,
                    producer VARCHAR(100) NOT NULL,
                    payload TEXT NOT NULL,
                    PRIMARY KEY (id, created_at)
                ) PARTITION BY RANGE (created_at);

                CREATE SEQUENCE IF NOT EXISTS flight_archives_id_seq START WITH 1 INCREMENT BY 1;
                """;
        try {
            jdbcTemplate.execute(sql);
            log.info("Ana tablo 'archive_flights' kontrol edildi/oluşturuldu.");
        } catch (Exception e) {
            log.error("Ana tablo oluşturulurken hata: {}", e.getMessage());
        }
    }

    private void createPartitionForDate(LocalDate date) {
        String yearMonth = date.format(DateTimeFormatter.ofPattern("yyyy_MM"));
        String tableName = "archive_flights_y" + yearMonth;

        // Ayın başlangıcı ve bir sonraki ayın başlangıcı (Range sınırları)
        LocalDate startOfMonth = date.withDayOfMonth(1);
        LocalDate startOfNextMonth = startOfMonth.plusMonths(1);

        String sql = "CREATE TABLE IF NOT EXISTS " + tableName + " PARTITION OF archive_flights " +
                "FOR VALUES FROM ('" + startOfMonth.format(DateTimeFormatter.ISO_LOCAL_DATE) + "') " +
                "TO ('" + startOfNextMonth.format(DateTimeFormatter.ISO_LOCAL_DATE) + "')";

        try {
            jdbcTemplate.execute(sql);
            log.info("Partisyon tablosu kontrol edildi/oluşturuldu: {}", tableName);
        } catch (Exception e) {
            log.error("Partisyon oluşturma hatası ({}): {}", tableName, e.getMessage());
        }
    }
}
