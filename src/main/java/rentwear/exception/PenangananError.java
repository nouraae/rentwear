package rentwear.exception;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletResponse;

/**
 * Menangkap galat dari servlet mana pun lalu menampilkannya di galat.jsp.
 * Di servlet cukup: throw new BisnisException("Stok tidak cukup");
 */
@WebFilter("/*")
public class PenangananError implements Filter {

    // Servlet 3.1 mewajibkan dua method ini (kosong saja)
    @Override
    public void init(FilterConfig config) { }

    @Override
    public void destroy() { }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        try {
            chain.doFilter(req, res);
        } catch (ServletException | RuntimeException e) {
            Throwable sebab = (e instanceof ServletException && e.getCause() != null) ? e.getCause() : e;
            if (!(sebab instanceof BisnisException || sebab instanceof IllegalArgumentException
                    || sebab instanceof IllegalStateException)) {
                throw e; // galat teknis (bug): biarkan tampil apa adanya
            }
            ((HttpServletResponse) res).setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("pesanGalat", String.valueOf(sebab.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/galat.jsp").forward(req, res);
        }
    }
}
