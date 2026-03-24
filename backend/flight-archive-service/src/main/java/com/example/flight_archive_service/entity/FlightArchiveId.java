package com.example.flight_archive_service.entity;

import java.io.Serializable;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Composite Primary Key (Bileşik Birincil Anahtar) Sınıfı.
 * PostgreSQL partitioning kuralı gereği PK'nın içinde
 * Partition Key (createdAt) bulunmak zorundadır.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightArchiveId implements Serializable {
    private Long id;
    private Instant createdAt;
}
