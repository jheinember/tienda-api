package co.com.tienda.api.helpers;

import co.com.tienda.api.dto.output.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultResponseHelperTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final DefaultResponseHelper helper = new DefaultResponseHelper(objectMapper);

    @Test
    void deberiaEscribirRespuesta409EnJsonConTimestamp() {
        MockServerHttpResponse response = new MockServerHttpResponse();
        ErrorResponse error = ErrorResponse.conflict("Ya existe un producto con ese nombre");

        StepVerifier.create(helper.writeJsonResponse(response, error))
                .verifyComplete();

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());

        StepVerifier.create(response.getBodyAsString())
                .assertNext(body -> {
                    assertTrue(body.contains("\"code\":409"));
                    assertTrue(body.contains("\"message\":\"Ya existe un producto con ese nombre\""));
                    assertTrue(body.contains("\"timestamp\":"));
                })
                .verifyComplete();
    }
}