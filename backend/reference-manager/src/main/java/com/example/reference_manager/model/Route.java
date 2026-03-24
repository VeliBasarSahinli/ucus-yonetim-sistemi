package com.example.reference_manager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
// @Table: Veritabanında "routes" adında bir tablo oluşturur.
// uniqueConstraints: Bu tabloya "Kombinasyon Kuralı" ekler.
// Anlamı: "origin_station_id" ve "destination_station_id" kolonlarının ikilisi
// BENZERSİZ olmalı.
// Yani: IST -> ESB rotası bir kere eklendiyse, aynı yöne ikinci bir kayıt
// açılamaz.
@Table(name = "routes", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "origin_station_id", "destination_station_id" })
})
@Data
// @EqualsAndHashCode(callSuper = true):
// Java'da eşitlik kontrolü (equals) yaparken sadece bu sınıftaki (origin,
// destination) alanlara bakma!
// Miras aldığın (BaseEntity) ID alanına da bak.
// Eğer bunu yazmazsak, ID'leri farklı (10 ve 20) ama rotaları aynı (IST-ESB)
// olan iki kaydı "AYNI ŞEY" sanar.
@EqualsAndHashCode(callSuper = true)
public class Route extends BaseEntity {
    // @ManyToOne: "Çoktan Bire" ilişki.
    // Anlamı: "Bir Rota'nın sadece 1 kalkış noktası vardır. Ama bir İstasyon, çok
    // sayıda Rota'nın kalkış noktası olabilir."
    @ManyToOne
    // @JoinColumn: Bu ilişkinin veritabanında hangi isimle tutulacağını söyler.
    // Genelde "tablo_id" formatı kullanılır (station_id gibi).
    // nullable = false: Kalkış noktası olmayan bir rota olamaz!
    @JoinColumn(name = "origin_station_id", nullable = false)
    private Station origin;

    @ManyToOne
    @JoinColumn(name = "destination_station_id", nullable = false)
    private Station destination;
}
