package backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. Only starts the Spring application.
 */
@SpringBootApplication
public class AimsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AimsApplication.class, args);
    }
}
