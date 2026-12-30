package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: class Aksesoris extends Produk
 *
 * ATRIBUT (sesuai class diagram):
 *   - jenisAksesoris: String
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + hitungHargaSewa(hari): double   -> hargaDasar x hari
 *   + ambilDetail(): String
 *   + getPanduanUkuran(): PanduanUkuran   -> return null (all size)
 *   + isAllSize(): boolean   -> override menjadi true
 *
 * CATATAN:
 *   - Karena all size, pemeriksaan ukuran dilewati di halaman pemesanan dan filter "sesuai ukuran saya".
 */
 
package rentwear.model;

public class Aksesoris extends Produk {

    private String jenisAksesoris;

    public Aksesoris(int id, String nama, String kategori,
                     String warna, double hargaDasar,
                     String jenisAksesoris) {

        super(id, nama, kategori, warna, hargaDasar);
        this.jenisAksesoris = jenisAksesoris;
    }

    @Override
    public double hitungHargaSewa(int hari) {
        if (hari <= 0) {
            throw new IllegalArgumentException(
                "Lama sewa harus lebih dari 0 hari."
            );
        }

        return hargaDasar * hari;
    }

    @Override
    public String ambilDetail() {
        return "Jenis aksesoris: " + jenisAksesoris;
    }

    @Override
    public PanduanUkuran getPanduanUkuran() {
        return null;
    }

    @Override
    public boolean isAllSize() {
        return true;
    }

    public String getJenisAksesoris() {
        return jenisAksesoris;
    }
}
