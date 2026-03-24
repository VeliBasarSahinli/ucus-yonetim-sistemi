-- 1. Sequence oluştur
CREATE SEQUENCE IF NOT EXISTS flight_archives_id_seq START WITH 1 INCREMENT BY 1;

-- 2. Ana Tabloyu Oluştur (Partitioned Table)
CREATE TABLE IF NOT EXISTS archive_flights (
    id BIGINT NOT NULL DEFAULT nextval('flight_archives_id_seq'),
    created_at TIMESTAMP NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    flight_id BIGINT NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    producer VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    -- PostgreSQL Partitioning kuralı: PK, Partition Key'i (created_at) içermelidir.
    PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

-- 3. Default Partition (Eşleşmeyen tarihler buraya düşer - Güvenlik ağı)
CREATE TABLE IF NOT EXISTS archive_flights_default PARTITION OF archive_flights DEFAULT;

-- 4. Aylık Partition'lar (Örnek: 2024, 2025, 2026 yılları için)
-- Not: Gerçek hayatta bu tablolar pg_partman veya cron job ile otomatik oluşturulmalıdır.
-- Şimdilik manuel olarak beklenen tarih aralıklarını ekliyoruz.

-- 2024
CREATE TABLE IF NOT EXISTS archive_flights_2024_01 PARTITION OF archive_flights FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');
CREATE TABLE IF NOT EXISTS archive_flights_2024_02 PARTITION OF archive_flights FOR VALUES FROM ('2024-02-01') TO ('2024-03-01');
CREATE TABLE IF NOT EXISTS archive_flights_2024_03 PARTITION OF archive_flights FOR VALUES FROM ('2024-03-01') TO ('2024-04-01');
-- ... diğer 2024 ayları ...

-- 2025 (İçinde bulunduğumuz dönem)
CREATE TABLE IF NOT EXISTS archive_flights_2025_01 PARTITION OF archive_flights FOR VALUES FROM ('2025-01-01') TO ('2025-02-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_02 PARTITION OF archive_flights FOR VALUES FROM ('2025-02-01') TO ('2025-03-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_03 PARTITION OF archive_flights FOR VALUES FROM ('2025-03-01') TO ('2025-04-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_04 PARTITION OF archive_flights FOR VALUES FROM ('2025-04-01') TO ('2025-05-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_05 PARTITION OF archive_flights FOR VALUES FROM ('2025-05-01') TO ('2025-06-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_06 PARTITION OF archive_flights FOR VALUES FROM ('2025-06-01') TO ('2025-07-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_07 PARTITION OF archive_flights FOR VALUES FROM ('2025-07-01') TO ('2025-08-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_08 PARTITION OF archive_flights FOR VALUES FROM ('2025-08-01') TO ('2025-09-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_09 PARTITION OF archive_flights FOR VALUES FROM ('2025-09-01') TO ('2025-10-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_10 PARTITION OF archive_flights FOR VALUES FROM ('2025-10-01') TO ('2025-11-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_11 PARTITION OF archive_flights FOR VALUES FROM ('2025-11-01') TO ('2025-12-01');
CREATE TABLE IF NOT EXISTS archive_flights_2025_12 PARTITION OF archive_flights FOR VALUES FROM ('2025-12-01') TO ('2026-01-01');

-- 2026 (Gelecek planlaması)
CREATE TABLE IF NOT EXISTS archive_flights_2026_01 PARTITION OF archive_flights FOR VALUES FROM ('2026-01-01') TO ('2026-02-01');
CREATE TABLE IF NOT EXISTS archive_flights_2026_02 PARTITION OF archive_flights FOR VALUES FROM ('2026-02-01') TO ('2026-03-01');
CREATE TABLE IF NOT EXISTS archive_flights_2026_03 PARTITION OF archive_flights FOR VALUES FROM ('2026-03-01') TO ('2026-04-01');
CREATE TABLE IF NOT EXISTS archive_flights_2026_04 PARTITION OF archive_flights FOR VALUES FROM ('2026-04-01') TO ('2026-05-01');
CREATE TABLE IF NOT EXISTS archive_flights_2026_05 PARTITION OF archive_flights FOR VALUES FROM ('2026-05-01') TO ('2026-06-01');
