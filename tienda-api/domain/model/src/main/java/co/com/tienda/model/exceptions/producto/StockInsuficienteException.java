package co.com.tienda.model.exceptions.producto;

import co.com.tienda.model.exceptions.BusinessException;

public class StockInsuficienteException extends BusinessException {
    public StockInsuficienteException(String message) {
        super(message);
    }
}