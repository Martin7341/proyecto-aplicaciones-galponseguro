package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

public class NoAutenticadoException extends UsuarioException {

    public NoAutenticadoException() {
        super("Debes iniciar sesión");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.UNAUTHORIZED;
    }
}
