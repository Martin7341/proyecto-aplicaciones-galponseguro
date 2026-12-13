package cl.galponseguro.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Excepción base del servicio: cada subclase define su código HTTP (herencia). */
public abstract class UsuarioException extends RuntimeException {

    protected UsuarioException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus estado();
}
