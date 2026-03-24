# ✈️ Uçuş Yönetim Sistemi (UYS)

Uçuş Yönetim Sistemi (UYS), havayolu operasyon süreçlerini modellemek, yönetmek ve analiz etmek amacıyla geliştirilmiş modern, ölçeklenebilir ve olay güdümlü (event-driven) bir mikroservis platformudur. 

Bu projenin temel amacı; havayolları, istasyonlar, haritalar ve uçuş planları gibi referans verilerini merkezi olarak yönetirken, aynı zamanda uçuş eklendiğinde veya güncellendiğinde bu verileri gerçek zamanlı olarak bir arşiv sistemine aktarmaktır. Bu sayede operasyonel yük hafifletilmiş ve raporlama altyapısı güçlendirilmiştir.

## 🚀 Projenin Amacı ve Kullanım Alanları

- **Merkezi Veri Yönetimi**: Uçak tipleri, havalimanları ve uçuş tipleri gibi referans verilerini tek bir noktadan yönetmek.
- **Operasyonel Uçuş Takibi**: Yeni uçuşların sisteme güvenli bir şekilde eklenmesi, doğrulanması ve listelenmesi.
- **Olay Tabanlı Arşivleme (Event Sourcing)**: Herhangi bir uçuş işlemi yapıldığında bu durumu Kafka üzerinden asenkron bir şekilde arşiv servislerine iletmek.
- **Hızlı Okuma & Önbellekleme**: Referans verilerinin her seferinde büyük veritabanlarından sorgulanması yerine Redis üzerinden milisaniyeler içerisinde servis edilmesi.

---

## 🏗️ Mimari ve Kullanılan Teknolojiler

Proje, güncel yazılım mühendisliği prensipleri gözetilerek **Microservice** (Mikroservis) mimarisi ile inşa edilmiştir.

### 🔹 Arka Uç (Backend) - Spring Boot
*Tüm arka uç servisleri Java ve Spring Boot çerçevesi kullanılarak geliştirilmiştir.*
1. **API Gateway (`api-gateway`)**: Gelen tüm istekleri karşılayan, güvenlik doğrulamasını (JWT Token) yapan ve istekleri ilgili mikroservislere yönlendiren kapı.
2. **Auth Service (`auth-service`)**: Kullanıcıların giriş yapmasını (Login), yetkilendirilmesini (Role-based access) ve JWT token'larının oluşturulmasını sağlar. (MySQL kullanır).
3. **Reference Manager (`reference-manager`)**: Sistemdeki tüm havayolu, uçak türü ve havalimanı verilerini yönetir. Okuma işlemlerinin çok hızlı olması için verileri **Redis** önbelleğinde tutar. (MySQL kullanır).
4. **Flight Service (`flight-service`)**: Ana operasyonel servistir. Uçuş kayıtlarını ekler ve günceller. Uçuş eklendiği anda doğrulamaları Redis üzerinden yapar ve sonucu **Kafka** kuyruğuna olay (Event) olarak fırlatır. (MySQL kullanır).
5. **Flight Archive Service (`flight-archive-service`)**: Kafka'yı dinleyen tüketici (consumer) servistir. Flight Service'ten gelen olayları anında yakalayarak uzun vadeli depolama için **PostgreSQL** veritabanına kaydeder. Raporlama bu veritabanından yapılır.

### 🔹 Ön Uç (Frontend) - Vue 3 & Vite
- Sistem arayüzü **Vue 3** çerçevesiyle geliştirilmiştir.
- Hızlı derleme için **Vite**, esnek ve modern tasarımlar için **Tailwind CSS** kullanılmıştır.
- Kullanıcıların uçuş eklemesi, verilerini görmesi ve dashboard üzerinden sistemi izlemesi için zengin bileşenlere sahiptir.

