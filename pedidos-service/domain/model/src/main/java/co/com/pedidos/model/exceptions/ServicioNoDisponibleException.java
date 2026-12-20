package co.com.pedidos.model.exceptions;

public class ServicioNoDisponibleException extends TechnicalException {

    public ServicioNoDisponibleException(String message) {
        super(message);
    }

    public ServicioNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}