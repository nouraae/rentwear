package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * SEMENTARA: masuk tanpa kata sandi supaya halaman Pelanggan/Admin bisa dilihat selama login asli belum jadi.
 * Buka /dev/masuk?peran=Pelanggan atau /dev/masuk?peran=Admin.
 * HAPUS file ini setelah login asli (Paket 1) selesai.
 */
@Controller
public class DevController extends BaseController {

    @GetMapping("/dev/masuk")
    public String masuk(HttpServletRequest req) {
        String peran = req.getParameter("peran");
        if ("Admin".equals(peran) || "Pelanggan".equals(peran)) {
            req.getSession().setAttribute("peran", peran);
            req.getSession().setAttribute("idPengguna", 0);
            req.getSession().setAttribute("nama", "Admin".equals(peran) ? "Admin (tiruan)" : "Sari (tiruan)");
        }
        return alihkan("Admin".equals(peran) ? "/admin" : "/");
    }
}
