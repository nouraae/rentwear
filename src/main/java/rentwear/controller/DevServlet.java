package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * SEMENTARA: masuk tanpa kata sandi supaya halaman Pelanggan/Admin bisa dilihat selama login asli belum jadi.
 * Buka /dev/masuk?peran=Pelanggan atau /dev/masuk?peran=Admin.
 * HAPUS file ini setelah login asli (Paket 1) selesai.
 */
@WebServlet("/dev/masuk")
public class DevServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String peran = req.getParameter("peran");
        if ("Admin".equals(peran) || "Pelanggan".equals(peran)) {
            req.getSession().setAttribute("peran", peran);
            req.getSession().setAttribute("idPengguna", 0);
            req.getSession().setAttribute("nama", "Admin".equals(peran) ? "Admin (tiruan)" : "Sari (tiruan)");
        }
        alihkan(req, resp, "Admin".equals(peran) ? "/admin" : "/");
    }
}
