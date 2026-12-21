# RentWear - Starter Tugas Besar PBO (Kelompok 4)

Kerangka proyek untuk dikerjakan enam orang. **Frontend (tampilan + routing) sudah jadi**,
backend baru berupa kerangka kosong yang tiap berkasnya berisi komentar tentang apa yang harus ditulis.

**Isi README:** 1. Struktur folder dan arsitektur · 2. Pembagian tugas (26 class, 6 paket, file per anggota) · 3. Tools · 4. Cara menjalankan (Terminal, VS Code, NetBeans) · 4b. Kerja bersama lewat GitHub.

---------------------------------------------------------------------------
## 1. Struktur folder dan arsitektur (MVC: Servlet + JSP + JDBC)

Seperti TP13/TP15: **Model - View (JSP) - Controller (Servlet)**, akses database lewat **JDBC**.

Keterangan penanda:
- **[ISI]** = folder/berkas yang harus diisi anggota (sekarang masih kerangka berisi komentar `TODO`).
- **[JADI]** = sudah selesai, cukup dipakai; jangan diubah tanpa kabar ke kelompok.
- **[HAPUS]** = scaffolding sementara, hapus setelah data asli jalan.

```
rentwear-starter
├─ pom.xml                              [JADI]  packaging war + library (Java EE 7, MySQL 5.1, BCrypt)
├─ README.md                            [JADI]
├─ SQL-TEMPLATE.md                      [JADI]  penjelasan kolom tiap tabel
├─ database/rentwear.sql                [JADI]  skema 9 tabel + data uji, dijalankan sekali di phpMyAdmin
├─ .gitignore                           [JADI]
└─ src/main
   ├─ java/rentwear
   │  ├─ Server.java                    [JADI]  titik masuk: menyalakan Tomcat tertanam, jangan diubah
   │  ├─ config/                        [JADI]
   │  │  ├─ Koneksi.java                koneksi JDBC ke MySQL: Koneksi.buka()
   │  │  └─ Tampilan.java               pembantu JSP: h() aman HTML, rupiah() format Rp150.000
   │  ├─ exception/                     [JADI]  penanganan galat -> tampil di galat.jsp
   │  │  ├─ BisnisException.java           galat aturan bisnis (stok habis, data tidak ada, akses ditolak)
   │  │  └─ PenangananError.java           menangkap galat dan menampilkannya di galat.jsp
   │  ├─ dev/                           [HAPUS] DataTiruan (data tiruan sementara)
   │  │
   │  ├─ model/                         [ISI]   26 class (lihat bagian 2) + logika OOP; class yang butuh
   │  │                                         database memakai JDBC langsung (Koneksi.buka(), PreparedStatement)
   │  └─ controller/                    [ISI]   Servlet (@WebServlet): rute sudah ada, isi method masih TODO
   │     ├─ BaseServlet.java            [JADI]  pembantu: cek peran, tampil JSP, redirect, pesan
   │     └─ DevServlet.java             [HAPUS] login tiruan /dev/masuk?peran=...
   │
   ├─ webapp                            [JADI]  View + berkas statis
   │  ├─ style.css, site.js, img/       berkas statis (alamat /style.css, /img/...). Tampilan memakai Bootstrap 5 (CDN di header.jsp); style.css hanya tambahan kecil
   │  └─ WEB-INF/views                  JSP, tinggal disambung ke data asli
   │     ├─ layout/                     header.jsp, footer.jsp
   │     ├─ katalog, produk-detail, login, daftar, profil, ukuran, riwayat, struk, galat (.jsp)
   │     └─ admin/                      dashboard, produk, kalender, transaksi (.jsp)

src/test/java/rentwear                  [ISI]   opsional: uji kelasmu (JUnit)
```

Ringkas: yang kamu kerjakan hanya dua folder di `src/main/java/rentwear/` (`model` dan `controller`), ditambah sedikit penyesuaian JSP di bagian milik paketmu. Tidak ada service, repository, atau DTO: class model langsung memakai JDBC.

