# Template SQL RentWear (MySQL)

Tabel **tidak dibuat otomatis**: jalankan berkas [database/rentwear.sql](database/rentwear.sql) sekali di phpMyAdmin (isinya sama dengan skema di bawah ditambah data uji). Dokumen ini penjelasan kolomnya. Kode mengaksesnya lewat JDBC (`Koneksi.buka()` + `PreparedStatement`).

## Ringkasan: 9 tabel

| Paket | Tabel | Isi |
|---|---|---|
| 1 Akun | `pengguna` | Pelanggan dan Admin (satu tabel, dibedakan kolom `peran`) |
| 2 Produk & Katalog | `produk` | GAUN, JAS, ADAT, AKSESORIS (satu tabel, kolom `jenis`) |
| 3 Ketersediaan | `stok_produk` | stok per ukuran |
| 3 Ketersediaan | `jadwal_sewa` | tanggal produk sedang dipesan |
| 4 Ukuran | `ukuran_pelanggan` | ukuran badan (FR-08) |
| 5 Penyewaan | `penyewaan` | pesanan + status sewa |
| 5 Penyewaan | `item_sewa` | produk yang dipesan |
| 5 Penyewaan | `data_pengembalian` | pengembalian, denda, kerusakan |
| 6 Pembayaran | `transaksi` | pembayaran + status bayar |

`PanduanUkuran` dan `Katalog` tidak punya tabel (hanya logika).
Dompet digital dan transfer bank disatukan di `transaksi` (kolom `metode`), tanpa tabel `pembayaran` terpisah.

## Skema

