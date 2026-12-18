package co.com.tienda.model.exceptions.producto;

import co.com.tienda.model.exceptions.NotFoundException;

public class ProductoNotFoundException extends NotFoundException {
    public ProductoNotFoundException(String message) {
        super(message);
    }
}