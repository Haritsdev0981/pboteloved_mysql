-- ============================================================
--  TELOVED DATABASE SCHEMA
--  Jalankan file ini di MySQL Workbench atau HeidiSQL
--  sebelum menjalankan aplikasi.
-- ============================================================

CREATE DATABASE IF NOT EXISTS teloved_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE teloved_db;

-- ============================================================
-- TABLE: users
-- Menyimpan semua user (BUYER, SELLER, ADMIN)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id     VARCHAR(20)  PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('BUYER','SELLER','ADMIN') NOT NULL,
    no_telp     VARCHAR(20)  DEFAULT '',
    alamat      TEXT         DEFAULT '',
    status_akun ENUM('ACTIVE','SUSPENDED','DELETED') DEFAULT 'ACTIVE',
    -- Seller-specific
    nama_toko       VARCHAR(100) DEFAULT NULL,
    deskripsi_toko  TEXT         DEFAULT NULL,
    -- Admin-specific
    level_admin VARCHAR(30)  DEFAULT NULL,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: products
-- Semua produk preloved yang dijual Seller
-- ============================================================
CREATE TABLE IF NOT EXISTS products (
    product_id   VARCHAR(20)  PRIMARY KEY,
    product_name VARCHAR(200) NOT NULL,
    price        DECIMAL(15,2) NOT NULL,
    description  TEXT,
    image        VARCHAR(255) DEFAULT '',
    category     VARCHAR(50)  NOT NULL,
    kondisi      ENUM('BARU','SEPERTI_BARU','BEKAS_LAYAK','BEKAS') NOT NULL,
    status       ENUM('AKTIF','TERJUAL','DIHAPUS','DILAPORKAN') DEFAULT 'AKTIF',
    seller_id    VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(user_id)
);

-- ============================================================
-- TABLE: product_reports
-- Laporan produk bermasalah dari Buyer
-- ============================================================
CREATE TABLE IF NOT EXISTS product_reports (
    report_id   VARCHAR(20) PRIMARY KEY,
    product_id  VARCHAR(20) NOT NULL,
    buyer_id    VARCHAR(20) NOT NULL,
    reason      ENUM('PENIPUAN','PRODUK_PALSU','DESKRIPSI_TIDAK_SESUAI',
                     'HARGA_TIDAK_WAJAR','KONTEN_TIDAK_PANTAS','LAINNYA') NOT NULL,
    description TEXT,
    status      ENUM('MENUNGGU','SEDANG_DIPROSES','SELESAI','DITOLAK') DEFAULT 'MENUNGGU',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id),
    FOREIGN KEY (buyer_id)   REFERENCES users(user_id)
);

-- ============================================================
-- TABLE: report_handlings
-- Catatan penanganan laporan oleh Admin
-- ============================================================
CREATE TABLE IF NOT EXISTS report_handlings (
    handling_id        VARCHAR(20) PRIMARY KEY,
    report_id          VARCHAR(20) NOT NULL,
    admin_id           VARCHAR(20) NOT NULL,
    action             ENUM('PERINGATAN_SELLER','HAPUS_PRODUK','BAN_SELLER',
                            'LAPORAN_DITOLAK','SEDANG_INVESTIGASI','SELESAI') NOT NULL,
    catatan_penindakan TEXT,
    handled_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES product_reports(report_id),
    FOREIGN KEY (admin_id)  REFERENCES users(user_id)
);

-- ============================================================
-- DATA AWAL (SEED)
-- ============================================================
INSERT IGNORE INTO users (user_id, name, email, password, role, level_admin) VALUES
('ADM001', 'Admin TELOVED', 'admin@teloved.com', 'admin123', 'ADMIN', 'SUPER_ADMIN');

INSERT IGNORE INTO users (user_id, name, email, password, role, nama_toko, deskripsi_toko) VALUES
('SEL001', 'Toko Sample', 'seller@teloved.com', 'seller123', 'SELLER', 'Toko Preloved Sample', 'Jual beli barang preloved terpercaya');

INSERT IGNORE INTO users (user_id, name, email, password, role) VALUES
('BUY001', 'Pembeli Sample', 'buyer@teloved.com', 'buyer123', 'BUYER');

INSERT IGNORE INTO products (product_id, product_name, price, description, category, kondisi, seller_id) VALUES
('PRD001', 'Laptop Asus ROG',   3500000, 'Kondisi mulus, charger ori, dus ada',  'Elektronik', 'SEPERTI_BARU', 'SEL001'),
('PRD002', 'Sepatu Nike Air Max', 450000, 'Size 42, dipakai 3 bulan, masih bagus','Fashion',    'BEKAS_LAYAK',  'SEL001'),
('PRD003', 'Buku OOP Java',        75000, 'Buku kuliah kondisi baik',             'Buku',        'BEKAS_LAYAK',  'SEL001'),
('PRD004', 'iPhone 13 Pro',      8500000, 'Baterai 89%, mulus tanpa lecet',       'Elektronik', 'SEPERTI_BARU', 'SEL001'),
('PRD005', 'Kemeja Flannel',      120000, 'Size M, kondisi bagus',                'Fashion',    'BEKAS_LAYAK',  'SEL001'),
('PRD006', 'Kursi Gaming',        900000, 'Beli 2023, masih nyaman dipakai',      'Perabot',    'BEKAS_LAYAK',  'SEL001');

-- ============================================================
-- SELESAI
-- ============================================================
SELECT 'Database teloved_db berhasil dibuat!' AS status;
