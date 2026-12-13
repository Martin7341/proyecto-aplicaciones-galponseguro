package cl.galponseguro.usuarios.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Objetos de entrada/salida de la API. La contraseña nunca se devuelve. */
public final class Dtos {

    private Dtos() {
    }

    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
            String nombre,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "Correo no válido")
            String correo,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, max = 60, message = "La contraseña debe tener al menos 8 caracteres")
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Debe incluir letras y números")
            String password,

            /** Opcional: si es nulo se registra como OPERARIO. Solo un ADMINISTRADOR puede asignar otro rol. */
            Rol rol
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio") String correo,
            @NotBlank(message = "La contraseña es obligatoria") String password
    ) {
    }

    public record PerfilRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
            String nombre,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "Correo no válido")
            String correo,

            /** Opcional: solo si se quiere cambiar la contraseña. */
            @Size(min = 8, max = 60, message = "La contraseña debe tener al menos 8 caracteres")
            String nuevaPassword
    ) {
    }

    public record RolRequest(@NotNull(message = "El rol es obligatorio") Rol rol) {
    }

    public record RecuperarRequest(
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "Correo no válido")
            String correo
    ) {
    }

    public record RestablecerRequest(
            @NotBlank(message = "El correo es obligatorio") String correo,
            @NotBlank(message = "El código es obligatorio") String codigo,
            @NotBlank(message = "La nueva contraseña es obligatoria")
            @Size(min = 8, max = 60, message = "La contraseña debe tener al menos 8 caracteres")
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Debe incluir letras y números")
            String nuevaPassword
    ) {
    }

    public record UsuarioResponse(Long id, String nombre, String correo, Rol rol) {
        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
        }
    }

    public record SesionResponse(String token, UsuarioResponse usuario) {
    }

    /**
     * Respuesta de recuperar contraseña. Como el proyecto no envía correos reales, el código se devuelve
     * en la respuesta (simulación académica). En producción solo se enviaría por correo.
     */
    public record RecuperarResponse(String mensaje, String codigoSimulado) {
    }

    public record MensajeResponse(String mensaje) {
    }
}