### Contoh JDBC (standar penulisan untuk semua anggota)
Selalu memakai `Connection`, `PreparedStatement`, dan `ResultSet` di dalam try-with-resources, dengan tanda `?` (jangan menggabungkan string SQL):
```java
try (Connection c = Koneksi.buka();
     PreparedStatement ps = c.prepareStatement("SELECT * FROM produk WHERE id_produk = ?")) {

    ps.setInt(1, id);

    ResultSet rs = ps.executeQuery();
    if (rs.next()) {
        String nama = rs.getString("nama");
        double harga = rs.getDouble("harga_dasar");
    }
}
```
Untuk INSERT / UPDATE / DELETE pakai `ps.executeUpdate()`. Proses yang mengubah beberapa tabel sekaligus memakai transaksi (contoh di komentar `Koneksi.java`).

Kata sandi: `BCrypt.hashpw(sandi, BCrypt.gensalt())` saat daftar dan `BCrypt.checkpw(sandi, hash)` saat login (`org.mindrot.jbcrypt.BCrypt`).

### Halaman dan route per paket

| Paket | Servlet | Route | JSP |
|---|---|---|---|
| 1 Akun | `AuthServlet` | `/login`, `/daftar`, `/keluar`, `/profil` | login, daftar, profil | `AuthServlet`, JDBC tabel `pengguna`, registrasi, login, logout, ubah profil, hash password BCrypt, session, validasi hak akses, dan method penghubung Pelanggan/Admin. 
| 2 Produk & Katalog | `KatalogServlet`, `AdminProdukServlet` | `/`, `/produk?id=`, `/admin/produk` (+ `/admin/produk/hapus`) | katalog (cari, filter, urut), produk-detail, admin/produk | `KatalogServlet`, `AdminProdukServlet`, JDBC tabel `produk`, CRUD pakaian, pencarian, filter, pengurutan harga, polymorphism tarif, serta integrasi katalog dengan stok dan rekomendasi ukuran. 
| 3 Ketersediaan | `AdminStokServlet` | `/admin/kalender?id=`, `/admin/kalender/stok` | admin/kalender; bagian stok per ukuran di produk-detail | `AdminStokServlet`, JDBC tabel `stok_produk` dan `jadwal_sewa`, pengelolaan stok per ukuran, penandaan stok rusak, pemeriksaan bentrok jadwal, reservasi, pelepasan reservasi, dan kalender penyewaan. 
| 4 Ukuran | `UkuranServlet` | `/ukuran` | ukuran; bagian rekomendasi ukuran di produk-detail; filter "sesuai ukuran saya" di katalog | `UkuranServlet`, JDBC tabel `ukuran_pelanggan`, validasi ukuran tubuh, rekomendasi ukuran berdasarkan jenis pakaian, peringatan ketidakcocokan ukuran, serta penyediaan logika kecocokan untuk filter katalog dan pemesanan. 
| 5 Penyewaan | `SewaServlet`, `AdminSewaServlet` | `/sewa`, `/sewa/batal`, `/riwayat`, `/admin`, `/admin/sewa/serahkan`, `/admin/sewa/kembali` | riwayat, admin/dashboard | `SewaServlet`, `AdminSewaServlet`, JDBC tabel `penyewaan`, `item_sewa`, dan `data_pengembalian`, checkout, riwayat, perubahan status, pembatalan, penyerahan pakaian, pengembalian, dan perhitungan denda. 
| 6 Pembayaran | `PembayaranServlet`, `AdminTransaksiServlet` | `/sewa/bayar`, `/transaksi/struk?id=`, `/admin/transaksi`, `/admin/transaksi/verifikasi` | struk, bagian bayar di riwayat, admin/transaksi | `PembayaranServlet`, `AdminTransaksiServlet`, JDBC tabel `transaksi`, simulasi pembayaran, unggah bukti transfer, verifikasi transaksi, pembuatan struk, dan integrasi status pembayaran dengan status penyewaan. 

Catatan: route `/ukuran` (FR-08) sengaja dipisah ke `UkuranServlet` supaya Paket 1 (`AuthServlet`) dan Paket 4 tidak mengedit berkas yang sama.
Id dikirim sebagai parameter (`?id=5`); di servlet dibaca dengan `id(req)`.

