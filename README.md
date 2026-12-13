# KodaDesk — HelpDesk Management System

KodaDesk adalah aplikasi RESTful HelpDesk Management System yang dibangun menggunakan Java dan Spring Boot. Aplikasi ini menyediakan fitur pengelolaan tiket bantuan, kategori, lampiran, pencarian dan penyaringan tiket, ekspor CSV, serta monitoring aplikasi.

## Fitur Utama

### 1. Pengelolaan Tiket (Ticket Management)
- Membuat, melihat, memperbarui, dan menghapus tiket.
- Pembuatan report number unik secara otomatis.
- Tingkat prioritas tiket: `LOW`, `MEDIUM`, `HIGH`, dan `CRITICAL`.
- Status tiket: `OPEN`, `IN_PROGRESS`, `RESOLVED`, dan `CLOSED`.
- Relasi tiket dengan kategori.
- Validasi request dan penerapan business rule.

### 2. Pengelolaan Kategori (Category Management)
- Membuat, melihat, memperbarui, dan menghapus kategori.
- Validasi data kategori.
- Penyimpanan data menggunakan in-memory repository.

### 3. Pengelolaan Lampiran (Attachment Management)
- Mengunggah dan mengunduh lampiran tiket.
- Menghapus lampiran.
- Validasi ukuran dan ekstensi file.
- Verifikasi MIME type dan file signature menggunakan Apache Tika.
- Penggunaan nama file yang dibuat oleh server.
- Perlindungan terhadap path traversal.
- Lokasi penyimpanan file yang dapat dikonfigurasi.

Format file yang didukung: PDF, PNG, JPG, dan JPEG.

### 4. Pencarian, Filter, Pengurutan, dan Ekspor
- Pencarian tiket berdasarkan report number, judul, nama pelapor, dan email pelapor.
- Filter berdasarkan kategori, prioritas, dan status.
- Pengurutan berdasarkan judul, prioritas, status, report number, dan tanggal pembuatan.
- Pengurutan ascending dan descending.
- Pagination.
- Ekspor data tiket yang telah difilter ke CSV.
- CSV escaping dan perlindungan terhadap CSV formula injection.

### 5. Pemrosesan Request dan Keamanan
- Servlet Filter untuk request logging dan security headers.
- HandlerInterceptor untuk pencatatan siklus pemrosesan request.
- Spring AOP untuk mengukur waktu eksekusi service.
- Correlation ID menggunakan MDC.
- Konfigurasi CORS.
- Security headers pada HTTP response.

### 6. Logging dan Monitoring
- Logging menggunakan SLF4J dan Logback.
- Correlation ID pada application logs.
- Spring Boot Actuator.
- Endpoint health dan informasi aplikasi.
- Monitoring JVM dan HTTP metrics.
- Prometheus metrics endpoint.
- Konfigurasi informasi saat aplikasi dijalankan.

### 7. Dokumentasi API
- Dokumentasi API berbasis OpenAPI.
- Scalar sebagai antarmuka dokumentasi API.
- Eksplorasi dan pengujian endpoint secara interaktif.

### 8. Pengujian
- JUnit 5.
- Mockito.
- Spring Boot Testing.
- MockMvc untuk pengujian controller.
- Unit test untuk service, repository, validator, dan mapper.
- Integration test untuk memastikan application context dapat berjalan.

---

## Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java 25 | Bahasa pemrograman |
| Spring Boot 4.2.0 | Backend framework |
| Maven | Build dan dependency management |
| Spring WebMVC | Pengembangan REST API |
| Spring Validation | Validasi request |
| Spring AOP | Monitoring waktu eksekusi |
| Apache Tika 4.2.0 | Validasi konten file |
| Spring Boot Actuator | Monitoring aplikasi |
| Micrometer Prometheus | Integrasi metrics |
| SpringDoc OpenAPI | Spesifikasi dokumentasi API |
| Scalar | Antarmuka dokumentasi API |
| Lombok | Mengurangi boilerplate code |
| JUnit 5 | Pengujian |
| Mockito | Mocking dan unit testing |
| MockMvc | Pengujian controller |

---

## Struktur Proyek

