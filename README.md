# IMMAPA Management System

Sistem Manajemen Internal **IMMAPA** untuk pengelolaan periode kabinet, divisi, keanggotaan beserta riwayat status, program kerja, monitoring berbasis 5 indikator, penilaian divisi & anggota, aspirasi publik/internal, penghargaan (Best Division & Best Staff), serta laporan eksekutif.

---

## Ringkasan Arsitektur

- **Back-End (`backend/`)**
  - **Framework:** Spring Boot 3.4.5 (Java 21), Spring Web, Spring Data JPA, Spring Validation.
  - **Keamanan & Autentikasi:** Spring Security (Stateless JWT + Refresh Token dengan rotasi dan pencabutan saat logout).
  - **Otorisasi Periode Kabinet:** *Strict deny-by-default* melalui `PeriodAccessAuthorizationService`. Hanya **SEKJEN** pemilik periode kabinet yang memiliki akses penuh (baca & tulis). Pengguna lain (termasuk SEKJEN lain, `READ_ONLY_USER`, `PENGURUS`, `KETUA_UMUM`) hanya dapat melakukan operasi `GET` apabila diberikan izin eksplisit pada `period_access_grants`, dan akses langsung berhenti saat izin dicabut.
  - **Database & Migrasi:** MySQL 8 dengan Flyway (`classpath:db/migration`, `V1`–`V4`). Untuk pengujian otomatis, tersedia profil `test` menggunakan H2 *in-memory database*.
  - **Dokumentasi API:** OpenAPI / Swagger UI (`springdoc-openapi-starter-webmvc-ui`).

- **Front-End (Root `/`)**
  - **Stack:** React 18, TypeScript, Vite 6, Tailwind CSS v4, React Router DOM v6, Recharts, Lucide React.
  - **Integrasi API:** `src/services/apiClient.ts` dan `src/services/immapaApi.ts` menggunakan `VITE_API_BASE_URL` (default `http://localhost:8080/api`) dengan manajemen JWT + automatic token refresh.

---

## Kredensial Akun Awal Sekjen

Saat aplikasi Back-End pertama kali dijalankan, `DataSeeder` otomatis membuat akun awal **SEKJEN** jika belum ada SEKJEN aktif:

| Field | Nilai Default |
|---|---|
| Username | `sekjen` |
| Email | `sekjen@immapa.org` |
| Password | `Sekjen@2026` |
| Role | `SEKJEN` |

> **Catatan:** Kredensial di atas dapat diubah melalui environment variable `SEED_SEKJEN_USERNAME`, `SEED_SEKJEN_EMAIL`, `SEED_SEKJEN_PASSWORD`, dan `SEED_SEKJEN_FULL_NAME` (lihat `.env.example`).

---

## Daftar Endpoint Penting

### 1. Autentikasi (`/api/auth`)
- `POST /api/auth/login` — Login dengan `usernameOrEmail` (username/email) & `password`, mengembalikan `accessToken` dan `refreshToken`.
- `POST /api/auth/refresh` — Memperbarui `accessToken` menggunakan `refreshToken`.
- `POST /api/auth/logout` — Mencabut `refreshToken`.
- `GET /api/auth/me` — Mengambil profil pengguna yang sedang login.

### 2. Periode Kabinet & Izin Akses
- `GET /api/cabinet-periods`, `GET /api/cabinet-periods/{id}`, `POST /api/cabinet-periods`, `PUT /api/cabinet-periods/{id}` — Manajemen periode kabinet.
- `GET /api/access-permissions`, `POST /api/access-permissions`, `DELETE /api/access-permissions/{id}` — Pemberian dan pencabutan akses `READ_ONLY` per periode kabinet.

### 3. Divisi, Anggota & Riwayat Keanggotaan
- `GET/POST/PUT /api/divisions` — Manajemen divisi per periode kabinet.
- `GET/POST/PUT /api/members`, `GET /api/members/{id}` — Manajemen anggota.
- `PATCH /api/members/{id}/status` — Perubahan status anggota (`AKTIF`, `BELUM_AKTIF`, `MENGUNDURKAN_DIRI`, `DIBERHENTIKAN`) yang otomatis tercatat di riwayat.
- `GET /api/members/{id}/history` — Melihat riwayat perubahan status keanggotaan.

### 4. Program Kerja & Monitoring (5 Indikator)
- `GET/POST/PUT /api/work-programs` — Manajemen program kerja.
- `GET /api/monitoring/indicators` — Daftar 5 indikator tetap monitoring.
- `GET/POST/PUT /api/monitoring`, `GET /api/monitoring/{id}` — Laporan monitoring; backend memvalidasi tepat 5 indikator dan menghitung `totalScore` serta `category` (`SANGAT_BAIK`, `BAIK`, `CUKUP`, `PERLU_PERBAIKAN`).

### 5. Penilaian, Penghargaan & Laporan
- `GET/POST/PUT /api/division-assessments` & `/api/member-assessments` — Penilaian kinerja divisi & anggota.
- `GET/POST /api/awards` — Manajemen penghargaan (Best Division & Best Staff).
- `GET /api/reports/...` — Rekap dan laporan eksekutif.

### 6. Aspirasi Internal & Publik
- `GET/POST/PUT /api/aspiration-forms`, `PATCH /api/aspiration-forms/{id}/status` — Manajemen formulir aspirasi (`OPEN` / `CLOSED`).
- `GET /api/aspiration-forms/{id}/responses` & `GET /api/aspirations` — Daftar aspirasi (hanya dapat diakses pengguna berwenang pada periode terkait).
- `PATCH /api/aspirations/{id}/status` — Pembaruan status tindak lanjut aspirasi.
- `GET /api/public/aspirations/forms/{token}` — Mengakses formulir aspirasi publik (hanya saat `OPEN`).
- `POST /api/public/aspirations/forms/{token}/submit` — Mengirim aspirasi publik (jika `isAnonymous=true`, `member_id` dan `sender_name` disimpan `NULL`).

---

## Langkah Menjalankan Aplikasi

### Prasyarat
- **Java 21** & **Apache Maven 3.9+**
- **MySQL 8** (berjalan di `localhost:3306` atau sesuai konfigurasi)
- **Node.js 18+** & **npm**

### 1. Menjalankan Back-End (`backend/`)
1. Salin `.env.example` menjadi `.env` (atau atur environment variables sesuai konfigurasi MySQL Anda). Pastikan database `immapa_management` tersedia atau dapat dibuat otomatis (`createDatabaseIfNotExist=true`).
2. Jalankan pengujian otomatis (menggunakan database H2 in-memory dengan profil `test`):
   ```bash
   cd backend
   mvn test
   ```
3. Jalankan server Back-End:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   Back-End akan berjalan di `http://localhost:8080` dan Swagger UI dapat diakses di `http://localhost:8080/swagger-ui.html`.

### 2. Menjalankan Front-End (Root `/`)
1. Pasang dependensi:
   ```bash
   npm install
   ```
2. (Opsional) Buat file `.env` di root proyek jika URL Back-End berbeda dari default:
   ```env
   VITE_API_BASE_URL=http://localhost:8080/api
   ```
3. Jalankan mode pengembangan atau build produksi:
   ```bash
   npm run dev
   ```
   Untuk memeriksa kompilasi TypeScript dan build produksi:
   ```bash
   npm run build
   ```
