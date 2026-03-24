package com.example.flight_archive_service.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.SequenceGenerator;
import lombok.Data;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "archive_flights")
@Data
@IdClass(FlightArchiveId.class)
public class FlightArchive implements Persistable<FlightArchiveId> {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "flight_archives_seq")
    @SequenceGenerator(name = "flight_archives_seq", sequenceName = "flight_archives_id_seq", allocationSize = 1)
    private Long id;

    @Id
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(name = "flight_id", nullable = false)
    private Long flightId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "producer", nullable = false)
    private String producer;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Transient
    private boolean isNew = true;

    @Override
    public FlightArchiveId getId() {
        return new FlightArchiveId(id, createdAt);
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}
