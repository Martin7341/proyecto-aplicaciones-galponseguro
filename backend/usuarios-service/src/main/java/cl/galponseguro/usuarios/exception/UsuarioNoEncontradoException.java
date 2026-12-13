package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

public class UsuarioNoEncontradoException extends UsuarioException {

    public UsuarioNoEncontradoException() {
        super("Usuario no encontrado");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.NOT_FOUND;
    }
}
