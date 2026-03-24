package com.example.reference_manager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "stations")
@Data
@EqualsAndHashCode(callSuper = true)
public class Station extends BaseEntity {
    @Column(name = "icao", nullable = false, unique = true, length = 4)
    private String icao;

    @Column(name = "iata", nullable = false, unique = true, length = 3)
    private String iata;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "city")
    private String city;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;
}
