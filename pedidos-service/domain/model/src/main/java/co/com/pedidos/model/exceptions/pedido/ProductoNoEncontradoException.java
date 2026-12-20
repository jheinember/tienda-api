package co.com.pedidos.model.exceptions.pedido;

import co.com.pedidos.model.exceptions.NotFoundException;

public class ProductoNoEncontradoException extends NotFoundException {
    public ProductoNoEncontradoException(String message) {
        super(message);
    }
}