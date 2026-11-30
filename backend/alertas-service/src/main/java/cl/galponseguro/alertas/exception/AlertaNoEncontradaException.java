package cl.galponseguro.alertas.exception;

public class AlertaNoEncontradaException extends RuntimeException {
    public AlertaNoEncontradaException(Long id) {
        super("No existe una alerta con id " + id);
    }
}
