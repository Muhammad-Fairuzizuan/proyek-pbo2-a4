-- ============================================================================
-- Database KaKeKo (Aplikasi Kasir Kedai Kopi) - Kelompok A4
-- Mengacu pada Rancangan Database Checkpoint 2 (Bagian 10, 7 Tabel)
-- DBMS Target: MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS kakeko_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE kakeko_db;

-- ----------------------------------------------------------------------------
-- 1. Tabel pengguna
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'PIMPINAN', 'KASIR') NOT NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Tabel kategori
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Tabel menu
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS menu (
    id_menu INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori INT NOT NULL,
    nama_menu VARCHAR(100) NOT NULL,
    harga DECIMAL(12,2) NOT NULL CHECK (harga >= 0),
    stok INT NOT NULL DEFAULT 0 CHECK (stok >= 0),
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_menu_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori(id_kategori) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Tabel pesanan
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pesanan (
    id_pesanan INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    tanggal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_bayar DECIMAL(12,2) NOT NULL CHECK (total_bayar >= 0),
    status ENUM('DISIMPAN', 'LUNAS', 'DIBATALKAN') NOT NULL DEFAULT 'DISIMPAN',
    CONSTRAINT fk_pesanan_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Tabel detail_pesanan
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS detail_pesanan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_pesanan INT NOT NULL,
    id_menu INT NOT NULL,
    jumlah INT NOT NULL CHECK (jumlah > 0),
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_detail_pesanan FOREIGN KEY (id_pesanan)
        REFERENCES pesanan(id_pesanan) ON DELETE CASCADE,
    CONSTRAINT fk_detail_menu FOREIGN KEY (id_menu)
        REFERENCES menu(id_menu) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Tabel pembayaran
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
    id_pesanan INT NOT NULL UNIQUE,
    tanggal_bayar DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metode ENUM('TUNAI') NOT NULL DEFAULT 'TUNAI',
    nominal_diterima DECIMAL(12,2) NOT NULL,
    kembalian DECIMAL(12,2) NOT NULL CHECK (kembalian >= 0),
    CONSTRAINT fk_pembayaran_pesanan FOREIGN KEY (id_pesanan)
        REFERENCES pesanan(id_pesanan) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. Tabel pengeluaran
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pengeluaran (
    id_pengeluaran INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    tanggal DATE NOT NULL,
    keterangan VARCHAR(150) NOT NULL,
    nominal DECIMAL(12,2) NOT NULL CHECK (nominal > 0),
    CONSTRAINT fk_pengeluaran_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================================
-- Data Contoh Tabel Master (minimal 5 baris per tabel: pengguna, kategori, menu)
-- ============================================================================

-- Password di bawah menggunakan hash SHA-256:
-- admin    -> admin123
-- pimpinan -> pimpinan123
-- kasir1   -> kasir123
-- kasir2   -> kasir456
-- kasir3   -> kasir789

INSERT IGNORE INTO pengguna (id_pengguna, nama_lengkap, username, password, role) VALUES
(1, 'Administrator KaKeKo', 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN'),
(2, 'Pimpinan Kedai', 'pimpinan', 'f9067f3f5005e6c71ec9fc567d816fb577a73110d708e748720dd5d348ddaa76', 'PIMPINAN'),
(3, 'Rina Wulandari', 'kasir1', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'KASIR'),
(4, 'Budi Santoso', 'kasir2', 'b00e26ab12912e6d41bb9d69cc79a2592f95f260a800fbf8df8b5b67ed5d1438', 'KASIR'),
(5, 'Siti Rahmawati', 'kasir3', '32fe37a001889aff58405e4c192713e58d2f0e146d3be3b7bbdcfda10c458bf9', 'KASIR');

INSERT IGNORE INTO kategori (id_kategori, nama_kategori) VALUES
(1, 'Kopi Hitam'),
(2, 'Kopi Susu'),
(3, 'Non-Kopi'),
(4, 'Snack'),
(5, 'Signature');

INSERT IGNORE INTO menu (id_menu, id_kategori, nama_menu, harga, stok, aktif) VALUES
(1, 1, 'Americano', 18000.00, 25, TRUE),
(2, 1, 'Kopi Tubruk Gayo', 15000.00, 30, TRUE),
(3, 2, 'Kopi Susu Gula Aren', 22000.00, 20, TRUE),
(4, 3, 'Matcha Latte', 24000.00, 15, TRUE),
(5, 4, 'Croissant Butter', 20000.00, 12, TRUE),
(6, 5, 'KaKeKo Signature Latte', 26000.00, 18, TRUE);

-- ============================================================================
-- Data Contoh Tabel Transaksi (pesanan, detail_pesanan, pembayaran, pengeluaran)
-- ============================================================================

INSERT IGNORE INTO pesanan (id_pesanan, id_pengguna, tanggal, total_bayar, status) VALUES
(1, 3, '2026-12-15 09:15:00', 58000.00, 'LUNAS'),
(2, 3, '2026-12-15 11:30:00', 44000.00, 'LUNAS'),
(3, 4, '2026-12-16 14:20:00', 30000.00, 'LUNAS'),
(4, 4, '2026-12-17 16:05:00', 64000.00, 'LUNAS'),
(5, 5, '2026-12-18 10:10:00', 42000.00, 'LUNAS'),
(6, 5, '2026-12-19 15:45:00', 36000.00, 'DISIMPAN');

INSERT IGNORE INTO detail_pesanan (id_detail, id_pesanan, id_menu, jumlah, harga_satuan, subtotal) VALUES
(1, 1, 1, 2, 18000.00, 36000.00),
(2, 1, 3, 1, 22000.00, 22000.00),
(3, 2, 4, 1, 24000.00, 24000.00),
(4, 2, 5, 1, 20000.00, 20000.00),
(5, 3, 2, 2, 15000.00, 30000.00),
(6, 4, 3, 2, 22000.00, 44000.00),
(7, 4, 5, 1, 20000.00, 20000.00),
(8, 5, 1, 1, 18000.00, 18000.00),
(9, 5, 4, 1, 24000.00, 24000.00),
(10, 6, 1, 2, 18000.00, 36000.00);

INSERT IGNORE INTO pembayaran (id_pembayaran, id_pesanan, tanggal_bayar, metode, nominal_diterima, kembalian) VALUES
(1, 1, '2026-12-15 09:16:00', 'TUNAI', 60000.00, 2000.00),
(2, 2, '2026-12-15 11:32:00', 'TUNAI', 50000.00, 6000.00),
(3, 3, '2026-12-16 14:22:00', 'TUNAI', 50000.00, 20000.00),
(4, 4, '2026-12-17 16:07:00', 'TUNAI', 100000.00, 36000.00),
(5, 5, '2026-12-18 10:12:00', 'TUNAI', 50000.00, 8000.00);

INSERT IGNORE INTO pengeluaran (id_pengeluaran, id_pengguna, tanggal, keterangan, nominal) VALUES
(1, 1, '2026-12-15', 'Pembelian biji kopi Arabika Gayo 2 kg', 320000.00),
(2, 1, '2026-12-16', 'Pembelian susu UHT full cream 2 karton', 240000.00),
(3, 1, '2026-12-17', 'Pembelian gelas cup, tutup, dan sedotan', 150000.00),
(4, 1, '2026-12-18', 'Pembelian sirup gula aren dan bubuk matcha', 210000.00),
(5, 1, '2026-12-19', 'Biaya listrik dan air operasional kedai', 350000.00);
