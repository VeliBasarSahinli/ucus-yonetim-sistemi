package com.example.reference_manager.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.Instant;
import lombok.Data;

// @MappedSuperclass:
// Bu sınıf tek başına bir veritabanı tablosu değildir.
// Ancak bu sınıfı miras alan (extend eden) diğer sınıflar, buradaki özellikleri kendi tablolarına kolon olarak eklerler.
// Yani "Ortak Miras Kutusu"dur.
@MappedSuperclass
@Data // Lombok: Getter, Setter, toString vb. metodları otomatik yazar. Kod
      // kirliliğini önler.
public abstract class BaseEntity {

    // @Id: Bu alanın tablonun birincil anahtarı (Primary Key) olduğunu söyler.
    // Kimlik numarası gibidir.
    @Id
    // @GeneratedValue: ID'nin nasıl üretileceğini belirler.
    // IDENTITY: Veritabanının otomatik artırma özelliğini kullanır (1, 2, 3...).
    // MySQL için en uygunudur.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: Veritabanındaki kolonun özelliklerini belirler.
    // name: Kolonun veritabanındaki adı.
    // nullable = false: Bu alan boş bırakılamaz (NOT NULL).
    // updatable = false: Kayıt bir kere oluşturulduktan sonra yaratılma tarihi
    // değiştirilemez.
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // Varsayılan olarak her kayıt aktif başlar.
    // "primitive boolean" (küçük harf) yerine "Wrapper Boolean" (büyük harf)
    // kullanımı null kontrolü açısından daha esnektir ama burada varsayılan değer
    // atadığımız için primitive de olurdu.
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // @PrePersist: Kayıt veritabanına İLK KEZ kaydedilmeden HEMEN ÖNCE bu metod
    // çalışır.
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now(); // Şu anki zamanı otomatik basar (UTC).
        this.isActive = true; // Garanti olsun diye tekrar set edilebilir.
    }

    // @PreUpdate: Kayıt veritabanında GÜNCELLENMEDEN HEMEN ÖNCE bu metod çalışır.
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now(); // Güncellenme tarihini yeniler (UTC).
    }
}
