# RentWear - Starter Tugas Besar PBO (Kelompok 4)

Kerangka proyek untuk dikerjakan enam orang. **Frontend (tampilan + routing) sudah jadi**,
backend baru berupa kerangka kosong yang tiap berkasnya berisi komentar tentang apa yang harus ditulis.

---------------------------------------------------------------------------
## 1. Tools yang dibutuhkan

| Kebutuhan | Wajib? | Keterangan |
|---|---|---|
| **JDK 17** | Wajib | Cek: `java -version` harus 17.x. Unduh Microsoft OpenJDK 17 atau Temurin 17. |
| **Apache Maven 3.9+** | Wajib | Cek: `mvn -version`. (Tidak perlu jika memakai Maven bawaan NetBeans / IntelliJ.) |
| **Editor** | Pilih salah satu | **VS Code** (disarankan), **NetBeans 17+**, atau IntelliJ IDEA. |
| Browser (Chrome / Edge) | Wajib | Untuk membuka tampilan. Butuh internet karena font & ikon dari Google Fonts. |
| **XAMPP (MySQL)** | **Wajib** | Database memakai MySQL lokal. Buka XAMPP Control Panel, klik **Start** pada MySQL (port 3306) sebelum menjalankan aplikasi. |
| Git | Disarankan | Untuk berbagi kode antar anggota. |

Tambahan untuk VS Code: pasang ekstensi **Extension Pack for Java** dan **Spring Boot Extension Pack**.

---------------------------------------------------------------------------
## 2. Cara menjalankan (step by step)

### 0. Siapkan database (sekali saja)
1. Jalankan **MySQL** di XAMPP Control Panel (Start).
2. Tidak perlu membuat database: `rentwear` dibuat otomatis saat aplikasi pertama dijalankan.
3. Bawaan XAMPP: user `root`, sandi kosong. Bila berbeda, ubah `spring.datasource.username/password` di `application.properties` (jangan commit sandi pribadi).
4. Tiap anggota memakai MySQL lokal masing-masing. Data uji bersama akan disediakan lewat seed saat entity sudah jadi.
5. Gagal konek (`Communications link failure`)? MySQL belum menyala atau port 3306 dipakai program lain.

### A. Lewat terminal (paling mudah, semua editor sama)
1. Pastikan JDK 17 dan Maven terpasang (`java -version`, `mvn -version`).
2. Buka terminal **di folder proyek ini** (yang berisi `pom.xml`):
   ```
   cd /d D:\document\VS_Code\PBO_prak\rentwear-starter
   ```
3. Jalankan:
   ```
   mvn spring-boot:run
   ```
4. Tunggu sampai muncul tulisan `Started RentwearApplication`.
5. Buka browser: **http://localhost:8080**
6. Untuk berhenti: tekan `Ctrl + C` di terminal.

Catatan:
- Jika muncul `'mvn' is not recognized`, tutup lalu buka ulang terminal/VS Code (PATH baru terbaca setelah restart).
- Jika muncul `No plugin found for prefix 'spring-boot'`, berarti terminal tidak berada di folder yang ada `pom.xml`.
- Jika port 8080 terpakai: `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"` lalu buka http://localhost:8083.
- Setelah mengubah file di `static/` (HTML/CSS/JS), cukup tekan **Ctrl + F5** di browser.
  Setelah mengubah file Java, hentikan (Ctrl + C) lalu jalankan ulang.

### B. Lewat VS Code
1. `File > Open Folder...` pilih folder `rentwear-starter`.
2. Tunggu ekstensi Java selesai memuat proyek (ikon loading di kanan bawah).
3. Buka `src/main/java/rentwear/RentwearApplication.java`, klik **Run** di atas `main`
   (atau buka Spring Boot Dashboard > klik Run).
4. Buka http://localhost:8080.

### C. Lewat NetBeans (17 atau lebih baru)
1. `File > Open Project...` pilih folder `rentwear-starter` (ikon proyek Maven akan terdeteksi).
2. Klik kanan proyek > **Run Maven > Goals...** isi `spring-boot:run` > OK.
   Atau buka `RentwearApplication.java`, klik kanan > **Run File**.
3. Buka http://localhost:8080.

### D. Lewat IntelliJ IDEA
`File > Open` pilih `pom.xml` > *Open as Project*, lalu jalankan `RentwearApplication`.

### Yang akan terlihat sekarang
Halaman tampil memakai **data tiruan** (`dev/DataTiruan.java`) supaya tampilan bisa dilihat sebelum backend jadi.
Untuk melihat halaman yang butuh login, buka:
- http://localhost:8080/dev/masuk/Pelanggan  (halaman pelanggan)
- http://localhost:8080/dev/masuk/Admin  (halaman admin)

Tombol simpan/kirim di form belum bekerja dan menampilkan pesan "Belum diimplementasikan".
Kolom kata sandi sudah punya tombol ikon mata untuk melihat/menyembunyikan sandi.
Hapus `DevController` dan `DataTiruan` setelah login dan data asli selesai.

---------------------------------------------------------------------------
## 2b. Kerja bersama lewat GitHub (step by step)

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
Lalu ikuti bagian 2 (siapkan MySQL dan jalankan aplikasi).

