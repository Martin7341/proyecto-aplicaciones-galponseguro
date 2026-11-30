package cl.galponseguro.galpones.exception;

public class GalponNoEncontradoException extends RuntimeException {
    public GalponNoEncontradoException(Long id) {
        super("No existe un galpón con id " + id);
    }
}
