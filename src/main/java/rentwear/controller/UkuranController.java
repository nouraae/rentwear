package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * PJ: (FR-08, FR-09)
 * Halaman: ukuran.jsp (form ukuran badan pelanggan).
 * TODO: UkuranPelanggan.perbarui(...) lewat Pelanggan; tampilkan ukuran yang sudah tersimpan di form.
 */
@Controller
public class UkuranController extends BaseController {

    @GetMapping("/ukuran")
    public String form(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        return tampil(req, "ukuran");
    }

    @PostMapping("/ukuran")
    public String simpan(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        // TODO: parameter tinggi, dada, pinggang, pinggul -> UkuranPelanggan.perbarui(...) (memanggil validasi() private).
        belumJadi(req);
        return alihkan("/ukuran");
    }
}