```sql
-- RentWear: skema MySQL (9 tabel). Jalankan di phpMyAdmin (tab SQL) atau: mysql -u root < database/rentwear.sql
CREATE DATABASE IF NOT EXISTS rentwear;
USE rentwear;

-- PAKET 1: AKUN
CREATE TABLE pengguna (
  id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
  peran       VARCHAR(20)  NOT NULL,        -- 'Pelanggan' / 'Admin'
  nama        VARCHAR(100) NOT NULL,
  email       VARCHAR(100) NOT NULL UNIQUE,
  kata_sandi  VARCHAR(100) NOT NULL,        -- hash BCrypt, bukan sandi asli
  no_telepon  VARCHAR(20),
  alamat      VARCHAR(255),                 -- hanya Pelanggan
  level_admin VARCHAR(20)                   -- hanya Admin (atribut levelAdmin)
);

-- PAKET 4: UKURAN (diletakkan di sini karena butuh tabel pengguna)
CREATE TABLE ukuran_pelanggan (
  id_ukuran        INT AUTO_INCREMENT PRIMARY KEY,
  id_pelanggan     INT NOT NULL UNIQUE,
  tinggi_badan     DOUBLE,
  lingkar_dada     DOUBLE,
  lingkar_pinggang DOUBLE,
  lingkar_pinggul  DOUBLE,
  FOREIGN KEY (id_pelanggan) REFERENCES pengguna(id_pengguna) ON DELETE CASCADE
);

-- PAKET 2: PRODUK & KATALOG
CREATE TABLE produk (
  id_produk   INT AUTO_INCREMENT PRIMARY KEY,
  jenis       VARCHAR(20)   NOT NULL,       -- GAUN / JAS / ADAT / AKSESORIS (sama dengan filter katalog)
  nama        VARCHAR(100)  NOT NULL,
  kategori    VARCHAR(50),
  warna       VARCHAR(30),
  harga_dasar DECIMAL(12,2) NOT NULL,       -- per hari
  gambar      VARCHAR(100),                 -- contoh: img/jas-hitam.svg
  bahan       VARCHAR(50),                  -- Gaun, Jas, PakaianAdat
  atribut     VARCHAR(50),                  -- model (Gaun) / jenis jas / asal daerah / jenis aksesoris
  biaya_pembersihan DECIMAL(12,2)           -- hanya Jas
);

-- PAKET 3: KETERSEDIAAN
CREATE TABLE stok_produk (
  id_stok      INT AUTO_INCREMENT PRIMARY KEY,
  id_produk    INT NOT NULL,
  ukuran       VARCHAR(10) NOT NULL,        -- S, M, L, XL, All Size
  jumlah_total INT NOT NULL DEFAULT 0,
  jumlah_rusak INT NOT NULL DEFAULT 0,      -- tersedia = total - rusak
  UNIQUE (id_produk, ukuran),               -- satu produk tidak boleh punya dua baris stok untuk ukuran yang sama
  FOREIGN KEY (id_produk) REFERENCES produk(id_produk) ON DELETE CASCADE
);

-- PAKET 5: PENYEWAAN
CREATE TABLE penyewaan (
  id_sewa      INT AUTO_INCREMENT PRIMARY KEY,
  id_pelanggan INT  NOT NULL,
  tgl_mulai    DATE NOT NULL,
  tgl_selesai  DATE NOT NULL,
  status       VARCHAR(25) NOT NULL DEFAULT 'MENUNGGU_PEMBAYARAN',
  -- MENUNGGU_PEMBAYARAN -> DIPESAN -> SEDANG_DISEWA -> DIKEMBALIKAN (atau DIBATALKAN)
  FOREIGN KEY (id_pelanggan) REFERENCES pengguna(id_pengguna)
);

CREATE TABLE item_sewa (
  id_item           INT AUTO_INCREMENT PRIMARY KEY,
  id_sewa           INT NOT NULL,
  id_produk         INT NOT NULL,
  ukuran            VARCHAR(10) NOT NULL,
  jumlah            INT NOT NULL DEFAULT 1,
  harga_sewa_harian DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_sewa)   REFERENCES penyewaan(id_sewa) ON DELETE CASCADE,
  FOREIGN KEY (id_produk) REFERENCES produk(id_produk)
);

-- PAKET 3 (dibuat setelah penyewaan): produk-ukuran apa dipesan pada tanggal berapa
CREATE TABLE jadwal_sewa (
  id_jadwal   INT AUTO_INCREMENT PRIMARY KEY,
  id_produk   INT NOT NULL,
  id_sewa     INT NOT NULL,                 -- agar bisa dilepas saat batal / dikembalikan
  ukuran      VARCHAR(10) NOT NULL,
  jumlah      INT NOT NULL,
  tgl_mulai   DATE NOT NULL,
  tgl_selesai DATE NOT NULL,
  FOREIGN KEY (id_produk) REFERENCES produk(id_produk) ON DELETE CASCADE,
  FOREIGN KEY (id_sewa)   REFERENCES penyewaan(id_sewa) ON DELETE CASCADE
);

CREATE TABLE data_pengembalian (
  id_pengembalian INT AUTO_INCREMENT PRIMARY KEY,
  id_sewa         INT NOT NULL UNIQUE,
  batas_kembali   DATE NOT NULL,
  tgl_kembali     DATE NOT NULL,
  kondisi         VARCHAR(15) NOT NULL DEFAULT 'BAIK',   -- BAIK / RUSAK_RINGAN / RUSAK_BERAT
  biaya_kerusakan DECIMAL(12,2) NOT NULL DEFAULT 0,
  denda_per_hari  DECIMAL(12,2) NOT NULL DEFAULT 0,
  FOREIGN KEY (id_sewa) REFERENCES penyewaan(id_sewa)
);

-- PAKET 6: PEMBAYARAN
CREATE TABLE transaksi (
  id_transaksi   INT AUTO_INCREMENT PRIMARY KEY,
  id_sewa        INT NOT NULL UNIQUE,
  tgl_transaksi  DATE NOT NULL,
  total_bayar    DECIMAL(12,2) NOT NULL,
  status_bayar   VARCHAR(25) NOT NULL DEFAULT 'BELUM_BAYAR',
  -- BELUM_BAYAR -> MENUNGGU_VERIFIKASI -> LUNAS / DITOLAK
  metode         VARCHAR(20),               -- DOMPET / TRANSFER
  penyedia       VARCHAR(30),               -- DompetDigital: GoPay / OVO / DANA
  no_telepon     VARCHAR(20),               -- DOMPET
  nama_bank      VARCHAR(30),               -- TRANSFER
  no_rekening    VARCHAR(30),               -- TRANSFER
  bukti_transfer VARCHAR(255),              -- TransferBank: nama berkas hasil unggahan
  FOREIGN KEY (id_sewa) REFERENCES penyewaan(id_sewa)
);

-- AKUN ADMIN AWAL (FR-02): email admin@rentwear.id, kata sandi admin123 (disimpan sebagai hash BCrypt).
-- Segera ganti kata sandinya setelah fitur ubah sandi jadi. Pelanggan mendaftar lewat halaman Daftar (setelah registrasi diimplementasikan).
INSERT INTO pengguna (peran, nama, email, kata_sandi, no_telepon, level_admin) VALUES
 ('Admin', 'Admin RentWear', 'admin@rentwear.id', '$2a$10$qUE8x.5oAAzIbfsoakoGAOarNoektlVg90UvJmXtlATae0nEZD/3C', '081234567890', 'UTAMA');

-- DATA UJI (produk dan stok)
INSERT INTO produk (jenis, nama, kategori, warna, harga_dasar, gambar, bahan, atribut, biaya_pembersihan) VALUES
 ('GAUN',        'Gaun Brokat Merah', 'Gaun Pesta',   'Merah', 150000, 'img/gaun-brokat-merah.svg', 'Brokat', 'A-line', NULL),
 ('JAS',         'Jas Hitam Slim',    'Jas Formal',   'Hitam', 120000, 'img/jas-hitam.svg',         'Wol',    'Slim fit', 30000),
 ('ADAT', 'Kebaya Jawa',       'Pakaian Adat', 'Hijau', 130000, 'img/kebaya-jawa.svg',       'Brokat', 'Jawa', NULL),
 ('AKSESORIS',   'Clutch Pesta',      'Aksesoris',    'Hitam',  35000, 'img/clutch.svg',            NULL,     'Clutch', NULL);

INSERT INTO stok_produk (id_produk, ukuran, jumlah_total) VALUES
 (1,'S',2),(1,'M',3),(1,'L',2),
 (2,'M',2),(2,'L',2),
 (3,'S',2),(3,'M',2),
 (4,'All Size',5);
```

