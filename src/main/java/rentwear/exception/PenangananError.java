package rentwear.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/** Menampilkan galat bisnis sebagai halaman (galat.jsp) alih-alih JSON. */
@ControllerAdvice
public class PenangananError {

    @ExceptionHandler(AksesDitolakException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ModelAndView akses(AksesDitolakException e) {
        return halaman(e);
    }

    @ExceptionHandler(TidakDitemukanException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView tidakAda(TidakDitemukanException e) {
        return halaman(e);
    }

    @ExceptionHandler({ BisnisException.class, IllegalArgumentException.class, IllegalStateException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView bisnis(RuntimeException e) {
        return halaman(e);
    }

    private ModelAndView halaman(RuntimeException e) {
        ModelAndView mv = new ModelAndView("galat");
        mv.addObject("pesanGalat", String.valueOf(e.getMessage()));
        return mv;
    }
}