Tiap servlet berisi komentar `PJ:` dan `TODO:`. Satu JSP boleh disentuh beberapa orang (mis. `riwayat.jsp`
dipegang Paket 5, tetapi bagian bayarnya milik Paket 6; `produk-detail.jsp` dipegang Paket 2, tetapi bagian stok milik Paket 3 dan rekomendasi ukuran milik Paket 4); sepakati sebelum mengubah bagian orang lain.

---------------------------------------------------------------------------
## 2. Pembagian 26 class untuk 6 paket

Mengikuti Tabel 3.9 proposal (urutan paket = urutan anggota di laporan).

| Paket | PJ | Modul / FR | Class | Pekerjaan tambahan |
|---|---|---|---|---|
| 1 Akun | Nur Afni | FR-01, 02 | `Pengguna`, `Pelanggan`, `Admin` (3) | `AuthServlet`, JDBC tabel `pengguna`, registrasi, login, logout, ubah profil, hash password BCrypt, session, validasi hak akses, dan method penghubung Pelanggan/Admin. |
| 2 Produk & Katalog | Milla | FR-03, 04, 05 | `Produk`, `Gaun`, `Jas`, `PakaianAdat`, `Aksesoris`, `Katalog` (6) | `KatalogServlet`, `AdminProdukServlet`, JDBC tabel `produk`, CRUD pakaian, pencarian, filter, pengurutan harga, polymorphism tarif, serta integrasi katalog dengan stok dan rekomendasi ukuran. |
| 3 Ketersediaan | Mutiara | FR-06, 07 | `StokProduk`, `JadwalSewa`, `ManajerKetersediaan` (3) | `AdminStokServlet`, JDBC tabel `stok_produk` dan `jadwal_sewa`, pengelolaan stok per ukuran, penandaan stok rusak, pemeriksaan bentrok jadwal, reservasi, pelepasan reservasi, dan kalender penyewaan. |
| 4 Ukuran | Naura | FR-08, 09 | `UkuranPelanggan`, `PanduanUkuran`, `PanduanUkuranGaun`, `PanduanUkuranJas`, `PanduanUkuranAdat` (5) | `UkuranServlet`, JDBC tabel `ukuran_pelanggan`, validasi ukuran tubuh, rekomendasi ukuran berdasarkan jenis pakaian, peringatan ketidakcocokan ukuran, serta penyediaan logika kecocokan untuk filter katalog dan pemesanan. |
| 5 Penyewaan | Neila | FR-10, 11, 14 | `Penyewaan`, `ItemSewa`, `StatusSewa`, `DataPengembalian` (4) | `SewaServlet`, `AdminSewaServlet`, JDBC tabel `penyewaan`, `item_sewa`, dan `data_pengembalian`, checkout, riwayat, perubahan status, pembatalan, penyerahan pakaian, pengembalian, dan perhitungan denda. |
| 6 Pembayaran | Tiara | FR-12, 13 | `Transaksi`, `StatusBayar`, `Pembayaran`, `DompetDigital`, `TransferBank` (5) | `PembayaranServlet`, `AdminTransaksiServlet`, JDBC tabel `transaksi`, simulasi pembayaran, unggah bukti transfer, verifikasi transaksi, pembuatan struk, dan integrasi status pembayaran dengan status penyewaan. |

### File yang harus dikerjakan tiap anggota
Semua berkas di bawah sudah ada (kerangka + komentar `TODO`). Cari `TODO` dan `PJ:` di berkas itu untuk tahu apa yang diisi.
Folder: model = `src/main/java/rentwear/model/`, servlet = `src/main/java/rentwear/controller/`, JSP = `src/main/webapp/WEB-INF/views/`.

