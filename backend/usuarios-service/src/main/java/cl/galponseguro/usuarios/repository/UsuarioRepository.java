package cl.galponseguro.usuarios.repository;

import cl.galponseguro.usuarios.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    Optional<Usuario> findByToken(String token);

    boolean existsByCorreoIgnoreCase(String correo);
}
