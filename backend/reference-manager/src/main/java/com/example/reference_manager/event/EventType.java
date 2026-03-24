package com.example.reference_manager.event;

public enum EventType {
    CREATED,
    UPDATED,
    DELETED
}

// Enum (Enumeration), "Sabit Seçenekler Listesi" demektir. Bir değişkenin
// alabileceği değerler belliyse ve sınırlıysa kullanılır.
// Örnek: Haftanın Günleri. PAZARTESI, SALI... (8. gün diye bir şey yoktur).
// Neden String kullanmadık? Çünkü String kullanırsak "CREATE", "create",
// "Create", "CREAT" gibi hatalı yazımlar olabilir. Enum ile bu engellenir.
// String kullanırsan yanlışlıkla boşluk bırakıp " CREATED" veya harf hatası
// yapıp "CRAETED" yazabilirsin. Kod patlar.
// Enum kullanırsan, Java der ki: "Hop! EventType.CRAETED diye bir şey yok,
// düzeltmeden derlemem!" Seni korur.