| Anggota | Class di `model/` | Servlet di `controller/` | JSP yang disesuaikan (ganti `Map` jadi objek model) | Tabel |
|---|---|---|---|---|
| **Nur Afni** (1 Akun) | `Pengguna`, `Pelanggan`, `Admin` | `AuthServlet` | `login`, `daftar`, `profil` | `pengguna` |
| **Milla** (2 Produk) | `Produk`, `Gaun`, `Jas`, `PakaianAdat`, `Aksesoris`, `Katalog` | `KatalogServlet`, `AdminProdukServlet` | `katalog`, `produk-detail`, `admin/produk` | `produk` |
| **Mutiara** (3 Ketersediaan) | `StokProduk`, `JadwalSewa`, `ManajerKetersediaan` | `AdminStokServlet` | `admin/kalender` | `stok_produk`, `jadwal_sewa` |
| **Naura** (4 Ukuran) | `UkuranPelanggan`, `PanduanUkuran`, `PanduanUkuranGaun`, `PanduanUkuranJas`, `PanduanUkuranAdat` | `UkuranServlet` | `ukuran` (+ bagian rekomendasi di `produk-detail`) | `ukuran_pelanggan` |
| **Neila** (5 Penyewaan) | `Penyewaan`, `ItemSewa`, `StatusSewa`, `DataPengembalian` | `SewaServlet`, `AdminSewaServlet` | `riwayat`, `admin/dashboard` | `penyewaan`, `item_sewa`, `data_pengembalian` |
| **Tiara** (6 Pembayaran) | `Transaksi`, `StatusBayar`, `Pembayaran`, `DompetDigital`, `TransferBank` | `PembayaranServlet`, `AdminTransaksiServlet` | `struk`, `admin/transaksi`, form bayar di `riwayat` | `transaksi` |

Catatan:
- Berkas model memakai package `rentwear.model`; contoh koneksi database ada di `config/Koneksi.java`, dan contoh JDBC di bagian 1.
- `riwayat.jsp` dipakai bersama: Neila (daftar pesanan) dan Tiara (form bayar). Edit bagian masing-masing saja.
- `produk-detail.jsp` dipakai Milla (info produk), Naura (rekomendasi ukuran), dan Mutiara (stok per ukuran). Sepakati dulu sebelum mengedit.
- Yang **tidak perlu diubah**: `BaseServlet`, `Server.java`, `Koneksi.java` (kecuali sandi MySQL lokal), `Tampilan.java`, `PenangananError`, `layout/header.jsp`, `layout/footer.jsp`, `style.css`.
- Setelah semua paket jadi: hapus `dev/DataTiruan.java`, `DevServlet.java`, dan tautan "masuk sebagai ..." di `login.jsp`.

### Titik temu antar paket (kontrak, proposal 3.4.1)
- `Penyewaan` (5) memanggil `ManajerKetersediaan.cekKetersediaan()` dan `reservasi()` (3).
- `ItemSewa.hitungSubtotal()` (5) memanggil `Produk.hitungHargaSewa()` (2).
- `Katalog.filterSesuaiUkuran()` (2) memanggil `PanduanUkuran.cocok()` (4).
- `Produk.getPanduanUkuran()` (2) mengembalikan subkelas `PanduanUkuran` (4).
- `Transaksi.verifikasi()` (6) mengubah status `Penyewaan` lewat `StatusSewa` (5).
- Semua halaman memakai `Pengguna.getPeran()` (1) untuk hak akses.

Paket 2 dan Paket 4 paling bergantung satu sama lain (katalog memakai panduan ukuran): sepakati signature `PanduanUkuran.cocok()` dan `tentukanUkuran()` lebih dulu.

Selama menunggu kelas paket lain selesai, uji kelasmu dengan data tiruan (dummy).
**Jangan mengubah signature method milik paket lain tanpa persetujuan.**


**Perlu keputusan kelompok:**
- Rumus denda dan biaya kerusakan belum ada di laporan (hanya atribut `dendaPerHari` dan `biayaKerusakan`). Usulan ada di komentar `model/DataPengembalian.java`: denda = hari telat x tarif harian sewa, kerusakan = 0 / 25% / 100% total sewa. Teks di `produk-detail.jsp` sudah mengikuti usulan ini.
- Laporan tidak menyebut database. MySQL (lewat JDBC) adalah pilihan implementasi; sebaiknya satu kalimat ditambahkan ke laporan.
- `BayarDiTempat` hanya muncul di satu baris Tabel 2.4 halaman 14, tidak ada di class diagram maupun hitungan 26 class. Tidak diimplementasikan; hapus barisnya dari laporan.
---------------------------------------------------------------------------
## 3. Tools yang dibutuhkan

