package co.com.pedidos.model.pedido;

public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADO,
    EN_CAMINO,
    ENTREGADO,
    CANCELADO;

    public boolean puedeTransicionarA(EstadoPedido nuevoEstado) {
        return switch (this) {
            case PENDIENTE -> nuevoEstado == CONFIRMADO || nuevoEstado == CANCELADO;
            case CONFIRMADO -> nuevoEstado == EN_CAMINO || nuevoEstado == CANCELADO;
            case EN_CAMINO -> nuevoEstado == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}