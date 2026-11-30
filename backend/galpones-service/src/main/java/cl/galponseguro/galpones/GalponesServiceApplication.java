package cl.galponseguro.galpones;

import cl.galponseguro.galpones.model.Galpon;
import cl.galponseguro.galpones.repository.GalponRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GalponesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GalponesServiceApplication.class, args);
    }

    /** Carga 3 galpones de ejemplo si la base de datos está vacía. */
    @Bean
    CommandLineRunner datosIniciales(GalponRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Galpon("Galpón 1", 24.0, 55));
                repository.save(new Galpon("Galpón 2", 27.0, 60));
                repository.save(new Galpon("Galpón 3", 30.0, 65));
            }
        };
    }
}
