package rentwear.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rentwear.exception.BisnisException;

/** Uji Paket 4 (Ukuran): UkuranPelanggan dan PanduanUkuran. Tidak memakai database. */
class PanduanUkuranTest {

    private static UkuranPelanggan ukuran(double tinggi, double dada, double pinggang, double pinggul) {
        return new UkuranPelanggan(tinggi, dada, pinggang, pinggul);
    }

    // ---------- UkuranPelanggan ----------

    @Test
    void ukuranWajarDisimpanDiAtribut() {
        UkuranPelanggan u = ukuran(160, 86, 68, 92);
        assertEquals(160, u.getTinggiBadan());
        assertEquals(86, u.getLingkarDada());
        assertEquals(68, u.getLingkarPinggang());
        assertEquals(92, u.getLingkarPinggul());
    }

    @Test
    void ukuranTidakWajarDitolakDanNilaiLamaTetap() {
        UkuranPelanggan u = ukuran(160, 86, 68, 92);
        assertThrows(BisnisException.class, () -> u.perbarui(300, 86, 68, 92));   // tinggi di luar rentang
        assertThrows(BisnisException.class, () -> u.perbarui(160, 10, 68, 92));   // dada terlalu kecil
        assertThrows(BisnisException.class, () -> u.perbarui(160, Double.NaN, 68, 92));
        assertEquals(160, u.getTinggiBadan());
        assertEquals(86, u.getLingkarDada());
    }

    // ---------- tentukanUkuran (polimorfisme) ----------

    @Test
    void gaunMengambilLabelTerbesar() {
        // dada M (86), pinggang M (68), pinggul L (96) -> L
        assertEquals("L", new PanduanUkuranGaun().tentukanUkuran(ukuran(160, 86, 68, 96)));
        // semua di rentang S
        assertEquals("S", new PanduanUkuranGaun().tentukanUkuran(ukuran(160, 82, 64, 88)));
    }

    @Test
    void jasMemakaiDadaSajaDanTinggiJadiCatatan() {
        assertEquals("M", new PanduanUkuranJas().tentukanUkuran(ukuran(170, 86, 68, 92)));
        assertEquals("M", new PanduanUkuranJas().tentukanUkuran(ukuran(185, 86, 68, 92)));   // tinggi tidak mengubah ukuran
        assertEquals("XL", new PanduanUkuranJas().tentukanUkuran(ukuran(190, 96, 80, 100)));

        PanduanUkuranJas jas = new PanduanUkuranJas();
        assertNull(jas.catatanTinggi(ukuran(170, 86, 68, 92)));
        assertNotNull(jas.catatanTinggi(ukuran(185, 86, 68, 92)));
        assertNotNull(jas.catatanTinggi(ukuran(155, 86, 68, 92)));
    }

    @Test
    void adatMemakaiDadaDanPinggangSajaTanpaPinggul() {
        // pinggul sangat besar tidak memengaruhi pakaian adat
        assertEquals("M", new PanduanUkuranAdat().tentukanUkuran(ukuran(160, 86, 68, 104)));
    }

    @Test
    void nilaiDiLuarTabelDibulatkanKeUjung() {
        assertEquals("S", new PanduanUkuranGaun().tentukanUkuran(ukuran(150, 70, 55, 75)));
        assertEquals("XL", new PanduanUkuranGaun().tentukanUkuran(ukuran(170, 120, 100, 130)));
    }

    // ---------- bandingkanUkuran / cocok ----------

    @Test
    void ukuranTepatDianggapPas() {
        PanduanUkuran g = new PanduanUkuranGaun();
        UkuranPelanggan u = ukuran(160, 86, 68, 92);
        assertEquals("pas", g.bandingkanUkuran(u, "M"));
        assertTrue(g.cocok(u, "M"));
    }

    @Test
    void terlaluKecilDanTerlaluBesar() {
        PanduanUkuran g = new PanduanUkuranGaun();
        UkuranPelanggan u = ukuran(160, 90, 73, 96);   // ukuran L, jauh dari S dan XL
        assertEquals("terlalu kecil", g.bandingkanUkuran(u, "S"));
        assertEquals("terlalu besar", g.bandingkanUkuran(u, "XL"));
        assertFalse(g.cocok(u, "S"));
    }

    @Test
    void perbatasanDuaUkuranBolehMemilihKeduanya() {
        PanduanUkuran g = new PanduanUkuranGaun();     // toleransi 2 cm
        UkuranPelanggan u = ukuran(160, 85, 67, 91);   // tepat awal M, dekat S
        assertTrue(g.cocok(u, "S"));
        assertTrue(g.cocok(u, "M"));
        assertFalse(g.cocok(u, "L"));
    }

    @Test
    void toleransiNolMembuatPerbatasanKetat() {
        PanduanUkuran g = new PanduanUkuranGaun(0);
        UkuranPelanggan u = ukuran(160, 85, 67, 91);
        assertFalse(g.cocok(u, "S"));
        assertTrue(g.cocok(u, "M"));
    }

    @Test
    void allSizeDanLabelTakDikenalSelaluPas() {
        PanduanUkuran g = new PanduanUkuranGaun();
        UkuranPelanggan u = ukuran(160, 86, 68, 92);
        assertEquals("pas", g.bandingkanUkuran(u, "All Size"));
        assertEquals("pas", g.bandingkanUkuran(u, null));
    }

    @Test
    void labelTidakPeduliHurufBesarKecil() {
        assertTrue(new PanduanUkuranGaun().cocok(ukuran(160, 86, 68, 92), " m "));
    }

    @Test
    void ukuranBelumDiisiMenimbulkanGalat() {
        assertThrows(IllegalArgumentException.class, () -> new PanduanUkuranGaun().tentukanUkuran(null));
        assertThrows(IllegalArgumentException.class, () -> new PanduanUkuranJas().cocok(null, "M"));
    }

    // ---------- pabrik ----------

    @Test
    void untukJenisMemilihSubkelasYangBenar() {
        assertTrue(PanduanUkuran.untukJenis("GAUN") instanceof PanduanUkuranGaun);
        assertTrue(PanduanUkuran.untukJenis("jas") instanceof PanduanUkuranJas);
        assertTrue(PanduanUkuran.untukJenis("ADAT") instanceof PanduanUkuranAdat);
        assertNull(PanduanUkuran.untukJenis("AKSESORIS"));
        assertNull(PanduanUkuran.untukJenis(null));
    }

    @Test
    void catatanDiLuarTabel() {
        PanduanUkuran g = new PanduanUkuranGaun();
        assertNull(g.catatanDiLuarTabel(ukuran(165, 86, 68, 92)));
        assertNotNull(g.catatanDiLuarTabel(ukuran(161, 70, 65, 88)));   // dada di bawah S
        assertNotNull(g.catatanDiLuarTabel(ukuran(175, 110, 90, 110))); // di atas XL
    }
}
