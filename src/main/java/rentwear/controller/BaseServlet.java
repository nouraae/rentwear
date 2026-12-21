package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import rentwear.exception.BisnisException;

/**
 * Pembantu untuk semua servlet (sudah jadi, jangan diubah tanpa kabar ke kelompok).
 *   cek(req, "Admin")          -> true bila yang login berperan Admin (atribut session "peran")
 *   tampil(req, resp, "login") -> membuka /WEB-INF/views/login.jsp
 *   alihkan(req, resp, "/x")   -> redirect ke alamat /x (setelah POST)
 *   pesan / galat / peringatan -> pesan sekali tampil, dibaca JSP lewat request.getAttribute("pesan") / "galat" / "peringatan"
 *   id(req)                    -> parameter ?id= sebagai angka
 */
public abstract class BaseServlet extends HttpServlet {
    /** Pesan yang dikirim lewat session supaya selamat dari redirect, lalu dihapus setelah tampil. */
    private static final String[] PESAN = { "pesan", "galat", "peringatan" };

    protected static boolean cek(HttpServletRequest req, String peran) {
        HttpSession s = req.getSession(false);
        return s != null && peran.equals(s.getAttribute("peran"));
    }

    protected static void pesan(HttpServletRequest req, String teks) { req.getSession().setAttribute("pesan", teks); }

    protected static void galat(HttpServletRequest req, String teks) { req.getSession().setAttribute("galat", teks); }

    protected static void peringatan(HttpServletRequest req, String teks) { req.getSession().setAttribute("peringatan", teks); }

    /** Pesan awal untuk method yang masih TODO. */
    protected static void belumJadi(HttpServletRequest req) {
        galat(req, "Belum diimplementasikan: kerjakan method ini.");
    }

    protected static void tampil(HttpServletRequest req, HttpServletResponse resp, String halaman) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null) {
            for (String k : PESAN) {
                Object v = s.getAttribute(k);
                if (v != null) {
                    req.setAttribute(k, v);
                    s.removeAttribute(k);
                }
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/" + halaman + ".jsp").forward(req, resp);
    }

    protected static void alihkan(HttpServletRequest req, HttpServletResponse resp, String alamat) throws IOException {
        resp.sendRedirect(req.getContextPath() + alamat);
    }

    protected static int id(HttpServletRequest req) {
        try {
            return Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException e) {
            throw new BisnisException("Data tidak ditemukan.");
        }
    }
}
