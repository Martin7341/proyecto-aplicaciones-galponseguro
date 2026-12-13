package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

public class SinPermisoException extends UsuarioException {

    public SinPermisoException() {
        super("No tienes permiso para realizar esta acción");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.FORBIDDEN;
    }
}
