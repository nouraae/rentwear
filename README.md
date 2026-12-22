# RentWear - Tugas Besar PBO (Kelompok 4)

Sistem informasi penyewaan pakaian dan fashion, dikerjakan enam orang. **Tampilan (JSP) dan routing sudah jadi**; backend masih kerangka, tiap berkas berisi komentar `PJ:` dan `TODO:`.
Teknologi: **Spring Boot 3.2 + JSP + JDBC (MySQL)**, Java 17, Maven. Tomcat sudah tertanam.

---------------------------------------------------------------------------
## Mulai di sini (wajib baca)

**1. Proyek baru pindah dari Servlet ke Spring Boot.**

| Dulu | Sekarang |
|---|---|
| `XxxServlet` (`@WebServlet`) | `XxxController` (`@Controller`, `@GetMapping`, `@PostMapping`) |
| `BaseServlet`, `Server.java` | `BaseController`, `RentwearApplication.java` |
| `javax.servlet` | `jakarta.servlet` |
| 4 servlet admin | **1 berkas `AdminController.java`** |

Tidak berubah: URL, JSP, `model/`, JDBC (`Koneksi.buka()`), BCrypt, `database/rentwear.sql`.

**2. Sudah mengisi kode sebelum pindah? Lakukan sebelum `git pull`:**
1. `git add .` lalu `git commit -m "Simpan sebelum pindah Spring Boot"`.
2. `git pull origin main`.
3. Bila `CONFLICT` karena `XxxServlet.java` diganti nama: **jangan hapus kodemu**. Salin isi method ke `XxxController.java` yang baru (contoh bentuk: `AuthController.java`; method mengembalikan `String`). Untuk admin, taruh di bagian paketmu di `AdminController.java`.
4. Kode `model/` dan JDBC-mu dipakai apa adanya; cukup ganti `javax.servlet` jadi `jakarta.servlet` bila ada.
5. Jalankan `mvn` dan cek http://localhost:8080 (pertama kali lama). Gagal? Hapus folder `target`, ulangi.

**3. `AdminController.java` dipakai empat orang** (Milla: produk, Mutiara: kalender/stok, Neila: dashboard sewa, Tiara: transaksi). Berkasnya dibagi per bagian dengan komentar `// === Paket N ===`. Edit **hanya bagian paketmu**, jangan memformat ulang bagian orang lain, `git pull origin main` sebelum mulai mengedit, commit kecil dan sering.

---------------------------------------------------------------------------
## 1. Struktur proyek

MVC: Model (`model/`), View (JSP), Controller (Spring MVC). Database lewat **JDBC langsung**, tanpa service/repository/DTO.
Penanda: **[ISI]** diisi anggota, **[JADI]** jangan diubah tanpa kabar, **[HAPUS]** sementara.

```
rentwear-starter
├─ pom.xml, README.md, SQL-TEMPLATE.md (penjelasan kolom tabel)      [JADI]
├─ database/rentwear.sql            [JADI]  skema 9 tabel + data uji
└─ src/main
   ├─ resources/application.properties      [JADI]  setelan JSP, batas unggahan 2 MB
   ├─ java/rentwear
   │  ├─ RentwearApplication.java   [JADI]  titik masuk
   │  ├─ config/                    [JADI]  Koneksi (Koneksi.buka()), Tampilan (h(), rupiah())
   │  ├─ exception/                 [JADI]  BisnisException, PenangananError (tampil di galat.jsp)
   │  ├─ dev/DataTiruan.java        [HAPUS] data tiruan
   │  ├─ model/                     [ISI]   26 class + logika OOP (+ JDBC bila butuh database)
   │  └─ controller/                [ISI]   BaseController [JADI], DevController [HAPUS],
   │                                        Auth, Katalog, Ukuran, Sewa, Pembayaran, Admin
   └─ webapp                        [JADI]  style.css, site.js, img/ (Bootstrap 5 via CDN)
      └─ WEB-INF/views/             JSP: layout/, katalog, produk-detail, login, daftar, profil,
                                    ukuran, riwayat, struk, galat, admin/{dashboard,produk,kalender,transaksi}
```

Jangan diubah: `BaseController`, `RentwearApplication`, `Koneksi.java` (kecuali sandi MySQL lokal, jangan di-commit), `Tampilan`, `PenangananError`, `layout/*.jsp`, `style.css`.
Setelah semua paket jadi: hapus `DataTiruan.java`, `DevController.java`, dan tautan "masuk sebagai ..." di `login.jsp`.

