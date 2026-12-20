package co.com.tienda.api;

import co.com.tienda.api.dto.output.ErrorResponse;
import co.com.tienda.api.helpers.DefaultResponseHelper;
import co.com.tienda.model.exceptions.BusinessException;
import co.com.tienda.model.exceptions.ConflictException;
import co.com.tienda.model.exceptions.NotFoundException;
import co.com.tienda.model.exceptions.TechnicalException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static co.com.tienda.api.constants.HttpErrorMessage.*;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class GlobalExceptionHandler implements WebExceptionHandler {

    private final DefaultResponseHelper defaultResponseHelper;
    private final Map<Class<? extends Throwable>, BiFunction<Throwable, ServerWebExchange, ErrorResponse>> handlers = new LinkedHashMap<>();

    public GlobalExceptionHandler(DefaultResponseHelper defaultResponseHelper) {
        this.defaultResponseHelper = defaultResponseHelper;

        handlers.put(WebExchangeBindException.class, (ex, exchange) -> {
            WebExchangeBindException bindEx = (WebExchangeBindException) ex;
            String errores = bindEx.getFieldErrors().stream()
                    .map(err -> err.getField() + ": " + err.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            return ErrorResponse.badRequest(errores.isEmpty() ? BAD_REQUEST : errores);
        });

        handlers.put(ServerWebInputException.class, (ex, exchange) ->
                ErrorResponse.badRequest(BAD_REQUEST));

        handlers.put(BusinessException.class, (ex, exchange) ->
                ErrorResponse.badRequest(ex.getMessage()));

        handlers.put(NotFoundException.class, (ex, exchange) ->
                ErrorResponse.notFound(ex.getMessage()));

        handlers.put(NoResourceFoundException.class, (ex, exchange) ->
                ErrorResponse.notFound(NOT_FOUND));

        handlers.put(ConflictException.class, (ex, exchange) ->
                ErrorResponse.conflict(ex.getMessage()));

        handlers.put(TechnicalException.class, (ex, exchange) -> {
            log.error("Technical exception: {}", ex.getMessage(), ex);
            return ErrorResponse.internalServerError(GENERIC_ERROR);
        });
    }

    @NonNull
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, @NonNull Throwable ex) {
        ErrorResponse response = handlers.entrySet().stream()
                .filter(e -> e.getKey().isAssignableFrom(ex.getClass()))
                .findFirst()
                .map(e -> e.getValue().apply(ex, exchange))
                .orElseGet(() -> {
                    log.error("Unhandled exception: {}", ex.getMessage(), ex);
                    return ErrorResponse.internalServerError(GENERIC_ERROR);
                });

        return defaultResponseHelper.writeJsonResponse(exchange.getResponse(), response);
    }
}
