package co.com.tienda.model.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class BusinessErrorMessage {

    public static final String PRODUCTO_NO_ENCONTRADO = "El producto solicitado no existe";
    public static final String PRODUCTO_DUPLICADO = "Ya existe un producto registrado con ese nombre";
    public static final String STOCK_INSUFICIENTE = "No hay stock suficiente para completar la operación";
    public static final String CANTIDAD_INVALIDA = "La cantidad debe ser mayor a cero";
    public static final String PRECIO_INVALIDO = "El precio del producto debe ser mayor a cero";
    public static final String PRECIO_MAXIMO_INVALIDO = "El precio máximo debe ser mayor que cero";
    public static final String DESCUENTO_INVALIDO = "El descuento aplicado no es válido para este producto";
    public static final String NOMBRE_PRODUCTO_INVALIDO = "El nombre del producto es obligatorio";
    public static final String CATEGORIA_INVALIDA = "La categoría del producto es obligatoria";
    public static final String STOCK_INVALIDO = "El stock inicial no puede ser negativo";
    public static final String URL_DESCARGA_INVALIDA = "La URL de descarga debe iniciar con http:// o https://";
    public static final String PESO_INVALIDO = "El peso en kg debe ser mayor que cero";
    public static final String MONTO_DESCUENTO_INVALIDO = "El monto de descuento debe ser mayor que cero";
    public static final String DESCUENTO_PRECIO_INVALIDO = "El descuento no puede dejar el precio en cero o negativo";
    public static final String PORCENTAJE_DESCUENTO_INVALIDO = "El porcentaje de descuento debe estar entre 1 y 99";
}