package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class Admin extends Pengguna
 *
 * ATRIBUT (sesuai class diagram):
 *   - levelAdmin: String
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + tambahProduk(produk: Produk): void
 *   + ubahProduk(produk: Produk): void
 *   + hapusProduk(idProduk: int): void
 *   + perbaruiStok(stok: StokProduk, jumlah: int): void
 *   + tandaiRusak(stok: StokProduk, jumlah: int): void
 *   + lihatKalender(produk: Produk): List<JadwalSewa>
 *   + verifikasiTransaksi(t: Transaksi, setuju: boolean): void
 *   + catatPengembalian(d: DataPengembalian): void
 *   + getPeran(): String   -> kembalikan "Admin"
 *
 * CATATAN:
 *   - Seperti Pelanggan: method penghubung ke Katalog, StokProduk, JadwalSewa, Transaksi, DataPengembalian.
 *   - Relasi: Admin -- Transaksi (1 : 0..*) dan Admin -- DataPengembalian (1 : 0..*).
 */
public class Admin {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