### 🔹 Altyapı ve Veri Kaynakları (Infrastructure)
- **Docker & Docker Compose**: Sistemin herhangi bir makinede tek tuşla, veritabanları ile birlikte ayağa kalkmasını sağlayan konteyner altyapısı.
- **Apache Kafka & Zookeeper**: Mikroservisler arası asenkron olay iletimi (Event stream) için.
- **Redis**: Uçuş ve referans verilerinde veritabanı yükünü düşürmek ve yanıt sürelerini hızlandırmak için önbellek (Cache) olarak kullanılmıştır.
- **Veritabanları**: 
  - *MySQL* (2 Adet): Biri Reference Manager & Auth, diğeri Flight Service için ayrılmıştır (Veritabanı bazlı izolasyon).
  - *PostgreSQL*: Arşiv ve analitik raporlamalar için yapılandırılmıştır.

---

## 🛠️ Kurulum ve Kullanım Talimatları

Projeyi bilgisayarınıza indirip çalıştırmak için sisteminizde aşağıdaki uygulamaların yüklü olması gerekir:
- **Git**
- **Docker** ve **Docker Compose**
- **Node.js** (Sadece Frontend'i ayrıca geliştirmek/başlatmak isterseniz gereklidir, v18+ önerilir)
- *(Opsiyonel)* Java 17+ ve Maven (Servisleri kod üzerinden derleyecekseniz)

### Adım Adım Çalıştırma

**1. Projeyi Bilgisayarınıza İndirin:**
```bash
git clone <github-repo-url>
cd uçuş-yönetim-sistemi
```

**2. Altyapı (Infrastructure) Ayarlarını Yapın:**
```bash
cd infrastructure
# Örnek ortam değişkenleri dosyasını kopyalayarak asıl .env dosyasını oluşturun:
cp .env.example .env
```
> *Not: `.env` dosyası içindeki şifreler geliştirme ortamı için `dbrm`, `dbfs` vb. olarak varsayılan bırakılmıştır, değiştirmeden devam edebilirsiniz.*

**3. Sistemleri (Konteynerleri ve Mikroservisleri) Ayağa Kaldırın:**
Aynı klasör (`infrastructure`) içindeyken sistemin tamamını başlatmak için şu komutu çalıştırın:
```bash
docker compose up -d
```
Docker tüm veritabanlarını, Kafka'yı, Redis'i ve 5 ayrı Spring Boot mikroservisini indirip/derleyip ayağa kaldıracaktır. *(İlk kurulum makinenizin ve internetinizin hızına göre 2-5 dakika sürebilir).*

**4. Veritabanını Test Verisiyle Doldurun (Seed):**
Sistem temiz kurulduğu için başlangıçta içiboş olacaktır. Örnek uçuş bilgilerini ve referans havalimanlarını yüklemek için:
```bash
./populate_data.sh
```

**5. Frontend'i (Kullanıcı Arayüzünü) Başlatın:**
Yeni bir terminal penceresi açıp proje kök dizinine gidin, ardından sırasıyla:
```bash
cd frontend
npm install
npm run dev
```

**6. Sisteme Giriş Yapın:**
- Tarayıcınızda [http://localhost:5173](http://localhost:5173) adresine gidin.
- Şu bilgilerle sisteme giriş yapın:
  - **Kullanıcı Adı:** `admin`
  - **Şifre:** `password`

---

## 🧑‍💻 Mimari Görselleştirme (Platform Özeti)

```text
[ Vue 3 Frontend UI ] (Port: 5173)
        │
      (REST)
        ▼
[ API Gateway ] (Port: 8080) ----- (Security JWT) ---- [ Auth Service ] (Port: 8085)
        │
   ┌────┴─────────────────────────────┐
   ▼                                  ▼
[ Flight Service ] (Port: 8082)    [ Reference Manager ] (Port: 8083)
   │               (REST / Redis Cache)               │
   │──────────────────────────────────────────────────│
   ▼                                                  ▼
(MySQL: dbfs)                                    (MySQL: dbrm)
   │
[Kafka: flight.events Topic]
   │
   ▼
[ Flight Archive Service ] (Port: 8084)
   │
   ▼
(PostgreSQL: pgdata)
```

Artık sisteme uçuş ekleyebilir, referans verilerini güncelleyebilir ve değişikliklerin mikroservisler arasında nasıl akıp Kafka üzerinden yansıdığını deneyimleyebilirsiniz! İyi ucuşlar! 🛫
