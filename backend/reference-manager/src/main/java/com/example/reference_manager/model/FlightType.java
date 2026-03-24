package com.example.reference_manager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "flight_types")
@Data
@EqualsAndHashCode(callSuper = true)
public class FlightType extends BaseEntity {
    @Column(name = "code", nullable = false, unique = true, length = 2)
    private String code;

    @Column(name = "description", nullable = false)
    private String description;

    // code- Description içeriği şu şekilde:
    // J- Scheduled (Tarifeli Sefer)
    // C- Charter (Özel Sefer)
    // F- Cargo (Kargo)
    // P- Positioning / Ferry
    // T- Training (Eğitim)
    // G- General Aviation
}
