package cl.galponseguro.alertas.service;

import cl.galponseguro.alertas.exception.AlertaNoEncontradaException;
import cl.galponseguro.alertas.model.Alerta;
import cl.galponseguro.alertas.model.AlertaRequest;
import cl.galponseguro.alertas.repository.AlertaRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AlertaService {

    private final AlertaRepository repository;

    public AlertaService(AlertaRepository repository) {
        this.repository = repository;
    }

    public List<Alerta> listar() {
        return repository.findAllByOrderByIdDesc();
    }

    public Alerta obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new AlertaNoEncontradaException(id));
    }

    public Alerta crear(AlertaRequest request) {
        return repository.save(copiar(new Alerta(), request));
    }

    public Alerta actualizar(Long id, AlertaRequest request) {
        return repository.save(copiar(obtener(id), request));
    }

    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    private Alerta copiar(Alerta alerta, AlertaRequest request) {
        alerta.setGalponNombre(request.galponNombre().trim());
        alerta.setTemperatura(request.temperatura());
        alerta.setHumedad(request.humedad());
        alerta.setNivel(request.nivel());
        alerta.setFecha(request.fecha());
        alerta.setAtendida(request.atendida());
        alerta.setResponsable(request.responsable() == null ? "" : request.responsable().trim());
        alerta.setAccion(request.accion() == null ? "" : request.accion().trim());
        return alerta;
    }
}
