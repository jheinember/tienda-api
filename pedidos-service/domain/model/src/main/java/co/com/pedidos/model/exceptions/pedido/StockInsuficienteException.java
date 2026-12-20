package co.com.pedidos.model.exceptions.pedido;

import co.com.pedidos.model.exceptions.BusinessException;

public class StockInsuficienteException extends BusinessException {
    public StockInsuficienteException(String message) {
        super(message);
    }
}