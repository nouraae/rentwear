package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.dev.DataTiruan;

/**
 * PJ: (FR-10, FR-11)
 * Halaman: riwayat.jsp (daftar sewa + stepper status). Form pesan ada di produk-detail.jsp.
 *   POST /sewa         pesan (parameter produkId, ukuran, jumlah, mulai, selesai, lanjut)
 *   GET  /riwayat      riwayat sewa pelanggan
 *   POST /sewa/batal   batalkan (parameter id)
 * TODO: Penyewaan.tambahItem() memanggil ManajerKetersediaan.cekKetersediaan();
 *       riwayat -> Pelanggan.lihatRiwayatSewa(); batal -> Penyewaan.batalkan().
 */
@Controller
public class SewaController extends BaseController {

    @GetMapping("/riwayat")
    public String riwayat(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        // TODO: ganti DataTiruan.riwayat() dengan Pelanggan.lihatRiwayatSewa().
        req.setAttribute("daftar", DataTiruan.riwayat());
        return tampil(req, "riwayat");
    }

    @PostMapping("/sewa")
    public String pesan(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        // TODO: buat Penyewaan, tambahItem, simpan, reservasi jadwal.
        // FR-09: bila ukuran tidak cocok (PanduanUkuran.bandingkanUkuran()) dan parameter "lanjut" kosong,
        //        peringatan(req, "...") lalu kembali ke detail; bila lanjut == "true" tetap diproses (pilihan akhir di pelanggan).
        belumJadi(req);
        return alihkan("/produk?id=" + req.getParameter("produkId"));
    }

    @PostMapping("/sewa/batal")
    public String batal(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        // TODO: Pelanggan.batalkanSewa(id) -> lepaskan jadwal.
        belumJadi(req);
        return alihkan("/riwayat");
    }
}
