package rentwear.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/**
 * Menangkap galat bisnis dari controller mana pun lalu menampilkannya di galat.jsp.
 * Di controller cukup: throw new BisnisException("Stok tidak cukup");
 * Galat teknis (bug) tidak ditangkap di sini, biarkan tampil apa adanya.
 */
@ControllerAdvice
public class PenangananError {

    @ExceptionHandler({ BisnisException.class, IllegalArgumentException.class, IllegalStateException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView bisnis(RuntimeException e) {
        ModelAndView mv = new ModelAndView("galat");
        mv.addObject("pesanGalat", String.valueOf(e.getMessage()));
        return mv;
    }
}
