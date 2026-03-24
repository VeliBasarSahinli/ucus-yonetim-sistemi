package com.example.reference_manager.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

/**
 * Referans veri olay zarfı (Event Envelope) – Spec §5.4.1 uyumlu.
 *
 * Zorunlu alanlar:
 * - eventId : Her olayı benzersiz tanımlayan UUID
 * - entityType : Etkilenen varlık tipi (AIRLINE, STATION, AIRCRAFT, ROUTE,
 * FLIGHT_TYPE)
 * - entityId : Etkilenen kaydın veritabanı ID'si
 * - eventType : CREATED | UPDATED | DELETED
 * - payload : Değişen nesnenin snapshot'ı
 * - createdAt : ISO 8601 / UTC zaman damgası
 * - producer : Olayı üreten servisin adı
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceEvent {
    private UUID eventId;
    private String entityType;
    private Long entityId;
    private EventType eventType;
    private Object payload;
    private Instant createdAt;

    @Builder.Default
    private String producer = "reference-manager";
}