### Alur kerja harian (tiap orang, satu branch per paket)
1. Ambil kode terbaru: `git checkout main` lalu `git pull origin main`.
2. Buat branch paketmu (sekali): `git checkout -b paket-1-akun`
   (contoh nama lain: `paket-2-produk`, `paket-3-ukuran-katalog`, `paket-4-ketersediaan`, `paket-5-penyewaan`, `paket-6-pembayaran`).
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
- Edit hanya berkas paketmu (lihat bagian 4). Perlu mengubah berkas paket lain, kabari pemiliknya dulu.
- Jangan ubah signature method milik paket lain (kontrak, bagian 4).
- Jangan commit sandi MySQL pribadi di `application.properties`.
- Bila muncul `CONFLICT` saat `git pull`, buka berkas yang bertanda `<<<<<<<`, pilih isi yang benar, hapus tandanya, lalu `git add .` dan `git commit`. Bila ragu, tanya sebelum memilih.
- Jangan `git push --force`.

---------------------------------------------------------------------------
## 3. Struktur folder dan arsitektur (MVC dengan JSP)

Seperti TP13/TP15: **Model - View (JSP) - Controller**. Controller memakai Spring MVC (`@Controller`), view memakai JSP + JSTL.

```
rentwear-starter
├─ pom.xml                          (packaging war: wajib agar JSP jalan)
├─ README.md
└─ src/main
   ├─ java/rentwear
   │  ├─ RentwearApplication.java   (titik masuk, jangan diubah)
   │  ├─ config/LocaleIndonesia.java (format Rp150.000)
   │  ├─ dev/DataTiruan.java        (data tiruan sementara, HAPUS nanti)
   │  ├─ exception/                 (BisnisException dkk + PenangananError -> galat.jsp)
   │  ├─ model/                     (entity & logika OOP   -> DIISI TIAP ANGGOTA)
   │  ├─ repository/                (akses database       -> DIISI)
   │  ├─ service/                   (logika layanan       -> DIISI)
   │  └─ controller/                (routing sudah ada, isinya TODO -> DIISI)
   ├─ webapp/WEB-INF/views          (JSP = View, SUDAH JADI)
   │  ├─ layout/header.jsp, footer.jsp
   │  ├─ katalog.jsp, produk-detail.jsp, login.jsp, daftar.jsp, profil.jsp, ukuran.jsp
   │  ├─ riwayat.jsp, struk.jsp, galat.jsp
   │  └─ admin/dashboard.jsp, produk.jsp, kalender.jsp, transaksi.jsp
   └─ resources
      ├─ application.properties
      └─ static/                    (style.css, site.js, img/)
```

Alur: browser -> `Controller` (@GetMapping/@PostMapping) -> panggil `service/model` -> `model.addAttribute("x", data)` -> return nama JSP -> JSP menampilkan dengan EL `${x}` dan JSTL.
JSP memakai EL, jadi data tiruan (Map) bisa diganti objek model tanpa mengubah JSP (`${p.nama}` jalan untuk Map maupun getter `getNama()`).

### Halaman dan route per paket
Nama penanggung jawab (PJ) sengaja dikosongkan; isi di komentar `PJ:` tiap berkas setelah kelompok sepakat.

| Paket | Controller | Route | JSP |
|---|---|---|---|
| 1 Akun | `AuthController` | `/login`, `/daftar`, `/keluar`, `/profil`, `/ukuran` | login, daftar, profil, ukuran |
| 2 Produk | `AdminProdukController` | `/admin/produk` (+ simpan, hapus) | admin/produk |
| 3 Ukuran & Katalog | `KatalogController` (route `/`) | `/` | katalog (cari, filter, urut, "sesuai ukuran saya") |
| 4 Ketersediaan | `KatalogController` (route detail), `AdminStokController` | `/produk/{id}`, `/admin/kalender/{id}` | produk-detail (stok & rekomendasi ukuran), admin/kalender |
| 5 Penyewaan | `SewaController`, `AdminSewaController` | `/sewa`, `/riwayat`, `/admin` (serahkan, kembali) | riwayat, admin/dashboard |
| 6 Pembayaran | `PembayaranController`, `AdminTransaksiController` | `/sewa/{id}/bayar`, `/transaksi/{id}/struk`, `/admin/transaksi` | struk, bagian bayar di riwayat, admin/transaksi |

Tiap controller berisi komentar `PJ:` dan `TODO:`. Satu JSP boleh disentuh beberapa orang (mis. `riwayat.jsp`
dipegang Paket 5, tetapi bagian bayarnya milik Paket 6); sepakati sebelum mengubah bagian orang lain.

---------------------------------------------------------------------------
## 4. Pembagian 26 class untuk 6 paket (beban diseimbangkan)

Beban dihitung dari class **dan** logika/halaman yang menyertainya, bukan sekadar jumlah class.
Skor beban: 1 = ringan, 3 = berat (perkiraan kasar).

