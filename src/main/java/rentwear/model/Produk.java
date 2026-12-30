package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: abstract class Produk
 *
 * ATRIBUT (sesuai class diagram):
 *   # idProduk: int
 *   # nama: String
 *   # kategori: String
 *   # warna: String
 *   # hargaDasar: double
 *   # daftarUkuran: List<String>
 *   # daftarStok: List<StokProduk>   (composition 1 : 1..*)
 *   # daftarJadwal: List<JadwalSewa>   (composition 1 : 0..*)   (semua PROTECTED agar bisa dipakai subkelas)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + cariStok(ukuran: String): StokProduk
 *   + isAllSize(): boolean   -> bawaan false, di-override Aksesoris
 *   + hitungHargaSewa(hari: int): double   -> ABSTRAK
 *   + ambilDetail(): String   -> ABSTRAK
 *   + getPanduanUkuran(): PanduanUkuran   -> ABSTRAK
 *   + getter publik
 *
 * CATATAN:
 *   - OOP: Abstraction + Inheritance + Polymorphism. Tidak ada pakaian "umum": tiap jenis punya tarif, detail, dan panduan ukuran sendiri.
 *   - Gaun/Jas/PakaianAdat/Aksesoris tersimpan satu tabel `produk` (kolom jenis membedakan); baca/tulis lewat JDBC.
 *   - Dipanggil ItemSewa.hitungSubtotal() (modul Penyewaan) lewat hitungHargaSewa() -> jangan ubah signature tanpa kabar.
 */

public abstract class Produk {

    protected int idProduk;
    protected String nama;
    protected String kategori;
    protected String warna;
    protected double hargaDasar;

    // Atribut tambahan untuk kebutuhan database
    protected String jenis;
    protected String gambar;

    public Produk(int idProduk, String nama,
                  String kategori, String warna,
                  double hargaDasar) {

        this.idProduk = idProduk;
        this.nama = nama;
        this.kategori = kategori;
        this.warna = warna;
        this.hargaDasar = hargaDasar;
    }

    public abstract double hitungHargaSewa(int hari);

    public abstract String ambilDetail();

    public abstract PanduanUkuran getPanduanUkuran();

    public boolean isAllSize() {
        return false;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getWarna() {
        return warna;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public String getJenis() {
        return jenis;
    }

    public String getGambar() {
        return gambar;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public void setWarna(String warna) {
        this.warna = warna;
    }

    public void setHargaDasar(double hargaDasar) {
        this.hargaDasar = hargaDasar;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public void setGambar(String gambar) {
        this.gambar = gambar;
    }
}