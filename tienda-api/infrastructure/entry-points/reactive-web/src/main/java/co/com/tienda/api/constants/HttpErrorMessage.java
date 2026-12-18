package co.com.tienda.api.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class HttpErrorMessage {

    public static final String NOT_FOUND = "Recurso no encontrado";
    public static final String BAD_REQUEST = "Petición mal formada o parámetros inválidos";
    public static final String ACCESS_DENIED = "Acceso denegado";
    public static final String UNAUTHORIZED = "Acceso no autorizado";
    public static final String GENERIC_ERROR = "Ocurrió un error inesperado. Por favor intenta nuevamente más tarde.";
}