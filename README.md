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

Repo sudah dibuat dan `main` sudah berisi proyek. Anggota lain **tidak perlu `git init`**; cukup ambil (clone) lalu lanjutkan di branch paket masing-masing. Alamat repo: `https://github.com/nouraae/rentwear.git` (kamu sudah ditambahkan sebagai collaborator; bila belum bisa push, minta undangan di GitHub).

### A. Persiapan awal (sekali saja per orang)

1. **Cek Git:** `git --version`. Belum ada? Pasang dari https://git-scm.com lalu buka ulang terminal.
2. **Isi identitas** (nama dan email yang sama dengan akun GitHub-mu):
   ```
   git config --global user.name "Nama Kamu"
   git config --global user.email "emailkamu@contoh.com"
   ```
3. **Ambil proyek** (pilih folder kerja dulu, misalnya `D:\document\VS_Code\PBO_prak`):
   ```
   git clone https://github.com/nouraae/rentwear.git
   cd rentwear
   ```
   Saat pertama kali push, GitHub meminta login lewat browser; ikuti saja.
4. **Jalankan aplikasi dan siapkan database** sesuai bagian 4 (impor `rentwear.sql`, lalu `mvn`). Pastikan http://localhost:8080 tampil sebelum mulai mengubah kode.
5. **Sudah punya folder dari ZIP atau salinan lama?** Jangan ditimpa. Clone ke folder baru, lalu salin berkas kerjamu ke berkas yang sama di folder baru (lihat juga "Mulai di sini" nomor 2).

### B. Membuat branch paketmu (sekali saja)

Jangan bekerja di `main`. Satu paket = satu branch:

| Paket | Nama branch |
|---|---|
| 1 Akun | `paket-1-akun` |
| 2 Produk & Katalog | `paket-2-produk-katalog` |
| 3 Ketersediaan | `paket-3-ketersediaan` |
| 4 Ukuran | `paket-4-ukuran` |
| 5 Penyewaan | `paket-5-penyewaan` |
| 6 Pembayaran | `paket-6-pembayaran` |

```
git checkout main
git pull origin main
git checkout -b paket-1-akun
```
(ganti `paket-1-akun` dengan branch paketmu). Cek posisi dengan `git branch`; tanda `*` harus ada di branch paketmu.

### C. Alur setiap kali mengerjakan (diulang terus)

1. **Ambil perubahan terbaru** dari teman, sebelum mulai mengetik:
   ```
   git checkout main
   git pull origin main
   git checkout paket-1-akun
   git merge main
   ```
   (`merge main` membawa perubahan teman ke branch-mu. Bila muncul `CONFLICT`, lihat bagian E.)
2. **Kerjakan kode** hanya di berkas paketmu (lihat bagian 2), lalu jalankan `mvn` dan cek di browser. Berhenti dengan `Ctrl + C`.
3. **Lihat apa yang berubah:** `git status`. Pastikan hanya berkas paketmu yang muncul. Berkas aneh (misalnya sandi MySQL di `Koneksi.java`) **jangan** ikut.
4. **Simpan (commit):**
   ```
   git add .
   git commit -m "Implementasi registrasi pelanggan"
   ```
   Tulis pesan singkat yang menjelaskan isinya. Commit kecil dan sering lebih aman daripada satu commit besar.
5. **Kirim ke GitHub (push):**
   ```
   git push -u origin paket-1-akun
   ```
   Untuk push berikutnya cukup `git push`.
6. Ulangi dari langkah 2 sampai bagianmu selesai.

### D. Menggabungkan ke `main` (setelah satu bagian jalan)

1. Buka repo di GitHub. Muncul tombol **Compare & pull request** untuk branch-mu; klik.
2. Isi judul dan ringkasan singkat (apa yang diisi, cara mengeceknya), lalu **Create pull request**.
3. Minta **satu anggota lain** memeriksa. Setelah disetujui, klik **Merge pull request**, lalu **Confirm merge**.
4. Semua orang lalu menjalankan `git checkout main` dan `git pull origin main` supaya kodenya sama.
5. Lanjut mengerjakan bagian berikutnya di branch yang sama: kembali ke bagian C langkah 1.

### E. Kalau ada masalah

| Masalah | Penyelesaian |
|---|---|
| Push ditolak (`rejected` / `fetch first`) | `git pull origin paket-1-akun`, lalu `git push` |
| `CONFLICT` saat pull atau merge | Buka berkas bertanda `<<<<<<<`, pilih isi yang benar (biasanya gabungan keduanya), hapus tanda `<<<<<<<`, `=======`, `>>>>>>>`, lalu `git add .` dan `git commit`. Ragu? Tanya pemilik berkasnya |
| Salah commit, belum di-push | Perbaiki berkasnya, `git add .`, lalu `git commit --amend` |
| Salah commit, sudah di-push | Buat commit baru yang memperbaikinya. Jangan `--force` |
| Terlanjur bekerja di `main` (belum commit) | `git checkout -b paket-1-akun`; perubahanmu ikut pindah ke branch baru |
| Lupa branch mana yang aktif | `git branch` |
| Salah alamat remote | `git remote set-url origin <alamat>` |

### F. Aturan agar tidak bentrok

- Edit hanya berkas paketmu; perlu mengubah berkas paket lain, kabari pemiliknya dulu.
- `AdminController.java`: hanya bagian paketmu (`// === Paket N ===`), jangan memformat ulang bagian orang lain, commit kecil dan sering, `git pull origin main` sebelum mengedit.
- Jangan ubah signature method milik paket lain (kontrak di proposal 3.4.1).
- Jangan commit sandi MySQL pribadi (`Koneksi.java`) dan jangan commit folder `target`.
- Jangan `git push --force`.

**Membagikan sebagai ZIP:** hapus folder `target` (dibuat ulang otomatis); sertakan `.git` hanya bila penerima perlu riwayat; jangan ikutkan sandi MySQL pribadi.
