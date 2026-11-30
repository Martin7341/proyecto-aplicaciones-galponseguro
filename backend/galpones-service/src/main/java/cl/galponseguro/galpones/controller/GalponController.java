package cl.galponseguro.galpones.controller;

import cl.galponseguro.galpones.model.Galpon;
import cl.galponseguro.galpones.model.GalponRequest;
import cl.galponseguro.galpones.service.GalponService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/galpones")
public class GalponController {

    private final GalponService service;

    public GalponController(GalponService service) {
        this.service = service;
    }

    @GetMapping
    public List<Galpon> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Galpon obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Galpon> crear(@Valid @RequestBody GalponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    public Galpon actualizar(@PathVariable Long id, @Valid @RequestBody GalponRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
