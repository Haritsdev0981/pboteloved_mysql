-- ============================================================
--  TELOVED DATABASE SCHEMA
--  MySQL 8.x
--  Jalankan file ini di MySQL sebelum menjalankan aplikasi
-- ============================================================

-- Buat database
CREATE DATABASE IF NOT EXISTS teloved_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE teloved_db;

-- ============================================================
-- TABEL 1: users
-- Menyimpan semua user: Buyer, Seller, Admin
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id       VARCHAR(20)  NOT NULL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    role          ENUM('BUYER', 'SELLER', 'ADMIN') NOT NULL DEFAULT 'BUYER',
    status_akun   ENUM('ACTIVE', 'SUSPENDED', 'DELETED') NOT NULL DEFAULT 'ACTIVE',
    no_telp       VARCHAR(20)  DEFAULT NULL,
    alamat        TEXT         DEFAULT NULL,
    -- Khusus Seller
    nama_toko     VARCHAR(100) DEFAULT NULL,
    deskripsi_toko TEXT        DEFAULT NULL,
    -- Khusus Admin
    level_admin   VARCHAR(50)  DEFAULT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABEL 2: products
-- Menyimpan produk preloved
-- ============================================================
CREATE TABLE IF NOT EXISTS products (
    product_id    VARCHAR(20)  NOT NULL PRIMARY KEY,
    product_name  VARCHAR(200) NOT NULL,
    price         DECIMAL(15,2) NOT NULL,
    description   TEXT         DEFAULT NULL,
    category      VARCHAR(50)  NOT NULL,
    condition_type ENUM('BARU', 'SEPERTI_BARU', 'BEKAS_LAYAK', 'BEKAS') NOT NULL DEFAULT 'BEKAS_LAYAK',
    status        ENUM('AKTIF', 'TERJUAL', 'DIHAPUS', 'DILAPORKAN') NOT NULL DEFAULT 'AKTIF',
    image         VARCHAR(255) DEFAULT NULL,
    seller_id     VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABEL 3: product_reports
-- Laporan produk bermasalah oleh Buyer
-- ============================================================
CREATE TABLE IF NOT EXISTS product_reports (
    report_id   VARCHAR(20)  NOT NULL PRIMARY KEY,
    product_id  VARCHAR(20)  NOT NULL,
    buyer_id    VARCHAR(20)  NOT NULL,
    reason      ENUM(
        'PENIPUAN',
        'PRODUK_PALSU',
        'DESKRIPSI_TIDAK_SESUAI',
        'HARGA_TIDAK_WAJAR',
        'KONTEN_TIDAK_PANTAS',
        'LAINNYA'
    ) NOT NULL,
    description TEXT         DEFAULT NULL,
    status      ENUM('MENUNGGU', 'SEDANG_DIPROSES', 'SELESAI', 'DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    FOREIGN KEY (buyer_id)   REFERENCES users(user_id)    ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABEL 4: report_handlings
-- Penanganan laporan oleh Admin
-- ============================================================
CREATE TABLE IF NOT EXISTS report_handlings (
    handling_id        VARCHAR(20)  NOT NULL PRIMARY KEY,
    report_id          VARCHAR(20)  NOT NULL,
    admin_id           VARCHAR(20)  NOT NULL,
    action             ENUM(
        'PERINGATAN_SELLER',
        'HAPUS_PRODUK',
        'BAN_SELLER',
        'LAPORAN_DITOLAK',
        'SEDANG_INVESTIGASI',
        'SELESAI'
    ) NOT NULL,
    catatan_penindakan TEXT         DEFAULT NULL,
    handled_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES product_reports(report_id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id)  REFERENCES users(user_id)             ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- INDEX untuk performa query
-- ============================================================
CREATE INDEX idx_products_seller   ON products(seller_id);
CREATE INDEX idx_products_status   ON products(status);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_reports_buyer     ON product_reports(buyer_id);
CREATE INDEX idx_reports_product   ON product_reports(product_id);
CREATE INDEX idx_reports_status    ON product_reports(status);
CREATE INDEX idx_handlings_report  ON report_handlings(report_id);

-- ============================================================
-- DATA AWAL (SEED DATA)
-- ============================================================

-- Default Admin
INSERT IGNORE INTO users (user_id, name, email, password, role, level_admin) VALUES
('ADM001', 'Admin TELOVED', 'admin@teloved.com', 'admin123', 'ADMIN', 'SUPER_ADMIN');

-- Default Seller
INSERT IGNORE INTO users (user_id, name, email, password, role, nama_toko) VALUES
('SEL001', 'Toko Sample', 'seller@teloved.com', 'seller123', 'SELLER', 'Toko Preloved Sample');

-- Default Buyer
INSERT IGNORE INTO users (user_id, name, email, password, role) VALUES
('BUY001', 'Pembeli Sample', 'buyer@teloved.com', 'buyer123', 'BUYER');

-- Produk Contoh
INSERT IGNORE INTO products (product_id, product_name, price, description, category, condition_type, seller_id) VALUES
('PRD001', 'Laptop Asus ROG',    3500000, 'Kondisi mulus, charger ori, dus ada',     'Elektronik', 'SEPERTI_BARU', 'SEL001'),
('PRD002', 'Sepatu Nike Air Max',  450000, 'Size 42, dipakai 3 bulan, masih bagus',  'Fashion',    'BEKAS_LAYAK',  'SEL001'),
('PRD003', 'Buku OOP Java',         75000, 'Buku kuliah, kondisi baik, lengkap',     'Buku',       'BEKAS_LAYAK',  'SEL001'),
('PRD004', 'iPhone 13 Pro',       8500000, 'Baterai 89%, mulus, lengkap',            'Elektronik', 'SEPERTI_BARU', 'SEL001'),
('PRD005', 'Kemeja Flannel',       120000, 'Size M, kondisi bagus, jarang dipakai',  'Fashion',    'BEKAS_LAYAK',  'SEL001'),
('PRD006', 'Kursi Gaming',         900000, 'Beli 2023, masih nyaman dan kokoh',      'Perabot',    'BEKAS_LAYAK',  'SEL001');

-- ============================================================
-- VERIFIKASI (opsional, jalankan untuk mengecek)
-- ============================================================
-- SELECT * FROM users;
-- SELECT * FROM products;
-- SHOW TABLES;
