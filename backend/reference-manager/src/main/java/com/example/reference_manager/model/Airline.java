package com.example.reference_manager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

// @Entity:
// Bu sınıfın artık gerçek bir veritabanı tablosu olduğunu söyler.
// BaseEntity @MappedSuperclass idi (hayaletti), ama bu @Entity (gerçek kanlı canlı tablo).
@Entity
// @Table: Veritabanındaki tablonun adını "airlines" olarak belirler.
// Genelde sınıf adları Tekil (Airline), tablo adları Çoğul (airlines) olur.
@Table(name = "airlines")
// @Data: Getter, Setter metodlarını yazar.
@Data
// @EqualsAndHashCode(callSuper = true):
// Lombok'a "Eşitlik kontrolü yaparken sadece bu sınıftaki alanlara bakma,
// Miras aldığın (BaseEntity) ID, created_at gibi alanları da hesaba kat" der.
@EqualsAndHashCode(callSuper = true)
public class Airline extends BaseEntity {

    // ICAO kodu benzersiz olmalı (Unique).
    // length = 3: ICAO kodları standart olarak 3-4 karakterdir, veritabanında
    // gereksiz yer ayırmayalım.
    @Column(name = "icao", unique = true, nullable = false, length = 4)
    private String icao;

    // IATA kodu benzersiz olmalı. Genelde 2-3 karakterdir.
    @Column(name = "iata", unique = true, nullable = false, length = 3)
    private String iata;

    // Şirket adı.
    @Column(name = "name", nullable = false)
    private String name;

    // ID, createDate, isActive gibi alanları yazmamıza gerek yok!
    // Çünkü "extends BaseEntity" dedik, onlar otomatik olarak miras geldi.
}