Proyek menggunakan struktur berlapis dengan package yang dikelompokkan berdasarkan tanggung jawab masing-masing.

```text
HelpDeskManagementSystem/
├── src/
│   ├── main/
│   │   ├── java/com/example/HelpDeskManagementSystem/
│   │   │   ├── Aspect/
│   │   │   ├── Attachment/
│   │   │   ├── Category/
│   │   │   ├── Config/
│   │   │   ├── Exceptions/
│   │   │   ├── Filter/
│   │   │   ├── Interceptor/
│   │   │   ├── Mapper/
│   │   │   ├── Runner/
│   │   │   └── Ticket/
│   │   └── resources/
│   └── test/
├── storage/
├── pom.xml
└── README.md
```

### Tanggung Jawab Package

| Package | Tanggung Jawab |
|---|---|
| `Aspect` | Monitoring waktu eksekusi service |
| `Attachment` | Pengelolaan, validasi, dan penyimpanan lampiran |
| `Category` | Pengelolaan kategori |
| `Config` | Konfigurasi aplikasi, CORS, storage, dan Scalar |
| `Exceptions` | Global exception handling dan custom exception |
| `Filter` | Request logging dan security headers |
| `Interceptor` | Logging siklus pemrosesan HTTP request |
| `Mapper` | Mapping entity dan DTO |
| `Runner` | Informasi saat aplikasi dijalankan |
| `Ticket` | Pengelolaan tiket, pencarian, pagination, dan ekspor CSV |

---

## Persyaratan

Sebelum menjalankan aplikasi, pastikan perangkat sudah memiliki:

- Java Development Kit (JDK) 25.
- Apache Maven.
- Git.

Periksa instalasi melalui terminal:

```bash
java -version
mvn -version
git --version
```

## Instalasi

Clone repository:

```bash
git clone <URL_REPOSITORY_GITHUB>
```

Masuk ke direktori proyek:

```bash
cd HelpDeskManagementSystem
```

## Menjalankan Aplikasi

Secara default, aplikasi menggunakan profile `dev`.

Jalankan aplikasi menggunakan Maven:

```bash
mvn spring-boot:run
```

Aplikasi akan berjalan pada:

```text
http://localhost:8080
```

Untuk menjalankan aplikasi menggunakan profile production:

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Pastikan konfigurasi production dan environment variable yang diperlukan sudah disiapkan sebelum menjalankan profile tersebut.

---

## Konfigurasi Aplikasi

Konfigurasi aplikasi dikelola menggunakan Spring Boot Properties.

### Konfigurasi Umum

Konfigurasi dasar aplikasi:

```properties
spring.application.name=HelpDeskManagementSystem

app.storage.location=./storage/attachments
app.storage.max-file-size=5MB

spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=6MB

spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}
```

### Konfigurasi CORS

Pada lingkungan development, aplikasi mengizinkan origin berikut:

```text
http://localhost:5173
http://localhost:5174
```

HTTP method yang diizinkan:

```text
GET, POST, PUT, PATCH, DELETE, OPTIONS
```

Header yang diizinkan:

```text
Content-Type, Authorization, Accept, X-Correlation-ID
```

### Penyimpanan Lampiran

Direktori penyimpanan lampiran secara default:

```text
./storage/attachments
```

Ukuran maksimal satu file adalah 5 MB.

---

## Dokumentasi API

KodaDesk menggunakan Scalar sebagai antarmuka dokumentasi API interaktif.

Jalankan aplikasi terlebih dahulu, kemudian akses:

| Resource | URL |
|---|---|
| Scalar UI | `http://localhost:8080/scalar` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |

Melalui Scalar, pengguna dapat melihat daftar endpoint, memeriksa struktur request dan response, serta mencoba API secara langsung.

---

## Daftar Endpoint API

Seluruh endpoint aplikasi menggunakan base path `/api`.

### Ticket Endpoints

