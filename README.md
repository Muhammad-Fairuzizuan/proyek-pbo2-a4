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
- **GUI**: Java Swing (NetBeans GUI Builder `.form`) + **FlatLaf** (`com.formdev:flatlaf`)
- **Database**: MySQL 8+ (`com.mysql:mysql-connector-j:8.4.0`), skrip inisialisasi di `database/kakeko.sql`, dan konfigurasi koneksi lokal melalui `config.properties` (lihat `config.example.properties`)
- **Unit Testing**: JUnit 5 (`org.junit.jupiter:junit-jupiter:5.10.2`)

---

## Struktur Paket

```text
src/main/java/com/kelompoka4/pbo2/
├── App.java               # Entry point aplikasi & inisialisasi FlatLaf
├── config/                # Konfigurasi koneksi database MySQL (Database.java)
├── model/                 # Kelas entitas domain, enum, dan DTO laporan
├── dao/                   # Interface DAO (Kategori, Menu, Pengguna, Pesanan, Pembayaran, Laporan)
│   ├── memori/            # Implementasi DAO di memori (KategoriDaoMemori)
│   └── jdbc/              # Implementasi DAO JDBC MySQL (PreparedStatement + transaksi + JOIN/GROUP BY)
├── service/               # Logika bisnis transaksi pesanan & pembayaran (PesananService, PembayaranService)
├── controller/            # Penghubung View, Service, dan DAO, validasi, serta ekspor CSV
└── view/                  # Form & panel Swing NetBeans GUI Builder (.java + .form)

src/test/java/com/kelompoka4/pbo2/service/
└── TransaksiServiceTest.java  # 7 unit test aturan transaksi & pembayaran
```

---

## Cara Menjalankan Aplikasi & Unit Test (Checkpoint 4)

1. **Aktifkan MySQL** (service MySQL80 atau Laragon).
2. **Import skrip database**: jalankan `database/kakeko.sql` (via HeidiSQL, phpMyAdmin, atau MySQL CLI) untuk membuat database `kakeko_db`, seluruh 7 tabel, beserta data contoh awal.
3. **Siapkan konfigurasi lokal**: salin `config.example.properties` menjadi `config.properties`, lalu sesuaikan `db.url`, `db.username`, dan `db.password` dengan MySQL lokal Anda.
   > File `config.properties` sudah tercantum di `.gitignore` agar kredensial lokal tidak ikut ter-commit.
4. **Jalankan unit test**:
   ```bash
   mvn test
   ```
   Pastikan seluruh 7 test pada `TransaksiServiceTest` lulus (`Failures: 0, Errors: 0`).
5. **Jalankan proyek**:
   - **Apache NetBeans**: buka proyek → **Clean and Build** → **Run** (`F6`).
   - **Maven CLI**:
     ```bash
     mvn clean compile
     mvn exec:java
     ```
6. **Akun uji bawaan (`database/kakeko.sql`)**:
   - **Admin** (akses penuh): `admin` / `admin123`
   - **Kasir** (halaman Transaksi Kasir): `kasir1` / `kasir123`
   - **Pimpinan** (halaman Laporan): `pimpinan` / `pimpinan123`
7. **Fitur utama Checkpoint 4**:
   - **Transaksi Kasir**: pencarian menu, klik ganda tambah cepat, keranjang pesanan dengan jumlah item & tombol kosongkan, validasi stok & pengurangan stok melalui `PesananService`, serta pembayaran tunai (`PembayaranDialog` dengan dukungan pemisah ribuan, indikator status real-time, tombol *Uang Pas*, dan ubah status `LUNAS` melalui `PembayaranService`).
   - **Laporan**: Daftar Transaksi (`JOIN` + penyaring tanggal & status + reset filter + ekspor CSV) dan Ringkasan Penjualan per Menu (`GROUP BY` khusus transaksi `LUNAS` + ekspor CSV).