| Kebutuhan | Wajib? | Keterangan |
|---|---|---|
| **JDK 17** | Wajib | Cek: `java -version` harus 17.x. Unduh Microsoft OpenJDK 17 atau Temurin 17. |
| **Apache Maven 3.9+** | Wajib | Cek: `mvn -version`. (Tidak perlu jika memakai Maven bawaan NetBeans.) |
| **Editor** | Pilih salah satu | **VS Code** (disarankan), atau **NetBeans 17+**. |
| Browser (Chrome / Edge) | Wajib | Untuk membuka tampilan. Butuh internet karena **Bootstrap 5** (CDN) dan ikon (Google Fonts) dimuat dari internet. |
| **XAMPP (MySQL)** | **Wajib** | Database memakai MySQL lokal. Buka XAMPP Control Panel, klik **Start** pada MySQL (port 3306) sebelum menjalankan aplikasi. |
| Git | Disarankan | Untuk berbagi kode antar anggota. |

Teknologi: **Servlet + JSP + JDBC** (seperti praktikum TP13/TP15), dengan versi yang sama seperti modul PBO: **Java EE 7 (Servlet 3.1, paket `javax.servlet`)**, JSP dengan scriptlet `<% %>` (tanpa JSTL, seperti modul), MySQL Connector/J 5.1 (`com.mysql.jdbc.Driver`), dan **Tomcat 9** (sudah tertanam di proyek, tidak perlu memasang Tomcat). Versi persis TP13/TP15 belum bisa kami cek; bila berbeda, samakan di `pom.xml`.

Tambahan untuk VS Code: pasang ekstensi **Extension Pack for Java**.

---------------------------------------------------------------------------
## 4. Cara menjalankan (step by step)

### 0. Siapkan database (sekali saja)
Skema dan data uji ada di **[database/rentwear.sql](database/rentwear.sql)** (penjelasan kolom: **[SQL-TEMPLATE.md](SQL-TEMPLATE.md)**).
1. Jalankan **MySQL** di XAMPP Control Panel (Start).
2. Buka http://localhost/phpmyadmin > tab **SQL** > tempel seluruh isi `database/rentwear.sql` > **Go**. Database `rentwear` dan 9 tabel terbentuk. (Jalankan sekali saja; untuk mengulang, hapus dulu database `rentwear`.)
3. Bawaan XAMPP: user `root`, sandi kosong. Bila berbeda, ubah konstanta `USER` / `SANDI` di `src/main/java/rentwear/config/Koneksi.java` (jangan commit sandi pribadi).
4. Tiap anggota memakai MySQL lokal masing-masing.
5. Gagal konek (`Communications link failure`)? MySQL belum menyala atau port 3306 dipakai program lain. `Unknown database 'rentwear'`? Langkah 2 belum dijalankan.

**Akun admin awal** tersedia sebagai data seed di `rentwear.sql` (email `admin@rentwear.id`, sandi `admin123`, disimpan sebagai hash BCrypt). Akun ini baru bisa dipakai **setelah login dan registrasi asli selesai diimplementasikan** (Paket 1, saat ini masih TODO). Selama frontend dikembangkan, gunakan akses dummy lewat `DevServlet`: `/dev/masuk?peran=Admin` atau `/dev/masuk?peran=Pelanggan`. Jadi halaman Login dan Daftar saat ini belum berfungsi.

Catatan: halaman bawaan memakai data tiruan, jadi bisa dilihat tanpa database. Database baru dipakai setelah kodemu memanggil `Koneksi.buka()`.

### A. Lewat terminal (paling mudah, semua editor sama)
1. Pastikan JDK 17 dan Maven terpasang (`java -version`, `mvn -version`).
2. Buka terminal **di folder proyek ini** (yang berisi `pom.xml`):
   ```
   cd /d D:\document\VS_Code\PBO_prak\rentwear-starter
   ```
