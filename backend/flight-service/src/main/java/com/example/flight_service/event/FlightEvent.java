package com.example.flight_service.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

/**
 * Uçuş olay zarfı (Event Envelope) – Spec §5.4.1 uyumlu.
 *
 * Zorunlu alanlar:
 * - eventId : Her olayı benzersiz tanımlayan UUID
 * - flightId : Etkilenen uçuşun veritabanı ID'si
 * - eventType : CREATED | UPDATED | DELETED | CANCELLED
 * - payload : Uçuş verisinin tamamı (snapshot)
 * - createdAt : ISO 8601 / UTC zaman damgası
 * - producer : Olayı üreten servisin adı
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightEvent {

    private UUID eventId;

    private Long flightId;

    private EventType eventType;

    private Object payload;

    private Instant createdAt;

    @Builder.Default
    private String producer = "flight-service";
}
