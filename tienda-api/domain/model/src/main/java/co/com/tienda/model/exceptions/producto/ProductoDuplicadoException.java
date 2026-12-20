package co.com.tienda.model.exceptions.producto;

import co.com.tienda.model.exceptions.ConflictException;

public class ProductoDuplicadoException extends ConflictException {
    public ProductoDuplicadoException(String message) {
        super(message);
    }
}