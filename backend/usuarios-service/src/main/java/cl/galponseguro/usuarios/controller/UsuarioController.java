package cl.galponseguro.usuarios.controller;

import cl.galponseguro.usuarios.model.Dtos.LoginRequest;
import cl.galponseguro.usuarios.model.Dtos.MensajeResponse;
import cl.galponseguro.usuarios.model.Dtos.PerfilRequest;
import cl.galponseguro.usuarios.model.Dtos.RecuperarRequest;
import cl.galponseguro.usuarios.model.Dtos.RecuperarResponse;
import cl.galponseguro.usuarios.model.Dtos.RegistroRequest;
import cl.galponseguro.usuarios.model.Dtos.RestablecerRequest;
import cl.galponseguro.usuarios.model.Dtos.RolRequest;
import cl.galponseguro.usuarios.model.Dtos.SesionResponse;
import cl.galponseguro.usuarios.model.Dtos.UsuarioResponse;
import cl.galponseguro.usuarios.service.UsuarioService;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UsuarioController {

    private static final String AUTH = "Authorization";

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // ----- Autenticación -----

    @PostMapping("/auth/registro")
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegistroRequest request,
            @RequestHeader(value = AUTH, required = false) String token) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request, limpiar(token)));
    }

    @PostMapping("/auth/login")
    public SesionResponse login(@Valid @RequestBody LoginRequest request) {
        return service.iniciarSesion(request);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = AUTH, required = false) String token) {
        service.cerrarSesion(limpiar(token));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/recuperar")
    public RecuperarResponse recuperar(@Valid @RequestBody RecuperarRequest request) {
        return service.solicitarRecuperacion(request.correo());
    }

    @PostMapping("/auth/restablecer")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerRequest request) {
        service.restablecer(request);
        return new MensajeResponse("Contraseña actualizada. Ya puedes iniciar sesión.");
    }

    // ----- Perfil -----

    @GetMapping("/usuarios/me")
    public UsuarioResponse perfil(@RequestHeader(value = AUTH, required = false) String token) {
        return service.obtenerPerfil(limpiar(token));
    }

    @PutMapping("/usuarios/me")
    public UsuarioResponse actualizarPerfil(
            @RequestHeader(value = AUTH, required = false) String token,
            @Valid @RequestBody PerfilRequest request) {
        return service.actualizarPerfil(limpiar(token), request);
    }

    // ----- Administración (solo ADMINISTRADOR) -----

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listar(@RequestHeader(value = AUTH, required = false) String token) {
        return service.listar(limpiar(token));
    }

    @PutMapping("/usuarios/{id}/rol")
    public UsuarioResponse cambiarRol(
            @RequestHeader(value = AUTH, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody RolRequest request) {
        return service.cambiarRol(limpiar(token), id, request.rol());
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminar(
            @RequestHeader(value = AUTH, required = false) String token,
            @PathVariable Long id) {
        service.eliminar(limpiar(token), id);
        return ResponseEntity.noContent().build();
    }

    /** Acepta "Bearer <token>" o solo "<token>". */
    private String limpiar(String cabecera) {
        if (cabecera == null) {
            return null;
        }
        return cabecera.startsWith("Bearer ") ? cabecera.substring(7).trim() : cabecera.trim();
    }
}