3. Jalankan:
   ```
   mvn
   ```
   (sama dengan `mvn compile exec:java`; pertama kali agak lama karena mengunduh library.)
4. Tunggu sampai muncul tulisan `Started RentWear -> http://localhost:8080`.
5. Buka browser: **http://localhost:8080**
6. Untuk berhenti: tekan `Ctrl + C` di terminal.

Catatan:
- Jika muncul `'mvn' is not recognized`, tutup lalu buka ulang terminal/VS Code (PATH baru terbaca setelah restart).
- Jika muncul `No goals have been specified` atau `pom.xml not found`, terminal tidak berada di folder yang ada `pom.xml`.
- Jika port 8080 terpakai: `mvn compile exec:java "-Dexec.args=8083"` lalu buka http://localhost:8083.
- Setelah mengubah file `.jsp` / `style.css`, cukup tekan **Ctrl + F5** di browser.
  Setelah mengubah file Java, hentikan (Ctrl + C) lalu jalankan ulang.

### B. Lewat VS Code
**Persiapan (sekali saja)**
1. Pasang **JDK 17** lalu cek di terminal: `java -version` (harus 17.x).
2. Buka VS Code > menu Extensions (`Ctrl + Shift + X`) > cari dan pasang **Extension Pack for Java**. Restart VS Code setelah selesai.
3. Nyalakan **MySQL** di XAMPP Control Panel (klik Start, tunggu hijau).

**Menjalankan**
1. `File > Open Folder...` pilih folder `rentwear-starter` (folder yang langsung berisi `pom.xml`, bukan folder di atasnya). Klik **Yes, I trust the authors** bila ditanya.
2. Tunggu ikon loading di kiri bawah / kanan bawah selesai. Pertama kali bisa beberapa menit karena Maven mengunduh library. Pastikan tidak ada tulisan merah di panel **Problems**.
3. Buka `src/main/java/rentwear/Server.java`.
4. Klik tulisan **Run** yang muncul di atas `public static void main` (atau tekan `F5`, pilih Java bila diminta).
5. Lihat panel **Terminal / Debug Console** di bawah. Tunggu sampai muncul `Started RentWear -> http://localhost:8080`.
6. Buka browser: http://localhost:8080
7. Berhenti: klik tombol kotak merah (Stop) di toolbar debug, atau `Ctrl + C` di terminal.

