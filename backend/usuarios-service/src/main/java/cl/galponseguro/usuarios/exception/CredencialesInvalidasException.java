package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

public class CredencialesInvalidasException extends UsuarioException {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.UNAUTHORIZED;
    }
}
