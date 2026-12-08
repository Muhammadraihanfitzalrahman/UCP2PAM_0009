# TernakKU - Aplikasi Katalog Hewan Ternak

TernakKU Mobile adalah aplikasi Android untuk mengelola data hewan ternak, dibuat dengan **Kotlin** dan **Jetpack Compose**. Aplikasi terhubung ke **REST API Node.js (Express) + MySQL**, memakai autentikasi **JWT**, dan disusun dengan arsitektur **MVVM**.

## Fitur Utama

- **Registrasi & Login** pengguna dengan token JWT
- **Sesi tersimpan** dengan DataStore, jadi pengguna tidak perlu login ulang setiap membuka aplikasi
- **CRUD data hewan ternak**: tambah, lihat, ubah, dan hapus
- **Pencarian** berdasarkan nama atau jenis ternak
- **Filter status**: Semua, Tersedia, Terjual
- **Pilihan cepat jenis hewan** (Sapi, Kambing, Domba, Ayam, Bebek) di form
- **Detail hewan** lengkap: tanggal lahir dalam format Indonesia, **umur otomatis**, status, serta riwayat data (dicatat pada & terakhir diubah)
- **Format mata uang Rupiah** pada harga
- **Konfirmasi** sebelum menghapus data dan sebelum logout
- **Penanganan error**: pesan error dari server, data kosong, dan loading

## Teknologi yang Digunakan

### Android
| Teknologi | Kegunaan |
|---|---|
| Kotlin | Bahasa pemrograman |
| Jetpack Compose + Material 3 | Tampilan antarmuka |
| Navigation Compose | Navigasi antar halaman |
| ViewModel + StateFlow | Pengelolaan state (MVVM) |
| Kotlin Coroutines | Proses asynchronous |
| Retrofit 2 + Gson | Komunikasi dengan REST API |
| OkHttp + Logging Interceptor | HTTP client dan log request |
| DataStore Preferences | Menyimpan token dan sesi pengguna |

### Backend
| Teknologi | Kegunaan |
|---|---|
| Node.js + Express | Server REST API |
| MySQL (XAMPP) + mysql2 | Database |
| jsonwebtoken | Autentikasi JWT |
| bcryptjs | Enkripsi password |
| dotenv, cors | Konfigurasi environment dan CORS |

## Arsitektur MVVM

Aplikasi memisahkan tampilan, logika, dan sumber data:

- **View (Screen)**: Composable yang menampilkan data dan meneruskan aksi pengguna ke ViewModel.
- **ViewModel**: menyimpan state UI (`StateFlow`) dan menjalankan logika aplikasi.
- **Repository**: satu pintu akses data untuk ViewModel.
- **ApiService (Retrofit)**: memanggil endpoint REST API backend.

```mermaid
flowchart LR
    A[View / Screen] -->|aksi pengguna| B[ViewModel]
    B -->|StateFlow| A
    B --> C[Repository]
    C --> D[ApiService - Retrofit]
    D -->|HTTP + JWT| E[(Backend Express + MySQL)]
    B --> F[UserPreferences - DataStore]
```

## Struktur Folder Proyek Android

```
app/src/main/java/com/example/dokumentasiprompting_0009/
├── MainActivity.kt
├── data/
│   ├── model/
│   │   ├── AuthModels.kt
│   │   └── HewanModels.kt
│   ├── network/
│   │   ├── ApiService.kt
│   │   └── RetrofitClient.kt
│   ├── preferences/
│   │   └── UserPreferences.kt
│   └── repository/
│       └── TernakRepository.kt
└── ui/
    ├── navigation/
    │   └── NavGraph.kt
    ├── screen/
    │   ├── auth/
    │   │   ├── LoginScreen.kt
    │   │   └── RegisterScreen.kt
    │   └── hewan/
    │       ├── HewanListScreen.kt
    │       ├── HewanFormScreen.kt
    │       └── HewanDetailScreen.kt
    ├── theme/
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    └── viewmodel/
        ├── AuthViewModel.kt
        └── HewanViewModel.kt
```

## Daftar Endpoint API Backend

Base URL: `http://localhost:3000/api/v1`
(dari emulator Android: `http://10.0.2.2:3000/api/v1`)

| Method | Endpoint | Keterangan | Token |
|---|---|---|---|
| POST | `/auth/register` | Registrasi pengguna baru | Tidak |
| POST | `/auth/login` | Login dan mendapatkan token JWT | Tidak |
| GET | `/hewan` | Mengambil semua data hewan milik pengguna | Ya |
| GET | `/hewan/:id` | Mengambil detail satu hewan | Ya |
| POST | `/hewan` | Menambah data hewan | Ya |
| PUT | `/hewan/:id` | Mengubah data hewan | Ya |
| DELETE | `/hewan/:id` | Menghapus data hewan | Ya |

Endpoint yang membutuhkan token memakai header `Authorization: Bearer <token>`.

## Panduan Menjalankan Proyek

### 1. Menjalankan Backend

1. Jalankan **MySQL** melalui XAMPP, lalu buat database bernama `db_ternak` beserta tabel `users` dan `hewan`.

   <details>
   <summary>Lihat SQL pembuatan database dan tabel</summary>

```sql
CREATE DATABASE IF NOT EXISTS db_ternak CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_ternak;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  createdAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS hewan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  jenis VARCHAR(100) NOT NULL,
  tanggal_lahir DATE NULL,
  harga INT NOT NULL DEFAULT 0,
  status ENUM('tersedia', 'terjual') NOT NULL DEFAULT 'tersedia',
  createdAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_hewan_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

   </details>

2. Clone branch `backend` dan install dependency:

   ```bash
   git clone -b backend https://github.com/Muhammadraihanfitzalrahman/UCP2PAM_0009.git ternak-backend
   cd ternak-backend
   npm install
   ```

3. Sesuaikan isi `.env` (port database, password, dan `JWT_SECRET`).
4. Jalankan server:

   ```bash
   npm run dev
   ```

5. Server aktif di `http://localhost:3000`.

### 2. Menjalankan Aplikasi Android

1. Clone branch `main`, lalu buka proyek di **Android Studio**.
2. Tunggu **Gradle Sync** selesai.
3. Jalankan emulator Android (minimal API 24).
4. Pastikan backend sudah berjalan. Emulator terhubung ke backend lewat:

   ```
   http://10.0.2.2:3000/api/v1/
   ```

5. Klik **Run**, daftar akun baru, lalu login untuk mulai mengelola data hewan.

## Screenshot Aplikasi

Berikut dokumentasi tampilan antarmuka aplikasi TernakKU yang dijalankan melalui Android Studio.

### 1. Halaman Registrasi
<img src="screenshots/register.png" width="250" alt="Halaman Registrasi">

### 2. Halaman Login
<img src="screenshots/login.png" width="250" alt="Halaman Login">

### 3. Halaman Katalog Ternak
<img src="screenshots/katalog-kosong.png" width="250" alt="Katalog kosong">
<img src="screenshots/katalog.png" width="250" alt="Katalog dengan data">
<img src="screenshots/katalog-filter.png" width="250" alt="Filter status Terjual">

### 4. Tambah Hewan
<img src="screenshots/tambah-hewan.png" width="250" alt="Tambah Hewan">

### 5. Detail Hewan
<img src="screenshots/detail-hewan.png" width="250" alt="Detail Hewan">

### 6. Edit Hewan
<img src="screenshots/edit-hewan.png" width="250" alt="Edit Hewan">

### 7. Hapus Hewan
<img src="screenshots/hapus-hewan.png" width="250" alt="Hapus Hewan">