**Cara lain**: buka terminal VS Code (`Ctrl + ` `) lalu ketik `mvn` (sama seperti cara A).

**Kalau gagal**
- `Communications link failure`: MySQL di XAMPP belum Start.
- `Port 8080 was already in use`: ada program lain di port 8080; hentikan, atau pakai port lain (lihat catatan cara A).
- Tombol Run tidak muncul: tunggu proyek selesai dimuat, atau `Ctrl + Shift + P` > **Java: Clean Java Language Server Workspace** > Restart.
- `Could not find or load main class rentwear.Server` / `ClassNotFoundException: rentwear.Server`: folder `target` belum ada (baru dihapus atau baru clone). Jalankan `mvn compile` sekali di terminal, lalu Run lagi. Bila masih gagal: `Ctrl + Shift + P` > **Java: Clean Java Language Server Workspace** > Restart and delete.
- `ClassNotFoundException` atau halaman 404 padahal aplikasi sudah jalan: jalankan lewat terminal dengan `mvn` (cara A).
- Setelah mengubah file Java, hentikan lalu Run lagi. Mengubah file `.jsp` cukup refresh browser (`Ctrl + F5`).

### C. Lewat NetBeans dengan Tomcat eksternal (seperti praktikum)
Di NetBeans aplikasi dijalankan di **Apache Tomcat 9** yang terpasang terpisah (boleh Tomcat bawaan XAMPP), bukan Tomcat tertanam.

**Persiapan (sekali saja)**
1. Pasang **JDK 17**, lalu di NetBeans: `Tools > Java Platforms` pastikan JDK 17 terdaftar. Bila perlu atur `netbeans_jdkhome` di `etc/netbeans.conf` (folder instalasi NetBeans).
2. Siapkan **Apache Tomcat 9** (atau 8.5), bukan 10 ke atas, karena memakai paket `javax.servlet` seperti modul. Unduh zip dari tomcat.apache.org lalu ekstrak, atau pakai folder Tomcat dari XAMPP.
3. Daftarkan Tomcat di NetBeans: tab **Services** > klik kanan **Servers** > **Add Server...** > *Apache Tomcat or TomEE* > **Next** > isi **Server Location** dengan folder Tomcat tadi, isi user dan sandi (bebas, mis. `admin`) > **Finish**.
4. Nyalakan **MySQL** di XAMPP Control Panel (klik Start).

**Menjalankan**
1. `File > Open Project...` pilih folder `rentwear-starter`. Proyek dengan ikon Maven akan terdeteksi; klik **Open Project**.
2. Tunggu di kanan bawah sampai *Scanning projects* / *Downloading dependencies* selesai (pertama kali agak lama).
3. Klik kanan proyek **rentwear** > **Properties** > **Run** > pada **Server** pilih Tomcat tadi > **OK**.
4. Klik kanan proyek > **Clean and Build**, lalu klik kanan > **Run** (atau tombol panah hijau).
5. Browser terbuka sendiri. Bila tidak, buka **http://localhost:8080/rentwear/** (ada `/rentwear` di depan alamat, sesuai nama aplikasi).
6. Berhenti: tab **Services > Servers**, klik kanan Tomcat > **Stop**.

**Kalau gagal**
- `Communications link failure`: MySQL di XAMPP belum Start.
- `release version 17 not supported` / `invalid target release`: NetBeans masih memakai JDK lama; atur ke JDK 17 (persiapan nomor 1) lalu *Clean and Build* ulang.
- Halaman 404: pastikan alamatnya memakai `/rentwear/` di depan, dan Tomcat yang dipilih versi 9.
- `Port 8080 was already in use`: hentikan program lain di port 8080 (mis. Tomcat yang jalan dari terminal), atau ganti port di `conf/server.xml` Tomcat.
- Setelah mengubah file Java, jalankan ulang (Run). Mengubah `.jsp` cukup refresh browser (`Ctrl + F5`).

### Melihat halaman yang sudah jadi
Halaman tampil memakai **data tiruan** (`dev/DataTiruan.java`) supaya tampilan bisa dilihat sebelum backend jadi.
Jalankan aplikasi dulu (cara A/B/C), lalu buka alamat berikut di browser.
**Pada cara C (NetBeans) tambahkan `/rentwear` setelah `localhost:8080`**, mis. `http://localhost:8080/rentwear/produk?id=1`.

**Tanpa login**

| Alamat | Halaman |
|---|---|
| http://localhost:8080/ | Katalog (cari, filter, urut) |
| http://localhost:8080/produk?id=1 | Detail produk (id 1-4) |
| http://localhost:8080/login | Masuk |
| http://localhost:8080/daftar | Daftar akun |

**Sebagai pelanggan** - buka dulu http://localhost:8080/dev/masuk?peran=Pelanggan

| Alamat | Halaman |
|---|---|
| http://localhost:8080/riwayat | Riwayat penyewaan |
| http://localhost:8080/ukuran | Ukuran badan saya |
| http://localhost:8080/profil | Profil |
| http://localhost:8080/transaksi/struk?id=11 | Struk pembayaran |

**Sebagai admin** - buka dulu http://localhost:8080/dev/masuk?peran=Admin

| Alamat | Halaman |
|---|---|
| http://localhost:8080/admin | Dashboard penyewaan |
| http://localhost:8080/admin/produk | Kelola produk |
| http://localhost:8080/admin/kalender?id=1 | Kalender ketersediaan produk id 1 |
| http://localhost:8080/admin/transaksi | Verifikasi transaksi |

Tombol simpan/kirim di form belum semuanya bekerja dan akan menampilkan pesan "Belum diimplementasikan".
Kolom kata sandi sudah punya tombol ikon mata untuk melihat/menyembunyikan sandi.
Hapus `DevServlet` dan `DataTiruan` setelah login dan data asli selesai.

---------------------------------------------------------------------------
## 4b. Kerja bersama lewat GitHub (step by step)

### Satu orang saja (pembuat repo), sekali di awal
1. Buka github.com > **New repository**, nama misalnya `rentwear`. **Jangan** centang "Add README" / ".gitignore" (sudah ada di proyek).
2. Settings > Collaborators > tambahkan lima anggota lain.
3. Di terminal, di folder `rentwear-starter`:
   ```
   git init
   git add .
   git commit -m "Starter RentWear"
   git branch -M main
   git remote add origin https://github.com/USERNAME/rentwear.git
   git push -u origin main
   ```
   Ganti `USERNAME/rentwear` dengan alamat repo. Bila diminta login, pakai akun GitHub atau personal access token.

### Semua anggota lain, sekali di awal
```
git clone https://github.com/USERNAME/rentwear.git
cd rentwear
```
Lalu ikuti bagian 4 (siapkan MySQL dan jalankan aplikasi).

### Alur kerja harian (tiap orang, satu branch per paket)
1. Ambil kode terbaru: `git checkout main` lalu `git pull origin main`.
2. Buat branch paketmu (sekali): `git checkout -b paket-1-akun`
   (contoh nama lain: `paket-2-produk-katalog`, `paket-3-ketersediaan`, `paket-4-ukuran`, `paket-5-penyewaan`, `paket-6-pembayaran`).
3. Kerjakan, lalu simpan:
   ```
   git add .
   git commit -m "Implementasi registrasi pelanggan"
   git push -u origin paket-1-akun
   ```
   Push berikutnya cukup `git push`.
4. Bila satu bagian sudah jalan, buka GitHub > **Compare & pull request** > minta satu anggota lain memeriksa, lalu **Merge** ke `main`.
5. Sebelum lanjut bekerja, bawa perubahan teman ke branchmu: `git pull origin main`.

### Push kodingan baru (setelah push pertama)
Cukup tiga perintah, di branch paketmu:
```
git status                      (lihat berkas apa yang berubah)
git add .
git commit -m "Pesan singkat: apa yang dikerjakan"
git push
```
Cek dulu dengan `git branch` bahwa kamu tidak sedang di `main`. Setelah `git push`, perubahan otomatis ikut masuk ke Pull Request yang sudah terbuka (bila ada).

Bila `git push` ditolak (`rejected` / `fetch first`), berarti ada perubahan baru di GitHub. Ambil dulu, lalu push ulang:
```
git pull origin main
git push
```
Bila baru `git init` dan push ke repo yang sudah berisi (mis. remote sudah ada): `git remote -v` untuk melihat alamat remote; salah alamat diperbaiki dengan `git remote set-url origin https://github.com/USERNAME/rentwear.git`.

Salah commit pesan atau lupa satu berkas, **belum** di-push: `git add .` lalu `git commit --amend`. Sudah di-push: buat commit baru saja, jangan `--force`.

### Aturan agar tidak bentrok
- Edit hanya berkas paketmu (lihat bagian 2). Perlu mengubah berkas paket lain, kabari pemiliknya dulu.
- Jangan ubah signature method milik paket lain (kontrak, bagian 2).
- Jangan commit sandi MySQL pribadi di `config/Koneksi.java`.
- Bila muncul `CONFLICT` saat `git pull`, buka berkas yang bertanda `<<<<<<<`, pilih isi yang benar, hapus tandanya, lalu `git add .` dan `git commit`. Bila ragu, tanya sebelum memilih.
- Jangan `git push --force`.

### Membagikan kode sebagai ZIP (bukan lewat GitHub)
- Hapus folder **`target`** dulu (hasil kompilasi, dibuat ulang otomatis saat `mvn` atau Build). Sudah masuk `.gitignore`, jadi tidak ikut ke GitHub.
- Folder **`.git`** berisi riwayat commit. Sertakan hanya bila penerima memang perlu riwayatnya; bila tidak, hapus dari salinan ZIP (jangan hapus dari folder kerjamu sendiri).
- Jangan ikutkan sandi MySQL pribadi di `Koneksi.java`.
