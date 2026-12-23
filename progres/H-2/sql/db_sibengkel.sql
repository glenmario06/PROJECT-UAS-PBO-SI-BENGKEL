-- Database SIBengkel (MySQL 8 / MariaDB). Impor lewat phpMyAdmin atau: mysql -u root < db_sibengkel.sql
-- Menjalankan ulang script ini mengembalikan data ke kondisi awal.
DROP DATABASE IF EXISTS db_sibengkel;
CREATE DATABASE db_sibengkel CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_sibengkel;

CREATE TABLE petugas (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password CHAR(64)    NOT NULL COMMENT 'hash SHA-256',
    nama     VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    kode        VARCHAR(10)  NOT NULL UNIQUE,
    nama        VARCHAR(60)  NOT NULL,
    no_hp       VARCHAR(13)  NOT NULL,
    no_polisi   VARCHAR(12)  NOT NULL,
    jenis       ENUM('REGULER','MEMBER') NOT NULL,
    info_khusus VARCHAR(100) NOT NULL COMMENT 'REGULER: alamat, MEMBER: no. member'
) ENGINE=InnoDB;

CREATE TABLE item_servis (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    kode        VARCHAR(10) NOT NULL UNIQUE,
    nama        VARCHAR(60) NOT NULL,
    harga       BIGINT      NOT NULL,
    stok        INT         NOT NULL DEFAULT 0,
    jenis       ENUM('JASA','SPAREPART') NOT NULL,
    info_khusus VARCHAR(50) NOT NULL COMMENT 'JASA: durasi menit, SPAREPART: merk',
    CHECK (harga > 0),
    CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE servis (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    no_servis    VARCHAR(20)  NOT NULL UNIQUE,
    tanggal      DATE         NOT NULL,
    pelanggan_id INT          NOT NULL,
    petugas_id   INT          NOT NULL,
    keluhan      VARCHAR(150) NOT NULL,
    status       ENUM('PROSES','SELESAI','BATAL') NOT NULL DEFAULT 'PROSES',
    total_biaya  BIGINT       NOT NULL,
    diskon       BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_servis_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id),
    CONSTRAINT fk_servis_petugas   FOREIGN KEY (petugas_id)   REFERENCES petugas (id)
) ENGINE=InnoDB;

CREATE TABLE detail_servis (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    servis_id INT    NOT NULL,
    item_id   INT    NOT NULL,
    jumlah    INT    NOT NULL,
    harga     BIGINT NOT NULL,
    subtotal  BIGINT NOT NULL,
    CONSTRAINT fk_detail_servis FOREIGN KEY (servis_id) REFERENCES servis (id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_item   FOREIGN KEY (item_id)   REFERENCES item_servis (id)
) ENGINE=InnoDB;

-- Akun contoh: admin / admin123 dan petugas / petugas123
INSERT INTO petugas (username, password, nama) VALUES
    ('admin',   SHA2('admin123', 256),   'Admin Bengkel'),
    ('petugas', SHA2('petugas123', 256), 'Petugas Bengkel');

INSERT INTO pelanggan (kode, nama, no_hp, no_polisi, jenis, info_khusus) VALUES
    ('PLG001', 'Budi Santoso',  '081234567801', 'K 1234 AB', 'REGULER', 'Jl. Mawar 1, Kudus'),
    ('PLG002', 'Dewi Lestari',  '081234567802', 'K 2345 BC', 'REGULER', 'Jl. Melati 5, Jepara'),
    ('PLG003', 'Rudi Hartono',  '081234567803', 'K 3456 CD', 'REGULER', 'Jl. Kenanga 7, Pati'),
    ('PLG004', 'Siti Aminah',   '081234567804', 'K 4567 DE', 'MEMBER',  'MBR-001'),
    ('PLG005', 'Agus Setiawan', '081234567805', 'K 5678 EF', 'MEMBER',  'MBR-002');

-- Stok di bawah sudah dikurangi pemakaian pada transaksi contoh
INSERT INTO item_servis (kode, nama, harga, stok, jenis, info_khusus) VALUES
    ('JS001', 'Servis Ringan',      50000,  0,  'JASA',      '45'),
    ('JS002', 'Servis Besar',       150000, 0,  'JASA',      '120'),
    ('JS003', 'Ganti Oli',          15000,  0,  'JASA',      '15'),
    ('JS004', 'Tune Up Injeksi',    75000,  0,  'JASA',      '60'),
    ('SP001', 'Oli Mesin 0,8 L',    55000,  38, 'SPAREPART', 'Federal'),
    ('SP002', 'Kampas Rem Depan',   45000,  18, 'SPAREPART', 'Aspira'),
    ('SP003', 'Busi',               20000,  47, 'SPAREPART', 'NGK'),
    ('SP004', 'Filter Udara',       40000,  14, 'SPAREPART', 'Aspira'),
    ('SP005', 'Ban Luar 80/90-14',  225000, 8,  'SPAREPART', 'IRC');

INSERT INTO servis (no_servis, tanggal, pelanggan_id, petugas_id, keluhan, status, total_biaya, diskon) VALUES
    ('SRV-20261218-001', '2026-12-18', 1, 1, 'Servis rutin dan ganti oli',  'SELESAI', 110000, 0),
    ('SRV-20261219-001', '2026-12-19', 4, 1, 'Mesin brebet saat digas',     'SELESAI', 220000, 22000),
    ('SRV-20261221-001', '2026-12-21', 5, 2, 'Rem depan bunyi, ganti oli',  'SELESAI', 175000, 17500),
    ('SRV-20261222-001', '2026-12-22', 2, 2, 'Tarikan motor berat',         'PROSES',  125000, 0);

-- Subtotal sparepart = (harga + ongkos pasang 5.000) x jumlah
INSERT INTO detail_servis (servis_id, item_id, jumlah, harga, subtotal) VALUES
    (1, 1, 1, 50000,  50000),
    (1, 5, 1, 55000,  60000),
    (2, 2, 1, 150000, 150000),
    (2, 7, 1, 20000,  25000),
    (2, 8, 1, 40000,  45000),
    (3, 3, 1, 15000,  15000),
    (3, 5, 1, 55000,  60000),
    (3, 6, 2, 45000,  100000),
    (4, 4, 1, 75000,  75000),
    (4, 7, 2, 20000,  50000);
