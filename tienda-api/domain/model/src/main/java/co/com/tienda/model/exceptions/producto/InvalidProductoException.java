package co.com.tienda.model.exceptions.producto;

import co.com.tienda.model.exceptions.BusinessException;

public class InvalidProductoException extends BusinessException {
    public InvalidProductoException(String message) {
        super(message);
    }
}