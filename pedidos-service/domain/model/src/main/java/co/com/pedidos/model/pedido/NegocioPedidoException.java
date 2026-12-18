package co.com.pedidos.model.pedido;

public class NegocioPedidoException extends RuntimeException {

    private final int statusCode;

    public NegocioPedidoException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
