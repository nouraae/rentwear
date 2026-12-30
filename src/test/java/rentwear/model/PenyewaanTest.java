package rentwear.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import rentwear.exception.BisnisException;

/** Uji Paket 5 (Penyewaan). Produk dan ManajerKetersediaan ditiru dengan Mockito, tanpa database. */
class PenyewaanTest {
    private static final LocalDate MULAI = LocalDate.now().plusDays(10);

    /** Produk tiruan dengan tarif = harga x hari + biaya tambahan. */
    private static Produk produk(int id, double harga, double tambahan) {
        Produk p = mock(Produk.class);
        when(p.getIdProduk()).thenReturn(id);
        when(p.getHargaDasar()).thenReturn(harga);
        when(p.hitungHargaSewa(anyInt())).thenAnswer(i -> harga * i.<Integer>getArgument(0) + tambahan);
        return p;
    }

    /** Pesanan dengan stok tersedia sebanyak "stok" unit. */
    private static Penyewaan sewa(int hari, int stok) {
        ManajerKetersediaan m = mock(ManajerKetersediaan.class);
        when(m.cekKetersediaan(any(), any(), any(), any(), anyInt()))
            .thenAnswer(i -> i.<Integer>getArgument(4) <= stok);
        return new Penyewaan(MULAI, MULAI.plusDays(hari - 1), m);
    }

    // ---------- StatusSewa ----------

    @Test
    void statusBerjalanBerurutan() {
        StatusSewa s = new StatusSewa();
        assertEquals("Menunggu pembayaran", s.tampilkanStatus());
        assertFalse(s.ubahStatus(StatusSewa.SEDANG_DISEWA));   // tidak boleh melompat
        assertTrue(s.ubahStatus(StatusSewa.DIPESAN));
        assertFalse(s.ubahStatus(StatusSewa.MENUNGGU_PEMBAYARAN));   // tidak boleh mundur
        assertTrue(s.ubahStatus(StatusSewa.SEDANG_DISEWA));
        assertTrue(s.ubahStatus(StatusSewa.DIKEMBALIKAN));
        assertFalse(s.ubahStatus(StatusSewa.DIBATALKAN));
        assertFalse(s.ubahStatus(null));
    }

    @Test
    void hanyaBisaDibatalkanSebelumDisewa() {
        assertTrue(new StatusSewa(StatusSewa.MENUNGGU_PEMBAYARAN).isDapatDibatalkan());
        assertTrue(new StatusSewa(StatusSewa.DIPESAN).isDapatDibatalkan());
        assertFalse(new StatusSewa(StatusSewa.SEDANG_DISEWA).isDapatDibatalkan());
        assertFalse(new StatusSewa(StatusSewa.DIKEMBALIKAN).isDapatDibatalkan());
        assertFalse(new StatusSewa(StatusSewa.DIBATALKAN).isDapatDibatalkan());
        assertThrows(IllegalArgumentException.class, () -> new StatusSewa("NGAWUR"));
    }

    // ---------- Penyewaan ----------

    @Test
    void durasiMenghitungHariMulaiDanSelesai() {
        assertEquals(1, sewa(1, 1).hitungDurasi());
        assertEquals(3, sewa(3, 1).hitungDurasi());
    }

    @Test
    void tanggalTidakValidDitolak() {
        LocalDate hariIni = LocalDate.now();
        assertThrows(BisnisException.class, () -> new Penyewaan(hariIni.minusDays(1), hariIni));
        assertThrows(BisnisException.class, () -> new Penyewaan(hariIni.plusDays(2), hariIni));
        assertThrows(BisnisException.class, () -> new Penyewaan(null, hariIni));
    }

    @Test
    void totalMengikutiRumusTiapProduk() {
        Penyewaan s = sewa(2, 5);
        assertTrue(s.tambahItem(produk(1, 150000, 0), "M", 1));
        assertTrue(s.tambahItem(produk(2, 120000, 30000), "L", 2));
        assertEquals(300000 + 2 * 270000, s.hitungTotal());
    }

    @Test
    void itemDitolakBilaStokTidakCukup() {
        Penyewaan s = sewa(2, 3);
        Produk gaun = produk(1, 150000, 0);
        assertFalse(s.tambahItem(gaun, "M", 4));
        assertTrue(s.tambahItem(gaun, "M", 2));
        assertFalse(s.tambahItem(gaun, "M", 2));   // 2 + 2 melebihi stok 3
        assertTrue(s.tambahItem(gaun, "L", 2));    // ukuran lain dihitung terpisah
        assertEquals(2, s.getDaftarItem().size());
        assertThrows(BisnisException.class, () -> s.tambahItem(gaun, "M", 0));
        assertThrows(BisnisException.class, () -> s.tambahItem(gaun, " ", 1));
    }

    @Test
    void pembatalanHanyaSekali() {
        Penyewaan s = sewa(2, 3);
        assertTrue(s.batalkan());
        assertEquals(StatusSewa.DIBATALKAN, s.getStatus());
        assertFalse(s.batalkan());
    }

    // ---------- DataPengembalian ----------

    private static DataPengembalian kembali(int hariTelat, String kondisi) {
        Penyewaan s = sewa(2, 5);
        s.tambahItem(produk(1, 100000, 0), "M", 2);   // total 400.000, tarif harian 200.000
        DataPengembalian d = new DataPengembalian(s);
        d.prosesPengembalian(s.getTglSelesai().plusDays(hariTelat), kondisi);
        return d;
    }

    @Test
    void tepatWaktuDanBaikTanpaBiaya() {
        DataPengembalian d = kembali(0, DataPengembalian.BAIK);
        assertFalse(d.terlambat());
        assertEquals(0, d.hitungTotalBiaya());
        assertEquals(0, kembali(-1, DataPengembalian.BAIK).hitungDendaTelat());
    }

    @Test
    void telatDanRusakDihitungTerpisah() {
        DataPengembalian d = kembali(3, DataPengembalian.RUSAK_RINGAN);
        assertTrue(d.terlambat());
        assertEquals(600000, d.hitungDendaTelat());
        assertEquals(100000, d.hitungBiayaKerusakan());
        assertEquals(700000, d.hitungTotalBiaya());
        assertEquals(400000, kembali(0, DataPengembalian.RUSAK_BERAT).hitungTotalBiaya());
    }

    @Test
    void pengembalianTidakValidDitolak() {
        assertThrows(BisnisException.class, () -> kembali(0, "HILANG"));
        assertThrows(BisnisException.class, () -> kembali(-5, DataPengembalian.BAIK));
    }
}
