package co.com.tienda.kafka;

import co.com.tienda.usecase.producto.GestionarStockUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class PedidoEventoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventoConsumer.class);

    private final ObjectMapper objectMapper;
    private final EventoProcesadoStore eventoProcesadoStore;
    private final GestionarStockUseCase gestionarStockUseCase;

    public PedidoEventoConsumer(ObjectMapper objectMapper,
                                EventoProcesadoStore eventoProcesadoStore,
                                GestionarStockUseCase gestionarStockUseCase) {
        this.objectMapper = objectMapper;
        this.eventoProcesadoStore = eventoProcesadoStore;
        this.gestionarStockUseCase = gestionarStockUseCase;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.pedidos-eventos:pedidos.eventos}",
            groupId = "${spring.kafka.consumer.group-id:tienda-api-group}"
    )
    public void consumir(String payload) {
        try {
            PedidoCanceladoMessage evento = objectMapper.readValue(payload, PedidoCanceladoMessage.class);
            if (evento.eventId() == null || evento.pedidoId() == null || evento.items() == null) {
                log.warn("Mensaje Kafka ignorado por campos incompletos: {}", payload);
                return;
            }

            eventoProcesadoStore.registrarSiNoExiste(evento.eventId(), "PEDIDO_CANCELADO")
                    .flatMap(esNuevo -> {
                        if (!esNuevo) {
                            log.info("Evento duplicado ignorado eventId={}", evento.eventId());
                            return Mono.empty();
                        }
                        return Flux.fromIterable(evento.items())
                                .concatMap(item -> gestionarStockUseCase.reponer(item.productoId(), item.cantidad())
                                        .doOnSuccess(p -> log.info("Stock repuesto por Kafka productoId={} cantidad={} nuevoStock={}",
                                                item.productoId(), item.cantidad(), p.getStock())))
                                .then();
                    })
                    .onErrorResume(ex -> {
                        log.error("Error procesando evento Kafka eventId={} pedidoId={}: {}",
                                evento.eventId(), evento.pedidoId(), ex.getMessage(), ex);
                        return Mono.empty();
                    })
                    .block();
        } catch (Exception ex) {
            log.warn("Payload Kafka no parseable como PedidoCanceladoMessage: {}", payload);
        }
    }
}