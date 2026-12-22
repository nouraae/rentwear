package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.exception.BisnisException;
import rentwear.model.UkuranPelanggan;

/**
 * PJ: (FR-08, FR-09)
 * Halaman: ukuran.jsp (form ukuran badan pelanggan).
 * TODO: UkuranPelanggan.perbarui(...) lewat Pelanggan; tampilkan ukuran yang sudah tersimpan di form.
 */
@Controller
public class UkuranController extends BaseController {

    @GetMapping("/ukuran")
    public String form(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) {
            return alihkan("/login");
        }
        UkuranPelanggan ukuran = UkuranPelanggan.ambil(idPelanggan(req));
        req.setAttribute("ukuran", ukuran);
        return tampil(req, "ukuran");
    }

    @PostMapping("/ukuran")
    public String simpan(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) {
            return alihkan("/login");
        }

        int idPelanggan = idPelanggan(req);

        // Membaca ukuran tubuh dari form
        double tinggi = angka(req, "tinggi");
        double dada = angka(req, "dada");
        double pinggang = angka(req, "pinggang");
        double pinggul = angka(req, "pinggul");

        // Validasi dan simpan ukuran pelanggan
        UkuranPelanggan ukuran = new UkuranPelanggan(
            tinggi, dada, pinggang, pinggul
        );

        ukuran.simpan(idPelanggan);
        pesan(req, "Ukuran tersimpan.");
        return alihkan("/ukuran");
    }

    private static int idPelanggan(HttpServletRequest req) {
        return (Integer) req.getSession().getAttribute("idPengguna");
    }

    /**
     * Mengubah parameter form menjadi angka.
     * Mendukung penggunaan koma sebagai desimal.
     */
    private static double angka(HttpServletRequest req, String nama) {
        String teks = req.getParameter(nama);

        if (teks == null || teks.isBlank()) {
            throw new BisnisException("Ukuran wajib diisi.");
        }

        try {
            return Double.parseDouble(teks.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new BisnisException("Ukuran harus berupa angka (cm).");
        }
    }
}