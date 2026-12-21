package co.com.tienda.api;

import co.com.tienda.api.dto.output.ErrorResponse;
import co.com.tienda.api.helpers.DefaultResponseHelper;
import co.com.tienda.model.exceptions.BusinessException;
import co.com.tienda.model.exceptions.ConflictException;
import co.com.tienda.model.exceptions.NotFoundException;
import co.com.tienda.model.exceptions.TechnicalException;
import co.com.tienda.model.exceptions.producto.ProductoDuplicadoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static co.com.tienda.api.constants.HttpErrorMessage.BAD_REQUEST;
import static co.com.tienda.api.constants.HttpErrorMessage.GENERIC_ERROR;
import static co.com.tienda.api.constants.HttpErrorMessage.NOT_FOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private DefaultResponseHelper defaultResponseHelper;

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Test
    void deberiaRetornar400ConDetalleDeCamposParaWebExchangeBindException() throws NoSuchMethodException {
        WebExchangeBindException ex = crearBindException(
                new FieldError("productoRequest", "nombre", "es obligatorio"),
                new FieldError("productoRequest", "precio", "debe ser mayor a 0")
        );

        ErrorResponse response = manejarError(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getCode());
        assertEquals("nombre: es obligatorio, precio: debe ser mayor a 0", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar400GenericoParaWebExchangeBindExceptionSinErroresDeCampo() throws NoSuchMethodException {
        WebExchangeBindException ex = crearBindException();

        ErrorResponse response = manejarError(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getCode());
        assertEquals(BAD_REQUEST, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar400ParaServerWebInputException() {
        ErrorResponse response = manejarError(new ServerWebInputException("Cuerpo JSON inválido"));

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getCode());
        assertEquals(BAD_REQUEST, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar404ParaNoResourceFoundException() {
        ErrorResponse response = manejarError(new NoResourceFoundException("/api/inexistente"));

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getCode());
        assertEquals(NOT_FOUND, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar409ParaProductoDuplicadoException() {
        ErrorResponse response = manejarError(new ProductoDuplicadoException("Ya existe un producto con ese nombre"));

        assertEquals(HttpStatus.CONFLICT.value(), response.getCode());
        assertEquals("Ya existe un producto con ese nombre", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar409ParaConflictException() {
        ErrorResponse response = manejarError(new ConflictException("Conflicto de estado"));

        assertEquals(HttpStatus.CONFLICT.value(), response.getCode());
        assertEquals("Conflicto de estado", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar400ParaBusinessException() {
        ErrorResponse response = manejarError(new BusinessException("Dato inválido"));

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getCode());
        assertEquals("Dato inválido", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar404ParaNotFoundException() {
        ErrorResponse response = manejarError(new NotFoundException("Producto no encontrado"));

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getCode());
        assertEquals("Producto no encontrado", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar500GenericoParaTechnicalException() {
        ErrorResponse response = manejarError(new TechnicalException("Fallo interno en BD"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getCode());
        assertEquals(GENERIC_ERROR, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void deberiaRetornar500GenericoParaExcepcionNoControlada() {
        ErrorResponse response = manejarError(new RuntimeException("Error inesperado"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getCode());
        assertEquals(GENERIC_ERROR, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    private ErrorResponse manejarError(Throwable ex) {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/productos").build());
        ArgumentCaptor<ErrorResponse> responseCaptor = ArgumentCaptor.forClass(ErrorResponse.class);
        when(defaultResponseHelper.writeJsonResponse(eq(exchange.getResponse()), responseCaptor.capture()))
                .thenReturn(Mono.empty());

        StepVerifier.create(globalExceptionHandler.handle(exchange, ex))
                .verifyComplete();

        return responseCaptor.getValue();
    }

    private WebExchangeBindException crearBindException(FieldError... fieldErrors) throws NoSuchMethodException {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "productoRequest");
        for (FieldError fieldError : fieldErrors) {
            bindingResult.addError(fieldError);
        }
        MethodParameter parameter = new MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod("metodoObjetivo", Object.class), 0);
        return new WebExchangeBindException(parameter, bindingResult);
    }

    @SuppressWarnings("unused")
    private void metodoObjetivo(Object body) {
    }
}