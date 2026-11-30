package cl.galponseguro.galpones.service;

import cl.galponseguro.galpones.exception.GalponNoEncontradoException;
import cl.galponseguro.galpones.model.Galpon;
import cl.galponseguro.galpones.model.GalponRequest;
import cl.galponseguro.galpones.repository.GalponRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GalponService {

    private final GalponRepository repository;

    public GalponService(GalponRepository repository) {
        this.repository = repository;
    }

    public List<Galpon> listar() {
        return repository.findAll();
    }

    public Galpon obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new GalponNoEncontradoException(id));
    }

    public Galpon crear(GalponRequest request) {
        return repository.save(new Galpon(request.nombre().trim(), request.temperatura(), request.humedad()));
    }

    public Galpon actualizar(Long id, GalponRequest request) {
        Galpon galpon = obtener(id);
        galpon.setNombre(request.nombre().trim());
        galpon.setTemperatura(request.temperatura());
        galpon.setHumedad(request.humedad());
        return repository.save(galpon);
    }

    public void eliminar(Long id) {
        Galpon galpon = obtener(id);
        repository.delete(galpon);
    }
}