---------------------------------------------------------------------------
## 2. Siapa mengerjakan apa

Folder: `src/main/java/rentwear/model/`, `.../controller/`, `src/main/webapp/WEB-INF/views/`. Cari `TODO` dan `PJ:` di berkasmu.

| Paket | PJ | Class di `model/` | Controller | Route | JSP | Tabel |
|---|---|---|---|---|---|---|
| 1 Akun (FR-01,02) | Nur Afni | `Pengguna`, `Pelanggan`, `Admin` | `AuthController` | `/login` `/daftar` `/keluar` `/profil` | login, daftar, profil | `pengguna` |
| 2 Produk & Katalog (FR-03,04,05) | Milla | `Produk`, `Gaun`, `Jas`, `PakaianAdat`, `Aksesoris`, `Katalog` | `KatalogController`, `AdminController` | `/` `/produk?id=` `/admin/produk` (+`/hapus`) | katalog, produk-detail, admin/produk | `produk` |
| 3 Ketersediaan (FR-06,07) | Mutiara | `StokProduk`, `JadwalSewa`, `ManajerKetersediaan` | `AdminController` | `/admin/kalender?id=` `/admin/kalender/stok` | admin/kalender | `stok_produk`, `jadwal_sewa` |
| 4 Ukuran (FR-08,09) | Naura | `UkuranPelanggan`, `PanduanUkuran`, `PanduanUkuranGaun/Jas/Adat` | `UkuranController` | `/ukuran` | ukuran (+ rekomendasi di produk-detail) | `ukuran_pelanggan` |
| 5 Penyewaan (FR-10,11,14) | Neila | `Penyewaan`, `ItemSewa`, `StatusSewa`, `DataPengembalian` | `SewaController`, `AdminController` | `/sewa` `/sewa/batal` `/riwayat` `/admin` `/admin/sewa/serahkan` `/admin/sewa/kembali` | riwayat, admin/dashboard | `penyewaan`, `item_sewa`, `data_pengembalian` |
| 6 Pembayaran (FR-12,13) | Tiara | `Transaksi`, `StatusBayar`, `Pembayaran`, `DompetDigital`, `TransferBank` | `PembayaranController`, `AdminController` | `/sewa/bayar` `/transaksi/struk?id=` `/admin/transaksi` `/admin/transaksi/verifikasi` | struk, form bayar di riwayat, admin/transaksi | `transaksi` |

- Id dikirim sebagai parameter (`?id=5`), dibaca dengan `id(req)`.
- JSP dipakai bersama, edit bagian masing-masing saja: `riwayat.jsp` (Neila: daftar, Tiara: form bayar); `produk-detail.jsp` (Milla: info, Mutiara: stok, Naura: rekomendasi ukuran).

**Titik temu antar paket (kontrak):**
- `Penyewaan` (5) memanggil `ManajerKetersediaan.cekKetersediaan()` dan `reservasi()` (3).
- `ItemSewa.hitungSubtotal()` (5) memanggil `Produk.hitungHargaSewa()` (2).
- `Katalog.filterSesuaiUkuran()` (2) memanggil `PanduanUkuran.cocok()` (4); `Produk.getPanduanUkuran()` (2) mengembalikan `PanduanUkuran` (4).
- `Transaksi.verifikasi()` (6) mengubah status `Penyewaan` lewat `StatusSewa` (5).
- Hak akses di semua halaman memakai `Pengguna.getPeran()` (1).

Paket 2 dan 4 paling saling bergantung: sepakati `PanduanUkuran.cocok()` dan `tentukanUkuran()` dulu. Uji kelasmu dengan data tiruan selagi menunggu. **Jangan ubah signature method paket lain tanpa persetujuan.**

**Perlu keputusan kelompok:**
- Rumus denda dan biaya kerusakan belum ada di laporan. Usulan di `model/DataPengembalian.java`: denda = hari telat x tarif harian, kerusakan = 0 / 25% / 100% total sewa (teks di `produk-detail.jsp` sudah mengikuti).
- Laporan belum menyebut database; tambahkan satu kalimat bahwa MySQL (JDBC) dipakai.
- `BayarDiTempat` hanya ada di satu baris Tabel 2.4 hal. 14 dan tidak diimplementasikan; hapus barisnya dari laporan.

---------------------------------------------------------------------------
## 3. Cara menulis kode

