<img width="1408" height="768" alt="image" src="https://github.com/user-attachments/assets/574e3096-5f9e-4f0f-9dc3-ab781d0a8009" />

# KaKeKo — Aplikasi Kasir Kedai Kopi

Proyek Kelompok **A4** mata kuliah **Pemrograman Berbasis Objek 2 (PBO 2)** — Program Studi Teknik Informatika, Fakultas Teknologi Informasi, UNISKA Banjarmasin.

**KaKeKo** adalah aplikasi desktop kasir kedai kopi berbasis Java Swing + FlatLaf dan MySQL (JDBC) yang mencatat pesanan pelanggan, mengelola data master (kategori, menu, pengguna), memproses pembayaran, serta menyusun laporan penjualan dan keuangan dalam satu tempat.

---

## Anggota Kelompok A4

| No | Nama | NPM | Peran Utama |
| --- | --- | --- | --- |
| 1 | Muhammad Fairuzizuan | 2510010490 | Ketua Kelompok — Setup Maven, FlatLaf, paket `view` (`.java` & `.form`), `App`, konfigurasi & README |
| 2 | Fachri Albar | 2410010211 | Paket `dao`, `dao.memori`, `dao.jdbc` (`PreparedStatement`), `config/Database`, & `service` |
| 3 | Muhammad Rifaldi | 2410010153 | Skrip database (`database/kakeko.sql`) & paket `model` (entity dan enum) |
| 4 | Akmal Adi Rizky | 2410010420 | Paket `controller` (integrasi View ↔ DAO, validasi, pencarian, dan penanganan kesalahan) |

---

## Teknologi & Dependensi

- **Java**: JDK 17+ (`maven.compiler.release` = 17)
- **Build Tool**: Apache Maven
- **GUI**: Java Swing (NetBeans GUI Builder `.form`) + **FlatLaf 3.7.2** (`com.formdev:flatlaf`)
- **Database**: MySQL 8+ (`com.mysql:mysql-connector-j:8.4.0`), skrip inisialisasi di `database/kakeko.sql`, dan konfigurasi koneksi lokal melalui `config.properties` (lihat `config.example.properties`)

---

## Struktur Paket

```text
src/main/java/com/kelompoka4/pbo2/
├── App.java               # Entry point aplikasi & inisialisasi FlatLaf
├── config/                # Konfigurasi koneksi database MySQL (Database.java)
├── model/                 # Kelas entitas domain & enum (Kategori, Menu, Pengguna, dll.)
├── dao/                   # Interface DAO & DataAksesException
│   ├── memori/            # Implementasi DAO di memori (KategoriDaoMemori)
│   └── jdbc/              # Implementasi DAO JDBC MySQL (KategoriDaoJdbc, MenuDaoJdbc)
├── service/               # Logika bisnis transaksi & pembayaran
├── controller/            # Penghubung View dan DAO, validasi, serta penanganan error
└── view/                  # Form & panel Swing NetBeans GUI Builder (.java + .form)
```

---

## Cara Menjalankan Aplikasi (Checkpoint 3 — MySQL & JDBC)

1. **Aktifkan MySQL** (misalnya melalui Laragon).
2. **Import skrip database**: jalankan `database/kakeko.sql` (via HeidiSQL, phpMyAdmin, atau MySQL CLI) untuk membuat database `kakeko_db`, seluruh 7 tabel, beserta data contoh awal.
3. **Siapkan konfigurasi lokal**: salin `config.example.properties` menjadi `config.properties`, lalu sesuaikan `db.url`, `db.username`, dan `db.password` dengan MySQL lokal Anda.
   > File `config.properties` sudah tercantum di `.gitignore` agar kredensial lokal tidak ikut ter-commit.
4. **Jalankan proyek**:
   - **Apache NetBeans**: buka proyek → **Build** (`F11`) → **Run** (`F6`) atau klik kanan `App.java` → **Run File** (`Shift+F6`).
   - **Maven CLI**:
     ```bash
     mvn clean compile
     mvn exec:java
     ```
5. **Login uji**: masukkan username dan password (contoh: `admin` / `admin123`), lalu uji fitur **tampil, cari, tambah, ubah, dan hapus** pada **Master Kategori** dan **Master Menu**.
