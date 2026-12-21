package co.com.tienda.kafka;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class EventoProcesadoStore {

    private final DatabaseClient databaseClient;

    public EventoProcesadoStore(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Boolean> registrarSiNoExiste(String eventId) {
        return registrarSiNoExiste(eventId, "PEDIDO_CANCELADO");
    }

    public Mono<Boolean> registrarSiNoExiste(String eventId, String tipoEvento) {
        String tipoSeguro = (tipoEvento == null || tipoEvento.isBlank()) ? "PEDIDO_CANCELADO" : tipoEvento;
        return databaseClient.sql("""
                        INSERT INTO eventos_procesados (event_id, tipo_evento)
                        VALUES (:eventId, :tipoEvento)
                        ON CONFLICT (event_id) DO NOTHING
                        """)
                .bind("eventId", eventId)
                .bind("tipoEvento", tipoSeguro)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }
}