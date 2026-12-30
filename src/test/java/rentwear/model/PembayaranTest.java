package rentwear.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import rentwear.exception.BisnisException;

/** Uji Paket 6 (Pembayaran). Penyewaan ditiru dengan Mockito, tanpa database. */
class PembayaranTest {
    private static final double TOTAL = 270000;

    private static Penyewaan sewa(String status) {
        Penyewaan s = mock(Penyewaan.class);
        when(s.getIdSewa()).thenReturn(7);
        when(s.getNamaPelanggan()).thenReturn("Sari");
        when(s.getStatus()).thenReturn(status);
        when(s.hitungTotal()).thenReturn(TOTAL);
        return s;
    }

    private static Pembayaran dompet(String penyedia, String telepon) {
        return new DompetDigital(TOTAL, penyedia, telepon);
    }

    private static TransferBank transfer(String bank, String rekening) {
        return new TransferBank(TOTAL, bank, rekening);
    }

    // ---------- StatusBayar ----------

    @Test
    void statusBayarBerjalanBerurutan() {
        StatusBayar s = new StatusBayar();
        assertEquals("Belum bayar", s.tampilkanStatus());
        assertFalse(s.ubahStatus(StatusBayar.LUNAS));   // tidak boleh melompat
        assertTrue(s.ubahStatus(StatusBayar.MENUNGGU_VERIFIKASI));
        assertNull(s.getTglVerifikasi());
        assertTrue(s.ubahStatus(StatusBayar.LUNAS));
        assertTrue(s.isLunas());
        assertNotNull(s.getTglVerifikasi());
        assertFalse(s.ubahStatus(StatusBayar.DITOLAK));   // sudah final
        assertFalse(s.ubahStatus(null));
    }

    @Test
    void pembayaranDitolakBolehDikirimUlang() {
        StatusBayar s = new StatusBayar(StatusBayar.DITOLAK);
        assertFalse(s.ubahStatus(StatusBayar.LUNAS));
        assertTrue(s.ubahStatus(StatusBayar.MENUNGGU_VERIFIKASI));
    }

    @Test
    void statusTidakDikenalDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new StatusBayar("ENTAH"));
    }

    // ---------- Metode pembayaran ----------

    @Test
    void dompetDigitalMemeriksaPenyediaDanTelepon() {
        assertTrue(dompet("GoPay", "0812-3456-7890").bayar());
        assertTrue(dompet("DANA", "+6281234567890").bayar());
        assertFalse(dompet("PayPal", "081234567890").bayar());
        assertFalse(dompet("OVO", "12345").bayar());
        assertFalse(dompet("OVO", null).bayar());
        assertEquals("Dompet Digital", dompet("OVO", "").getMetodeBayar());
    }

    @Test
    void transferBankButuhBukti() {
        TransferBank t = transfer("BCA", "1234567890");
        assertFalse(t.bayar());
        t.unggahBukti("bukti.png");
        assertTrue(t.bayar());
        assertEquals("Transfer Bank", t.getMetodeBayar());
        assertEquals(TOTAL, t.getNominal());
    }

    @Test
    void transferBankMenolakDataTidakLengkap() {
        TransferBank tanpaBank = transfer(" ", "1234567890");
        tanpaBank.unggahBukti("bukti.png");
        assertFalse(tanpaBank.bayar());

        TransferBank rekeningSalah = transfer("BNI", "abc");
        rekeningSalah.unggahBukti("bukti.png");
        assertFalse(rekeningSalah.bayar());
    }

    // ---------- Transaksi ----------

    @Test
    void prosesPembayaranMenungguVerifikasi() {
        Transaksi t = new Transaksi(sewa(StatusSewa.MENUNGGU_PEMBAYARAN), dompet("GoPay", "081234567890"));
        assertEquals(TOTAL, t.getTotalBayar());
        assertTrue(t.prosesPembayaran());
        assertEquals(StatusBayar.MENUNGGU_VERIFIKASI, t.getStatus());
        assertFalse(t.prosesPembayaran());   // tidak bisa membayar dua kali
        assertThrows(BisnisException.class, () -> t.gantiPembayaran(dompet("OVO", "081234567890")));
    }

    @Test
    void pembayaranGagalTidakMengubahStatus() {
        Transaksi t = new Transaksi(sewa(StatusSewa.MENUNGGU_PEMBAYARAN), transfer("BCA", "1234567890"));
        assertFalse(t.prosesPembayaran());
        assertEquals(StatusBayar.BELUM_BAYAR, t.getStatus());
        assertThrows(BisnisException.class, t::simpan);
        assertThrows(BisnisException.class, () -> t.verifikasi(true));   // belum dibayar
    }

    @Test
    void hanyaPesananMenungguPembayaranYangBisaDibayar() {
        Pembayaran p = dompet("GoPay", "081234567890");
        assertThrows(BisnisException.class, () -> new Transaksi(sewa(StatusSewa.DIPESAN), p));
        assertThrows(BisnisException.class, () -> new Transaksi(sewa(StatusSewa.DIBATALKAN), p));
    }

    @Test
    void strukMemuatDataTransaksi() {
        Transaksi t = new Transaksi(sewa(StatusSewa.MENUNGGU_PEMBAYARAN), dompet("GoPay", "081234567890"));
        t.prosesPembayaran();
        String struk = t.buatStruk();
        assertTrue(struk.contains("#7"));
        assertTrue(struk.contains("Sari"));
        assertTrue(struk.contains("Dompet Digital"));
        assertTrue(struk.contains("Rp270.000"));
        assertTrue(struk.contains("Menunggu verifikasi"));
    }
}
