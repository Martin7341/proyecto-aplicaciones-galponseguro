package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

public class CorreoYaRegistradoException extends UsuarioException {

    public CorreoYaRegistradoException() {
        super("Ya existe una cuenta con ese correo");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.CONFLICT;
    }
}
