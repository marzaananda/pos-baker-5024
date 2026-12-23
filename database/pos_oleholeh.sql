CREATE DATABASE IF NOT EXISTS pos_oleholeh;
USE pos_oleholeh;

-- 1. Tabel Users (Admin & Kasir)
CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL DEFAULT 'KASIR',
    status_aktif TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabel Kategori
CREATE TABLE kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL UNIQUE,
    deskripsi TEXT NULL
);

-- 3. Tabel Produk (Oleh-oleh Makanan & Non-Makanan + Kolom Pemasok)
CREATE TABLE produk (
    id_produk INT AUTO_INCREMENT PRIMARY KEY,
    kode_produk VARCHAR(20) NOT NULL UNIQUE,
    id_kategori INT NOT NULL,
    nama_produk VARCHAR(100) NOT NULL,
    pemasok VARCHAR(100) NULL,
    harga DECIMAL(12, 2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    satuan VARCHAR(20) NOT NULL DEFAULT 'pcs',
    tanggal_kedaluwarsa DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_produk_kategori
        FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 4. Tabel Pelanggan
CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_telepon VARCHAR(20) NULL,
    alamat TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Tabel Transaksi
CREATE TABLE transaksi (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    kode_transaksi VARCHAR(30) NOT NULL UNIQUE,
    tanggal_transaksi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_user INT NOT NULL,
    id_pelanggan INT NULL,
    subtotal_harga DECIMAL(12, 2) NOT NULL,
    diskon DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_harga DECIMAL(12, 2) NOT NULL,
    metode_pembayaran ENUM('TUNAI', 'QRIS', 'TRANSFER', 'DEBIT') NOT NULL DEFAULT 'TUNAI',
    nominal_bayar DECIMAL(12, 2) NOT NULL,
    kembalian DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_transaksi_user
        FOREIGN KEY (id_user) REFERENCES users(id_user)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_transaksi_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
        ON UPDATE CASCADE ON DELETE SET NULL
);

-- 6. Tabel Detail Transaksi
CREATE TABLE detail_transaksi (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT NOT NULL,
    id_produk INT NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DECIMAL(12, 2) NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_detail_transaksi
        FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_produk
        FOREIGN KEY (id_produk) REFERENCES produk(id_produk)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- ==========================================
-- DATA DUMMY (SEED)
-- ==========================================

INSERT INTO users (nama_lengkap, username, password, role, status_aktif) VALUES
('Budi Santoso', 'admin', 'admin123', 'ADMIN', 1),
('Siti Rahmawati', 'kasir1', 'kasir123', 'KASIR', 1),
('Andi Pratama', 'kasir2', 'kasir123', 'KASIR', 1);

INSERT INTO kategori (nama_kategori, deskripsi) VALUES
('Makanan Khas', 'Manisan, tauco, dodol, dan olahan kuliner khas daerah'),
('Camilan & Keripik', 'Keripik, rengginang, dan makanan ringan kemasan'),
('Minuman Tradisional', 'Kopi lokal, bandrek, bajigur, dan teh khas'),
('Kerajinan & Souvenir', 'Gantungan kunci, miniatur, dan cinderamata non-makanan'),
('Pakaian & Batik', 'Kaos wisata, batik lokal, dan kain khas daerah');

INSERT INTO produk (kode_produk, id_kategori, nama_produk, pemasok, harga, stok, satuan, tanggal_kedaluwarsa) VALUES
-- Makanan Khas
('MK-001', 1, 'Manisan Pala Basah 250g', 'UMKM Sari Pala', 25000.00, 30, 'pack', DATE_ADD(CURDATE(), INTERVAL 45 DAY)),
('MK-002', 1, 'Tauco Asli Botol 300ml', 'Cap Meong Cianjur', 28000.00, 4, 'botol', DATE_ADD(CURDATE(), INTERVAL 90 DAY)),       -- Stok menipis
('MK-003', 1, 'Mochi Wijen Kotak Isi 10', 'Dapur Mochi Lestari', 35000.00, 12, 'box', DATE_ADD(CURDATE(), INTERVAL 5 DAY)),     -- Hampir Expired (<= 14 hari)
('MK-004', 1, 'Ladu Ketan Hitam', 'UMKM Bu Tini', 22000.00, 8, 'pack', DATE_SUB(CURDATE(), INTERVAL 2 DAY)),                    -- Sudah Kedaluwarsa

-- Camilan & Keripik
('CK-001', 2, 'Keripik Pisang Cokelat 200g', 'Sentra Keripik Jaya', 18000.00, 25, 'pack', DATE_ADD(CURDATE(), INTERVAL 60 DAY)),
('CK-002', 2, 'Rengginang Terasi Gurih', 'UMKM Mak Ijah', 15000.00, 3, 'pack', DATE_ADD(CURDATE(), INTERVAL 10 DAY)),           -- Stok menipis & Hampir Expired

-- Minuman Tradisional
('MT-001', 3, 'Kopi Arabika Gunung Gede 200g', 'Koperasi Tani Gede', 65000.00, 18, 'pack', DATE_ADD(CURDATE(), INTERVAL 180 DAY)),
('MT-002', 3, 'Bandrek Instan Hanjuang (Isi 5)', 'Hanjuang Sunda', 20000.00, 22, 'pack', DATE_ADD(CURDATE(), INTERVAL 120 DAY)),

-- Kerajinan & Souvenir (Non-Makanan -> tanggal_kedaluwarsa NULL)
('KS-001', 4, 'Gantungan Kunci Lampu Gentur', 'Pengrajin Gentur', 12000.00, 50, 'pcs', NULL),
('KS-002', 4, 'Magnet Kulkas Ikon Daerah', 'Sanggar Cinderamata', 15000.00, 5, 'pcs', NULL),                                    -- Stok menipis, Non-Expired

-- Pakaian & Batik (Non-Makanan -> tanggal_kedaluwarsa NULL)
('PB-001', 5, 'Kaos Wisata Katun Combed L', 'Konveksi Lokal', 85000.00, 20, 'pcs', NULL),
('PB-002', 5, 'Kain Batik Motif Kecapi 2m', 'Sentra Batik Daerah', 175000.00, 7, 'lembar', NULL);

INSERT INTO pelanggan (nama_pelanggan, no_telepon, alamat) VALUES
('Dewi Lestari', '081234567890', 'Jl. Siliwangi No. 12, Cianjur'),
('Rizky Maulana (Tour Guide)', '085712345678', 'Bandung'),
('Nadia Putri', '081398765432', 'Bogor'),
('Hendra Wijaya (Reseller)', '087822334455', 'Sukabumi');