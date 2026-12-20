package co.com.pedidos.api.handler;

import co.com.pedidos.api.dto.ErrorResponse;
import co.com.pedidos.model.exceptions.BusinessException;
import co.com.pedidos.model.exceptions.ConflictException;
import co.com.pedidos.model.exceptions.NotFoundException;
import co.com.pedidos.model.exceptions.ServicioNoDisponibleException;
import co.com.pedidos.model.exceptions.TechnicalException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.server.MethodNotAllowedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Order(-2)
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final DefaultResponseHelper responseHelper;
    private final Map<Class<? extends Throwable>, ExceptionMapping> mappings;

    public GlobalExceptionHandler(DefaultResponseHelper responseHelper) {
        this.responseHelper = responseHelper;
        this.mappings = new LinkedHashMap<>();
        this.mappings.put(WebExchangeBindException.class,
                new ExceptionMapping(HttpStatus.BAD_REQUEST, this::extraerErroresValidacion, false));
        this.mappings.put(ServerWebInputException.class,
                new ExceptionMapping(HttpStatus.BAD_REQUEST, ex -> "Solicitud inválida o parámetros incorrectos", false));
        this.mappings.put(BusinessException.class,
                new ExceptionMapping(HttpStatus.BAD_REQUEST, Throwable::getMessage, false));
        this.mappings.put(ConflictException.class,
                new ExceptionMapping(HttpStatus.CONFLICT, Throwable::getMessage, false));
        this.mappings.put(NotFoundException.class,
                new ExceptionMapping(HttpStatus.NOT_FOUND, Throwable::getMessage, false));
        this.mappings.put(NoResourceFoundException.class,
                new ExceptionMapping(HttpStatus.NOT_FOUND, ex -> "Recurso no encontrado", false));
        this.mappings.put(MethodNotAllowedException.class,
                new ExceptionMapping(HttpStatus.METHOD_NOT_ALLOWED, ex -> "Método HTTP no permitido", false));
        this.mappings.put(ServicioNoDisponibleException.class,
                new ExceptionMapping(HttpStatus.SERVICE_UNAVAILABLE, Throwable::getMessage, true));
        this.mappings.put(TechnicalException.class,
                new ExceptionMapping(HttpStatus.INTERNAL_SERVER_ERROR, ex -> "Error interno del servidor", true));
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ExceptionMapping mapping = resolveMapping(ex);
        if (mapping.logError()) {
            log.error("Error interno en {} {}",
                    exchange.getRequest().getMethod(),
                    exchange.getRequest().getURI().getPath(),
                    ex);
        }

        String message = mapping.messageExtractor().apply(ex);
        if (message == null || message.isBlank()) {
            message = mapping.status().getReasonPhrase();
        }

        ErrorResponse errorResponse = new ErrorResponse(
                message,
                mapping.status().value(),
                LocalDateTime.now()
        );
        return responseHelper.writeJsonResponse(exchange, mapping.status(), errorResponse);
    }

    private ExceptionMapping resolveMapping(Throwable ex) {
        for (Map.Entry<Class<? extends Throwable>, ExceptionMapping> entry : mappings.entrySet()) {
            if (entry.getKey().isInstance(ex)) {
                return entry.getValue();
            }
        }
        if (ex instanceof ResponseStatusException rse) {
            HttpStatus status = HttpStatus.resolve(rse.getStatusCode().value());
            if (status != null) {
                return new ExceptionMapping(status, e -> rse.getReason(), status.is5xxServerError());
            }
        }
        return new ExceptionMapping(HttpStatus.INTERNAL_SERVER_ERROR, e -> "Error interno del servidor", true);
    }

    private String extraerErroresValidacion(Throwable ex) {
        WebExchangeBindException bindEx = (WebExchangeBindException) ex;
        String detalle = bindEx.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return detalle.isBlank() ? "Solicitud inválida o parámetros incorrectos" : detalle;
    }

    private record ExceptionMapping(HttpStatus status,
                                    Function<Throwable, String> messageExtractor,
                                    boolean logError) {
    }
}