**Controller.** Method mengembalikan nama JSP, atau `redirect:` setelah POST (pembantu di `BaseController`):
```java
@GetMapping("/ukuran")
public String form(HttpServletRequest req) {
    if (!cek(req, "Pelanggan")) return alihkan("/login");   // cek peran dari session
    req.setAttribute("ukuran", ...);                         // data untuk JSP
    return tampil(req, "ukuran");                            // membuka WEB-INF/views/ukuran.jsp
}

@PostMapping("/ukuran")
public String simpan(HttpServletRequest req) {
    if (!cek(req, "Pelanggan")) return alihkan("/login");
    String tinggi = req.getParameter("tinggi");
    pesan(req, "Ukuran tersimpan.");                         // tampil sekali di halaman berikutnya
    return alihkan("/ukuran");
}
```
- `pesan` / `galat` / `peringatan`: pesan sekali tampil, dibaca JSP lewat `request.getAttribute("pesan")` dst.
- Aturan bisnis dilanggar: `throw new BisnisException("Stok tidak cukup")`, otomatis tampil di `galat.jsp`.
- Session setelah login: `idPengguna` (int), `nama`, `peran` (`"Pelanggan"` / `"Admin"`).

**JDBC** (standar semua anggota): selalu try-with-resources dan tanda `?`, jangan menggabungkan string SQL:
```java
try (Connection c = Koneksi.buka();
     PreparedStatement ps = c.prepareStatement("SELECT * FROM produk WHERE id_produk = ?")) {
    ps.setInt(1, id);
    ResultSet rs = ps.executeQuery();
    if (rs.next()) { String nama = rs.getString("nama"); double harga = rs.getDouble("harga_dasar"); }
}
```
INSERT/UPDATE/DELETE pakai `ps.executeUpdate()`. Proses multi-tabel dibungkus transaksi (contoh di komentar `Koneksi.java`).

**Kata sandi:** `BCrypt.hashpw(sandi, BCrypt.gensalt())` saat daftar, `BCrypt.checkpw(sandi, hash)` saat login (`org.mindrot.jbcrypt.BCrypt`).

---------------------------------------------------------------------------
## 4. Menjalankan aplikasi

**Kebutuhan:** JDK 17 (`java -version`), Maven 3.9+ (`mvn -version`), **XAMPP** (MySQL), browser dengan internet (Bootstrap dan ikon dari CDN), Git. Editor: VS Code (+ **Extension Pack for Java**) atau NetBeans 17+.

**Database (sekali saja):**
1. Start **MySQL** di XAMPP (port 3306). Tiap anggota memakai MySQL lokalnya sendiri.
2. http://localhost/phpmyadmin > tab **SQL** > tempel isi [database/rentwear.sql](database/rentwear.sql) > **Go**. (Mengulang? Hapus dulu database `rentwear`.)
3. Bawaan XAMPP: user `root`, sandi kosong. Bila berbeda, ubah `USER`/`SANDI` di `config/Koneksi.java` (jangan di-commit).
4. `Communications link failure` = MySQL belum menyala; `Unknown database 'rentwear'` = langkah 2 belum dijalankan.

Halaman bawaan memakai data tiruan, jadi bisa dilihat tanpa database. Akun admin di `rentwear.sql` (`admin@rentwear.id` / `admin123`) baru berfungsi setelah login asli (Paket 1) selesai; sebelum itu pakai `/dev/masuk?peran=Admin` atau `?peran=Pelanggan`.

**Terminal (cara termudah, semua editor):**
```
cd /d D:\document\VS_Code\PBO_prak\rentwear-starter
mvn
```
Tunggu `Started RentwearApplication in ... seconds`, buka **http://localhost:8080**, berhenti dengan `Ctrl + C`.

**VS Code:** `File > Open Folder...` pilih folder yang langsung berisi `pom.xml` > tunggu loading selesai > buka `RentwearApplication.java` > klik **Run** di atas `main` (atau `F5`).

**NetBeans** (belum diuji setelah pindah ke Spring Boot): paling aman buka proyek lalu jalankan `mvn` dari terminal. Untuk Tomcat eksternal perlu **Tomcat 10.1** (Tomcat 9 bawaan XAMPP tidak cocok), alamat `http://localhost:8080/rentwear/`.

**Masalah umum:**
- `'mvn' is not recognized`: tutup dan buka ulang terminal/VS Code.
- `pom.xml not found` / `No goals`: terminal tidak di folder yang berisi `pom.xml`.
- Port 8080 terpakai: `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"`.
- VS Code: Run tidak muncul atau `ClassNotFoundException`: jalankan `mvn compile` sekali, atau `Ctrl + Shift + P` > **Java: Clean Java Language Server Workspace**. Masih 404: jalankan lewat terminal.
- Ubah `.jsp` / `style.css`: `Ctrl + F5` di browser. Ubah Java: hentikan lalu jalankan ulang.

