package co.com.tienda.api.dto.output;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        int code,
        LocalDateTime timestamp
) {

    private ErrorResponse(String message, int code) {
        this(message, code, LocalDateTime.now());
    }

    public static ErrorResponse badRequest(String message) {
        return new ErrorResponse(message, HttpStatus.BAD_REQUEST.value());
    }

    public static ErrorResponse notFound(String message) {
        return new ErrorResponse(message, HttpStatus.NOT_FOUND.value());
    }

    public static ErrorResponse conflict(String message) {
        return new ErrorResponse(message, HttpStatus.CONFLICT.value());
    }

    public static ErrorResponse internalServerError(String message) {
        return new ErrorResponse(message, HttpStatus.INTERNAL_SERVER_ERROR.value());
    }

    public static ErrorResponse forbidden(String message) {
        return new ErrorResponse(message, HttpStatus.FORBIDDEN.value());
    }

    public static ErrorResponse unauthorized(String message) {
        return new ErrorResponse(message, HttpStatus.UNAUTHORIZED.value());
    }
}