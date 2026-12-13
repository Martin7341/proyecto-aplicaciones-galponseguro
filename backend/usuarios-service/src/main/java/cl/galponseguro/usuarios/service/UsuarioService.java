package cl.galponseguro.usuarios.service;

import cl.galponseguro.usuarios.exception.CodigoInvalidoException;
import cl.galponseguro.usuarios.exception.CorreoYaRegistradoException;
import cl.galponseguro.usuarios.exception.CredencialesInvalidasException;
import cl.galponseguro.usuarios.exception.NoAutenticadoException;
import cl.galponseguro.usuarios.exception.SinPermisoException;
import cl.galponseguro.usuarios.exception.UsuarioNoEncontradoException;
import cl.galponseguro.usuarios.model.Dtos.LoginRequest;
import cl.galponseguro.usuarios.model.Dtos.PerfilRequest;
import cl.galponseguro.usuarios.model.Dtos.RecuperarResponse;
import cl.galponseguro.usuarios.model.Dtos.RegistroRequest;
import cl.galponseguro.usuarios.model.Dtos.RestablecerRequest;
import cl.galponseguro.usuarios.model.Dtos.SesionResponse;
import cl.galponseguro.usuarios.model.Dtos.UsuarioResponse;
import cl.galponseguro.usuarios.model.Rol;
import cl.galponseguro.usuarios.model.Usuario;
import cl.galponseguro.usuarios.repository.UsuarioRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private static final int MINUTOS_CODIGO = 15;

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final SecureRandom random = new SecureRandom();

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    // ---------------- Autenticación ----------------

    /** Registro público: siempre crea un OPERARIO. Un ADMINISTRADOR puede indicar otro rol. */
    public UsuarioResponse registrar(RegistroRequest request, String token) {
        String correo = request.correo().trim().toLowerCase();
        if (repository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoYaRegistradoException();
        }
        Rol rol = Rol.OPERARIO;
        if (request.rol() != null && request.rol() != Rol.OPERARIO) {
            exigirAdministrador(token);
            rol = request.rol();
        }
        Usuario nuevo = new Usuario(request.nombre().trim(), correo, encoder.encode(request.password()), rol);
        return UsuarioResponse.de(repository.save(nuevo));
    }

    public SesionResponse iniciarSesion(LoginRequest request) {
        Usuario usuario = repository.findByCorreoIgnoreCase(request.correo().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!encoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }
        usuario.setToken(UUID.randomUUID().toString());
        repository.save(usuario);
        return new SesionResponse(usuario.getToken(), UsuarioResponse.de(usuario));
    }

    public void cerrarSesion(String token) {
        Usuario usuario = autenticar(token);
        usuario.setToken(null);
        repository.save(usuario);
    }

    // ---------------- Recuperar contraseña ----------------

    public RecuperarResponse solicitarRecuperacion(String correo) {
        Usuario usuario = repository.findByCorreoIgnoreCase(correo.trim())
                .orElseThrow(UsuarioNoEncontradoException::new);
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuario.setCodigoExpira(LocalDateTime.now().plusMinutes(MINUTOS_CODIGO));
        repository.save(usuario);
        return new RecuperarResponse(
                "Código generado (vale " + MINUTOS_CODIGO + " minutos). Simulación: no se envía correo real.",
                codigo);
    }

    public void restablecer(RestablecerRequest request) {
        Usuario usuario = repository.findByCorreoIgnoreCase(request.correo().trim())
                .orElseThrow(CodigoInvalidoException::new);
        boolean valido = usuario.getCodigoRecuperacion() != null
                && usuario.getCodigoRecuperacion().equals(request.codigo().trim())
                && usuario.getCodigoExpira() != null
                && usuario.getCodigoExpira().isAfter(LocalDateTime.now());
        if (!valido) {
            throw new CodigoInvalidoException();
        }
        usuario.setPasswordHash(encoder.encode(request.nuevaPassword()));
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoExpira(null);
        usuario.setToken(null);
        repository.save(usuario);
    }

    // ---------------- Perfil ----------------

    public UsuarioResponse obtenerPerfil(String token) {
        return UsuarioResponse.de(autenticar(token));
    }

    public UsuarioResponse actualizarPerfil(String token, PerfilRequest request) {
        Usuario usuario = autenticar(token);
        String correo = request.correo().trim().toLowerCase();
        boolean cambiaCorreo = !correo.equalsIgnoreCase(usuario.getCorreo());
        if (cambiaCorreo && repository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoYaRegistradoException();
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(correo);
        if (request.nuevaPassword() != null && !request.nuevaPassword().isBlank()) {
            usuario.setPasswordHash(encoder.encode(request.nuevaPassword()));
        }
        return UsuarioResponse.de(repository.save(usuario));
    }

    // ---------------- Administración de usuarios (solo ADMINISTRADOR) ----------------

    public List<UsuarioResponse> listar(String token) {
        exigirAdministrador(token);
        return repository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse cambiarRol(String token, Long id, Rol rol) {
        exigirAdministrador(token);
        Usuario usuario = repository.findById(id).orElseThrow(UsuarioNoEncontradoException::new);
        usuario.setRol(rol);
        return UsuarioResponse.de(repository.save(usuario));
    }

    public void eliminar(String token, Long id) {
        Usuario admin = exigirAdministrador(token);
        Usuario usuario = repository.findById(id).orElseThrow(UsuarioNoEncontradoException::new);
        if (usuario.getId().equals(admin.getId())) {
            throw new SinPermisoException();
        }
        repository.delete(usuario);
    }

    // ---------------- Utilidades ----------------

    private Usuario autenticar(String token) {
        if (token == null || token.isBlank()) {
            throw new NoAutenticadoException();
        }
        return repository.findByToken(token).orElseThrow(NoAutenticadoException::new);
    }

    private Usuario exigirAdministrador(String token) {
        Usuario usuario = autenticar(token);
        if (usuario.getRol() != Rol.ADMINISTRADOR) {
            throw new SinPermisoException();
        }
        return usuario;
    }
}