| Paket | Modul / FR | Class | Pekerjaan tambahan | Beban |
|---|---|---|---|---|
| 1 Akun | FR-01, 02, 08 | `Pengguna`, `Pelanggan`, `Admin`, `UkuranPelanggan` (4) | `AuthService`, `AuthController`, `PenggunaRepository`, hash sandi, session, 4 halaman, method penghubung Pelanggan/Admin | 2.5 |
| 2 Produk | FR-03, 04 | `Produk`, `Gaun`, `Jas`, `PakaianAdat`, `Aksesoris` (5) | `ProdukRepository`, CRUD admin (pilih subkelas per jenis), polymorphism tarif | 2 |
| 3 Ukuran & Katalog | FR-05, 09 | `PanduanUkuran`, `PanduanUkuranGaun`, `PanduanUkuranJas`, `PanduanUkuranAdat`, `Katalog` (5) | `KatalogController` (route `/`), cari/filter/urut, filter "sesuai ukuran saya" | 2.5 |
| 4 Ketersediaan | FR-06, 07 | `StokProduk`, `JadwalSewa`, `ManajerKetersediaan` (3) | `AdminStokController`, route `/produk/{id}`, kalender, logika tumpang tindih tanggal (fitur unggulan #1) | 2.5 |
| 5 Penyewaan | FR-10, 11, 14 | `Penyewaan`, `ItemSewa`, `StatusSewa`, `DataPengembalian` (4) | `SewaService`, 2 controller, `PenyewaanRepository`, urutan status, denda | 3 |
| 6 Pembayaran | FR-12, 13 | `Transaksi`, `StatusBayar`, `Pembayaran`, `DompetDigital`, `TransferBank` (5) | `TransaksiRepository`, 2 controller, struk, verifikasi mengubah status sewa | 2.5 |


Perubahan dari pembagian di proposal (Tabel 3.9: 3-6-3-5-4-5):
- `UkuranPelanggan` pindah ke Paket 1 (composition milik `Pelanggan`, satu halaman dengan profil).
- `Katalog` pindah ke Paket 3: `filterSesuaiUkuran()` memanggil `PanduanUkuran.cocok()`, jadi ukuran dan katalog dikerjakan satu orang.
Bila ingin memakai pembagian proposal apa adanya, laporan tidak perlu diubah.

### Titik temu antar paket (kontrak, proposal 3.4.1)
- `Penyewaan` (5) memanggil `ManajerKetersediaan.cekKetersediaan()` dan `reservasi()` (4).
- `ItemSewa.hitungSubtotal()` (5) memanggil `Produk.hitungHargaSewa()` (2).
- `Katalog.filterSesuaiUkuran()` (3) memanggil `PanduanUkuran.cocok()` (3, satu paket).
- `Produk.getPanduanUkuran()` (2) mengembalikan subkelas `PanduanUkuran` (3).
- `Transaksi.verifikasi()` (6) mengubah status `Penyewaan` lewat `StatusSewa` (5).
- Semua halaman memakai `Pengguna.getPeran()` (1) untuk hak akses.

Selama menunggu kelas paket lain selesai, uji kelasmu dengan data tiruan (dummy).
**Jangan mengubah signature method milik paket lain tanpa persetujuan.**

---------------------------------------------------------------------------
## 5. Cek silang dengan laporan

Fitur yang ada di starter tetapi **tidak ada di laporan** sudah dihapus:
- Kartu ringkasan di dasbor admin (menunggu verifikasi, terlambat, pendapatan, jumlah produk).
- Peringatan batas kembali / sisa hari / terlambat di riwayat pelanggan (laporan hanya menyebut pengingat jatuh tempo sebagai saran pengembangan, Bab 4.2).
- Aksi "Pulihkan" stok (laporan hanya punya `tambahStok()`, `kurangiStok()`, `tandaiRusak()`).

Fitur laporan yang sudah punya halaman: FR-01 s.d. FR-14.
Catatan: `admin/produk.jsp` belum punya tombol **Ubah** (FR-03 menyebut tambah, ubah, hapus); tambahkan saat mengerjakan Paket 2.

**Beda signature dari diagram** (sengaja, karena butuh dependensi saat memakai Spring):
- `Pelanggan.registrasi()` bersifat static dan mengembalikan `Pelanggan` (diagram: boolean).
- `lihatKatalog(Katalog)`, `pesanSewa(ManajerKetersediaan, ...)`, `batalkanSewa(Penyewaan)` menerima parameter tambahan.
- `Admin.tambahProduk/ubahProduk/hapusProduk` menerima `Katalog`; `catatPengembalian(d, tglKembali, kondisi)`.
- `Penyewaan.tambahItem(manajer, ...)`, `ManajerKetersediaan.reservasi/lepaskanJadwal` menerima `idSewa`, `Transaksi.verifikasi(setuju, admin)`.
- `Katalog` memakai `ProdukRepository` (bukan atribut `daftarProduk`) dan method filter menerima daftar `sumber`.

**Perlu keputusan kelompok:**
- `BayarDiTempat` hanya muncul di satu baris Tabel 2.4 halaman 14, tidak ada di class diagram maupun hitungan 26 class. Tidak diimplementasikan; hapus barisnya dari laporan.
