package rentwear;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Titik masuk: menyalakan Spring Boot (Tomcat tertanam) di http://localhost:8080.
 * Dijalankan dengan: mvn   (atau tombol Run pada main() ini). Jangan diubah.
 * Extends SpringBootServletInitializer supaya .war hasil "mvn package" juga bisa di-deploy ke Tomcat 10 biasa.
 */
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
