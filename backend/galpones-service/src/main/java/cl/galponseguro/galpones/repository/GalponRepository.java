package cl.galponseguro.galpones.repository;

import cl.galponseguro.galpones.model.Galpon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GalponRepository extends JpaRepository<Galpon, Long> {
}