## Seed (opsional)

Akun admin dibuat lewat kode Java (hash BCrypt dibuat dari program, bukan diketik di SQL), jadi di sini hanya produk dan stok:

```sql
INSERT INTO produk (jenis, nama, kategori, warna, harga_dasar, gambar, bahan, atribut, biaya_pembersihan) VALUES
 ('Gaun',        'Gaun Brokat Merah', 'Gaun Pesta',   'Merah', 150000, 'gaun-brokat-merah.svg', 'Brokat', 'A-line', NULL),
 ('Jas',         'Jas Hitam Slim',    'Jas Formal',   'Hitam', 120000, 'jas-hitam.svg',         'Wol',    'Slim fit', 30000),
 ('PakaianAdat', 'Kebaya Jawa',       'Pakaian Adat', 'Hijau', 130000, 'kebaya-jawa.svg',       'Brokat', 'Jawa', NULL),
 ('Aksesoris',   'Clutch Pesta',      'Aksesoris',    'Hitam',  35000, 'clutch.svg',            NULL,     'Clutch', NULL);

INSERT INTO stok_produk (id_produk, ukuran, jumlah_total) VALUES
 (1,'S',2),(1,'M',3),(1,'L',2),
 (2,'M',2),(2,'L',2),
 (3,'S',2),(3,'M',2),
 (4,'All Size',5);
```

## Kueri ketersediaan (fitur unggulan #1)

Dua rentang tanggal bentrok bila `tgl_mulai <= :selesai AND tgl_selesai >= :mulai`.

```sql
-- sisa stok produk 1 ukuran M untuk 10-12 Jan 2027
SELECT s.jumlah_total - s.jumlah_rusak
       - COALESCE((SELECT SUM(j.jumlah) FROM jadwal_sewa j
                   WHERE j.id_produk = s.id_produk AND j.ukuran = s.ukuran
                     AND j.tgl_mulai <= '2027-01-12' AND j.tgl_selesai >= '2027-01-10'), 0) AS sisa
FROM stok_produk s
WHERE s.id_produk = 1 AND s.ukuran = 'M';
```
