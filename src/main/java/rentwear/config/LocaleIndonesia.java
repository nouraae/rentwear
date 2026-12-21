package rentwear.config;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;

import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

/**
 * Memaksa locale Indonesia untuk semua request, supaya JSTL (fmt:formatNumber) menampilkan
 * Rp150.000 (titik sebagai pemisah ribuan) di browser mana pun.
 */
@Component
public class LocaleIndonesia implements Filter {
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        chain.doFilter(new HttpServletRequestWrapper((HttpServletRequest) req) {
            @Override
            public Locale getLocale() {
                return ID;
            }

            @Override
            public Enumeration<Locale> getLocales() {
                return Collections.enumeration(Collections.singletonList(ID));
            }
        }, res);
    }
}