**Halaman yang sudah jadi.** Tampil dengan data tiruan (`dev/DataTiruan.java`). Tombol simpan/kirim belum semua bekerja dan menampilkan "Belum diimplementasikan". Kolom kata sandi sudah punya ikon mata untuk melihat/menyembunyikan sandi. Jalankan aplikasi dulu, lalu buka alamat di bawah. (Bila memakai Tomcat eksternal di NetBeans, tambahkan `/rentwear` setelah `localhost:8080`.)

**Tanpa login**

| Alamat | Halaman |
|---|---|
| http://localhost:8080/ | Katalog (cari, filter, urut) |
| http://localhost:8080/produk?id=1 | Detail produk (id 1-4) |
| http://localhost:8080/login | Masuk |
| http://localhost:8080/daftar | Daftar akun |

**Sebagai pelanggan**: buka dulu http://localhost:8080/dev/masuk?peran=Pelanggan

| Alamat | Halaman |
|---|---|
| http://localhost:8080/riwayat | Riwayat penyewaan |
| http://localhost:8080/ukuran | Ukuran badan saya |
| http://localhost:8080/profil | Profil |
| http://localhost:8080/transaksi/struk?id=11 | Struk pembayaran |

**Sebagai admin**: buka dulu http://localhost:8080/dev/masuk?peran=Admin

| Alamat | Halaman |
|---|---|
| http://localhost:8080/admin | Dashboard penyewaan |
| http://localhost:8080/admin/produk | Kelola produk |
| http://localhost:8080/admin/kalender?id=1 | Kalender ketersediaan produk id 1 |
| http://localhost:8080/admin/transaksi | Verifikasi transaksi |

---------------------------------------------------------------------------
## 5. Kerja bersama lewat GitHub

**Pembuat repo (sekali):** github.com > New repository `rentwear` (**jangan** centang README/.gitignore) > Settings > Collaborators > tambahkan lima anggota. Lalu di folder proyek:
```
git init
git add .
git commit -m "Starter RentWear"
git branch -M main
git remote add origin https://github.com/USERNAME/rentwear.git
git push -u origin main
```
**Anggota lain (sekali):** `git clone https://github.com/USERNAME/rentwear.git`, lalu ikuti bagian 4.

**Alur harian (satu branch per paket):**
1. `git checkout main` lalu `git pull origin main`.
2. Buat branch (sekali): `git checkout -b paket-1-akun` (lainnya: `paket-2-produk-katalog`, `paket-3-ketersediaan`, `paket-4-ukuran`, `paket-5-penyewaan`, `paket-6-pembayaran`).
3. Kerjakan, lalu `git add .`, `git commit -m "Implementasi registrasi pelanggan"`, `git push -u origin paket-1-akun` (berikutnya cukup `git push`). Cek `git branch`: jangan bekerja di `main`.
4. Bagian sudah jalan: GitHub > **Compare & pull request** > minta satu anggota memeriksa > **Merge** ke `main`.
5. Sebelum lanjut: `git pull origin main` untuk membawa perubahan teman.

**Push ditolak** (`rejected` / `fetch first`): `git pull origin main`, lalu `git push`. **Salah commit, belum di-push:** `git add .` lalu `git commit --amend`. **Sudah di-push:** buat commit baru, jangan `--force`. **Salah remote:** `git remote set-url origin <alamat>`.

**Aturan agar tidak bentrok:**
- Edit hanya berkas paketmu; perlu mengubah berkas paket lain, kabari pemiliknya.
- `AdminController.java`: hanya bagian paketmu, commit kecil dan sering, `git pull origin main` sebelum mengedit.
- Jangan ubah signature method milik paket lain, dan jangan commit sandi MySQL pribadi.
- `CONFLICT` saat pull: buka berkas bertanda `<<<<<<<`, pilih isi yang benar (biasanya gabungan keduanya), hapus tandanya, lalu `git add .` dan `git commit`. Ragu? Tanya dulu.
- Jangan `git push --force`.

**Membagikan sebagai ZIP:** hapus folder `target` (dibuat ulang otomatis); sertakan `.git` hanya bila penerima perlu riwayat; jangan ikutkan sandi MySQL pribadi.
