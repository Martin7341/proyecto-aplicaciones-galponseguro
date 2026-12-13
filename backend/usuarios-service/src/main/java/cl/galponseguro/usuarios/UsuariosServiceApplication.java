package cl.galponseguro.usuarios;

import cl.galponseguro.usuarios.model.Rol;
import cl.galponseguro.usuarios.model.Usuario;
import cl.galponseguro.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class UsuariosServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsuariosServiceApplication.class, args);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Crea un usuario por rol si la base está vacía (para probar los 4 roles en la defensa). */
    @Bean
    CommandLineRunner datosIniciales(UsuarioRepository repository, PasswordEncoder encoder) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Usuario("Admin GalponSeguro", "admin@galponseguro.cl",
                        encoder.encode("Admin1234"), Rol.ADMINISTRADOR));
                repository.save(new Usuario("Sofía Supervisora", "supervisor@galponseguro.cl",
                        encoder.encode("Super1234"), Rol.SUPERVISOR));
                repository.save(new Usuario("Oscar Operario", "operario@galponseguro.cl",
                        encoder.encode("Opera1234"), Rol.OPERARIO));
                repository.save(new Usuario("Valeria Veterinaria", "vet@galponseguro.cl",
                        encoder.encode("Vet12345"), Rol.VETERINARIO));
            }
        };
    }
}