| Method | Endpoint | Deskripsi |
|---|---|---|
| POST | `/api/tickets` | Membuat tiket |
| GET | `/api/tickets` | Mencari dan melakukan pagination tiket |
| GET | `/api/tickets/{id}` | Mengambil tiket berdasarkan ID |
| GET | `/api/tickets/report/{reportNumber}` | Mengambil tiket berdasarkan report number |
| PUT | `/api/tickets/{id}` | Memperbarui tiket |
| DELETE | `/api/tickets/{id}` | Menghapus tiket |
| GET | `/api/tickets/export` | Mengekspor tiket ke CSV |

#### Parameter Pencarian dan Pagination

| Parameter | Deskripsi |
|---|---|
| `search` | Pencarian berdasarkan report number, judul, nama pelapor, atau email |
| `categoryId` | Filter berdasarkan ID kategori |
| `priority` | Filter berdasarkan prioritas tiket |
| `status` | Filter berdasarkan status tiket |
| `sortBy` | Kolom yang digunakan untuk pengurutan |
| `direction` | Arah pengurutan: `ASC` atau `DESC` |
| `page` | Nomor halaman dimulai dari 0, default `0` |
| `size` | Jumlah data per halaman, default `10`, maksimal `100` |

Contoh request:

```http
GET /api/tickets?search=network&priority=HIGH&status=OPEN&page=0&size=10
```

### Category Endpoints

| Method | Endpoint | Deskripsi |
|---|---|---|
| POST | `/api/categories` | Membuat kategori |
| GET | `/api/categories` | Mengambil seluruh kategori |
| GET | `/api/categories/{id}` | Mengambil kategori berdasarkan ID |
| PUT | `/api/categories/{id}` | Memperbarui kategori |
| DELETE | `/api/categories/{id}` | Menghapus kategori |

### Attachment Endpoints

| Method | Endpoint | Deskripsi |
|---|---|---|
| POST | `/api/tickets/{ticketId}/attachments` | Mengunggah lampiran tiket |
| GET | `/api/tickets/{ticketId}/attachments` | Mengambil daftar lampiran tiket |
| GET | `/api/attachments/{attachmentId}/download` | Mengunduh lampiran |
| DELETE | `/api/attachments/{attachmentId}` | Menghapus lampiran |

Untuk mengunggah file, gunakan format `multipart/form-data` dengan nama field:

```text
file
```

---

## Monitoring Aplikasi

KodaDesk menyediakan endpoint Spring Boot Actuator untuk monitoring aplikasi.

| Endpoint | Deskripsi |
|---|---|
| `/actuator/health` | Status kesehatan aplikasi |
| `/actuator/info` | Informasi aplikasi |
| `/actuator/metrics` | Daftar metrics aplikasi |
| `/actuator/prometheus` | Metrics dalam format Prometheus |

Contoh request:

```http
GET http://localhost:8080/actuator/health
```

---

## Menjalankan Pengujian

Untuk menjalankan seluruh test:

```bash
mvn clean test
```

Test suite mencakup:

- Attachment service dan validator.
- Attachment repository.
- Attachment controller.
- Category service dan controller.
- Ticket service dan controller.
- Ticket mapper.
- CSV exporter.
- Spring application context.

---

## Catatan Penyimpanan Data

Saat ini KodaDesk menggunakan in-memory repository untuk menyimpan data tiket, kategori, dan metadata lampiran.

Hal yang perlu diperhatikan:

- Data tiket dan kategori tidak bersifat persisten dan akan hilang ketika aplikasi dijalankan ulang.
- Metadata lampiran disimpan di memori.
- File lampiran yang diunggah disimpan secara fisik pada direktori filesystem yang telah dikonfigurasi.
- File lampiran secara fisik dapat tetap tersimpan setelah aplikasi restart, meskipun metadata di memori sudah hilang.

Implementasi ini ditujukan untuk mendemonstrasikan arsitektur backend dan pengembangan REST API tanpa memerlukan database eksternal.

---

## Pengembangan Selanjutnya

Beberapa pengembangan yang dapat dipertimbangkan:

- Integrasi database untuk penyimpanan data persisten.
- Authentication dan role-based authorization.
- Automated deployment.
- Centralized monitoring dan logging.
- Cloud-based attachment storage.

---

## Lisensi

Proyek ini dikembangkan sebagai bagian dari kegiatan pembelajaran backend development bootcamp.