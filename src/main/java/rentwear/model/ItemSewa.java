package rentwear.model;

import rentwear.exception.BisnisException;

/**
 * PJ: Neila (FR-10)
 * Satu baris pesanan: produk, ukuran, dan jumlah. Bagian dari Penyewaan (composition).
 */
public class ItemSewa {
    private int idItem;
    private int idSewa;
    private final Produk produk;
    private final String ukuran;
    private final int jumlah;
    private final double hargaSewaHarian;   // tarif per hari untuk satu unit saat pesanan dibuat

    /** Item baru: tarif harian disalin dari harga produk sekarang. */
    public ItemSewa(Produk produk, String ukuran, int jumlah) {
        if (produk == null) {
            throw new BisnisException("Produk tidak ditemukan.");
        }
        if (ukuran == null || ukuran.isBlank()) {
            throw new BisnisException("Pilih ukuran terlebih dahulu.");
        }
        if (jumlah < 1) {
            throw new BisnisException("Jumlah minimal 1.");
        }
        this.produk = produk;
        this.ukuran = ukuran.trim();
        this.jumlah = jumlah;
        this.hargaSewaHarian = produk.getHargaDasar();
    }

    /** Item dari database: memakai tarif yang tersimpan, bukan harga produk terbaru. */
    ItemSewa(int idItem, int idSewa, Produk produk, String ukuran, int jumlah, double hargaSewaHarian) {
        this.idItem = idItem;
        this.idSewa = idSewa;
        this.produk = produk;
        this.ukuran = ukuran;
        this.jumlah = jumlah;
        this.hargaSewaHarian = hargaSewaHarian;
        // Objek produk ini hanya dipakai oleh item ini. Harganya dikembalikan ke harga saat
        // pesanan dibuat supaya total pesanan lama tidak berubah ketika admin mengubah harga.
        produk.hargaDasar = hargaSewaHarian;
    }

    /** Polimorfisme: rumus harga mengikuti jenis produk (Gaun, Jas, PakaianAdat, Aksesoris). */
    public double hitungSubtotal(int hari) {
        return produk.hitungHargaSewa(hari) * jumlah;
    }

    /** Diisi Penyewaan setelah pesanan tersimpan di database. */
    void setIdSewa(int idSewa) {
        this.idSewa = idSewa;
    }

    public int getIdItem() {
        return idItem;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public Produk getProduk() {
        return produk;
    }

    public String getUkuran() {
        return ukuran;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaSewaHarian() {
        return hargaSewaHarian;
    }
}
