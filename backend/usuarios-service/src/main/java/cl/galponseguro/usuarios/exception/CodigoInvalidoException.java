package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

public class CodigoInvalidoException extends UsuarioException {

    public CodigoInvalidoException() {
        super("El código es inválido o expiró");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.BAD_REQUEST;
    }
}
