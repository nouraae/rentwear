package rentwear;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/** Titik masuk. Extends SpringBootServletInitializer agar bisa di-deploy sebagai .war (JSP). */
@SpringBootApplication
public class RentwearApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(RentwearApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(RentwearApplication.class, args);
    }
}
