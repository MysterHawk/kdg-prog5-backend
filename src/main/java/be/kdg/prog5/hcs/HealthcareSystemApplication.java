package be.kdg.prog5.hcs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The main class of the application.
 */
@SpringBootApplication
@SuppressWarnings("PMD.UseUtilityClass")
public class HealthcareSystemApplication {

    /**
     * The main method that starts the Spring Boot application.
     *
     * @param args the command line arguments.
     */
    public static void main(final String[] args) {
        SpringApplication.run(HealthcareSystemApplication.class, args);
    }

}
