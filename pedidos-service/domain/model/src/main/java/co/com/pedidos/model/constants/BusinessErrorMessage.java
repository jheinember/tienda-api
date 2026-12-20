package co.com.pedidos.model.constants;

public final class BusinessErrorMessage {

    public static final String EMAIL_OBLIGATORIO = "El email del cliente es obligatorio";
    public static final String EMAIL_INVALIDO = "El email del cliente no tiene un formato válido";
    public static final String ITEMS_REQUERIDOS = "El pedido debe contener al menos un producto";
    public static final String PRODUCTO_ID_INVALIDO = "El identificador del producto debe ser mayor que cero";
    public static final String NOMBRE_PRODUCTO_INVALIDO = "El nombre del producto es obligatorio";
    public static final String PRECIO_INVALIDO = "El precio unitario debe ser mayor que cero";
    public static final String CANTIDAD_INVALIDA = "La cantidad debe ser mayor que cero";
    public static final String ESTADO_OBLIGATORIO = "El estado del pedido es obligatorio";
    public static final String PEDIDO_NO_ENCONTRADO = "Pedido no encontrado";
    public static final String TRANSICION_ESTADO_INVALIDA = "Transición de estado no permitida";
    public static final String STOCK_INSUFICIENTE = "Stock insuficiente para el producto";
    public static final String PRODUCTO_NO_ENCONTRADO = "Producto no encontrado en tienda-api";
    public static final String ERROR_COMUNICACION_PRODUCTOS = "Error al comunicarse con tienda-api";

    private BusinessErrorMessage() {
    }
}
