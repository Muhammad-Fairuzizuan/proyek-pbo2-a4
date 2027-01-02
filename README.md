<img width="1408" height="768" alt="KaKeKo Banner" src="https://github.com/user-attachments/assets/574e3096-5f9e-4f0f-9dc3-ab781d0a8009" />

# KaKeKo (Aplikasi Kasir Kedai Kopi)

KaKeKo adalah aplikasi desktop untuk mencatat pesanan, mengelola kategori dan menu, memproses pembayaran tunai, serta melihat laporan penjualan kedai kopi. Proyek ini dibuat sebagai tugas kelompok mata kuliah Pemrograman Berbasis Objek 2 (TIF1508), Program Studi Teknik Informatika, UNISKA Banjarmasin.

## Fitur

- Login berdasarkan peran (`ADMIN`, `KASIR`, `PIMPINAN`) dengan kata sandi tersimpan sebagai hash SHA-256, batas 3 kali percobaan gagal, dan tombol tampilkan kata sandi.
- Tambah, ubah, hapus, dan cari data master kategori serta menu dengan validasi input.
- Pencatatan transaksi kasir dengan pencarian cepat menu (`F2`), klik ganda untuk tambah item, pemeriksaan dan pengurangan stok lewat service, serta pembayaran tunai (`F9`) dengan tombol Uang Pas.
- Laporan daftar transaksi (`JOIN`) per rentang tanggal dan status, ringkasan penjualan per menu (`GROUP BY`), dan ekspor CSV.

## Prasyarat

| Perangkat | Versi yang diuji |
| --- | --- |
| JDK | JDK 21 atau lebih baru (`maven.compiler.release` = 17) |
| Apache NetBeans dengan Maven | Versi terbaru |
| MySQL atau MariaDB | MySQL 8.0 (MySQL80 / Laragon) |

## Instalasi

1. Clone repository ini, lalu buka foldernya di Apache NetBeans:
   ```bash
   git clone https://github.com/Muhammad-Fairuzizuan/proyek-pbo2-a4.git
   ```
2. Jalankan MySQL, lalu eksekusi skrip `database/kakeko.sql` (misalnya lewat HeidiSQL atau phpMyAdmin). Skrip ini membuat database `kakeko_db`, 7 tabel, beserta data contoh.
3. Salin `config.example.properties` menjadi `config.properties`, lalu isi alamat, user, dan kata sandi MySQL Anda. File `config.properties` sudah masuk `.gitignore` agar tidak ikut di-commit atau masuk ke JAR.
4. Jalankan proyek dengan **Run Project (F6)** di NetBeans, atau lewat terminal:
   ```bash
   mvn clean compile
   mvn exec:java
   ```
5. Masuk dengan salah satu akun contoh berikut:

| Username | Kata sandi | Peran |
| --- | --- | --- |
| `admin` | `admin123` | `ADMIN` |
| `kasir1` | `kasir123` | `KASIR` |
| `pimpinan` | `pimpinan123` | `PIMPINAN` |

Akun contoh hanya untuk latihan dan demo. Ganti kata sandinya jika aplikasi dipakai di luar kelas.

## Membuat File JAR

1. Di NetBeans, klik kanan proyek lalu pilih **Clean and Build** (atau jalankan `mvn clean package`).
2. File `target/kakeko.jar` berisi aplikasi beserta FlatLaf dan MySQL Connector/J.
3. Letakkan `kakeko.jar` dan `config.properties` di folder yang sama, lalu jalankan dari folder tersebut:
   ```bash
   java -jar kakeko.jar
   ```

## Struktur Paket

| Paket / Folder | Tanggung jawab |
| --- | --- |
| `com.kelompoka4.pbo2` | Titik masuk aplikasi (`App.java`) dan pengaturan FlatLaf |
| `config` | Pembacaan `config.properties` dan koneksi MySQL (`Database.java`) |
| `model` | Entitas (`Kategori`, `Menu`, `Pengguna`, `Pesanan`, `DetailPesanan`, `Pembayaran`, `Pengeluaran`), enum, dan data laporan |
| `dao`, `dao.jdbc`, `dao.memori` | Interface akses data, implementasi MySQL (`PreparedStatement`), dan implementasi memori |
| `service` | Aturan bisnis pesanan, pembayaran, dan autentikasi |
| `controller` | Menanggapi aksi pengguna dan menghubungkan view dengan service atau DAO |
| `view` | Tampilan Swing sebagai JFrame Form, JPanel Form, dan JDialog Form (`.java` dan `.form`) |
| `util` | Helper format mata uang, validasi, dan ekspor CSV |
| `database/` | Skrip SQL skema dan data contoh (`kakeko.sql`) |
| `docs/` | Dokumen kebutuhan dan desain, diagram, laporan uji kegunaan, dan deklarasi AI |

## Pengujian

Klik kanan proyek lalu pilih **Test**, atau jalankan:

```bash
mvn test
```

Seluruh unit test tidak memerlukan database MySQL karena memakai DAO tiruan di memori.

## Alur Kerja Git Tim

1. Buat branch untuk setiap fitur, misalnya `fitur/ui-login-shortcut-readme`.
2. Commit kecil dengan pesan yang menjelaskan perubahan. Perubahan tampilan dilakukan di tab Design, dan file `.form` di-commit bersama file `.java`.
3. Push branch, lalu buat pull request ke `main` dan isi template pull request.
4. Minimal satu anggota lain mereview dan menyetujui sebelum merge.
5. Jangan pernah commit `config.properties` atau folder `target/`.

## Tim dan Deklarasi AI

| Nama | NPM | Kontribusi utama |
| --- | --- | --- |
| Muhammad Fairuzizuan | 2510010490 | Setup Maven dan FlatLaf, paket `view` (`.java` dan `.form`), `App`, pintasan keyboard, template PR, dan `README.md` |
| Fachri Albar | 2410010211 | Paket `dao`, `dao.memori`, `dao.jdbc`, dan `config/Database` |
| Muhammad Rifaldi | 2410010153 | Skrip `database/kakeko.sql`, paket `model`, `service`, unit test JUnit 5, dan konfigurasi JAR |
| Akmal Adi Rizky | 2410010420 | Paket `controller` (integrasi View dengan Service/DAO, batas login, validasi, ekspor CSV) dan `util` |

Alat bantu AI dipakai oleh tim untuk keperluan audit kode dan verifikasi kesesuaian terhadap rubrik penilaian. Setiap anggota memeriksa hasil, menguji aplikasi secara lokal, dan bertanggung jawab menjelaskan kode yang dikumpulkan.
