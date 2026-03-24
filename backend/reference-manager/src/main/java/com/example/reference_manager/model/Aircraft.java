package com.example.reference_manager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "aircrafts")
@Data
@EqualsAndHashCode(callSuper = true)
public class Aircraft extends BaseEntity {
    @Column(name = "type_code", nullable = false, unique = true, length = 10)
    private String typeCode;

    @Column(name = "model", length = 100)
    private String model;

    @Column(name = "manufacturer", nullable = false, length = 50)
    private String manufacturer;

    @Column(name = "seats", nullable = false)
    private Integer seats;

}
