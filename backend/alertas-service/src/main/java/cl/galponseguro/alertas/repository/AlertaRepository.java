package cl.galponseguro.alertas.repository;

import cl.galponseguro.alertas.model.Alerta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findAllByOrderByIdDesc();
}
