package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpSession;

/**
 * SEMENTARA: masuk tanpa kata sandi supaya halaman Pelanggan/Admin bisa dilihat selama AuthService belum jadi.
 * Buka /dev/masuk/Pelanggan atau /dev/masuk/Admin.
 * HAPUS file ini setelah login asli (modul Akun) selesai.
 */
@Controller
public class DevController {

    @GetMapping("/dev/masuk/{peran}")
    public String masuk(@PathVariable String peran, HttpSession session) {
        if ("Admin".equals(peran) || "Pelanggan".equals(peran)) {
            session.setAttribute("peran", peran);
            session.setAttribute("nama", "Admin".equals(peran) ? "Admin (tiruan)" : "Sari (tiruan)");
        }
        return "redirect:" + ("Admin".equals(peran) ? "/admin" : "/");
    }
}
