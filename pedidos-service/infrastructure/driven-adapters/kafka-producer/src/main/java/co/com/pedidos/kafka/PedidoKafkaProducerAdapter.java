package co.com.pedidos.kafka;

import co.com.pedidos.model.pedido.PedidoCanceladoEvent;
import co.com.pedidos.model.pedido.gateways.PedidoEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PedidoKafkaProducerAdapter implements PedidoEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PedidoKafkaProducerAdapter.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public PedidoKafkaProducerAdapter(KafkaTemplate<String, String> kafkaTemplate,
                                      ObjectMapper objectMapper,
                                      @Value("${app.kafka.topics.pedidos-eventos:pedidos.eventos}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Override
    public Mono<Void> publicarCancelacion(PedidoCanceladoEvent event) {
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event))
                .flatMap(payload -> Mono.fromFuture(
                        kafkaTemplate.send(topic, String.valueOf(event.pedidoId()), payload)
                ))
                .doOnSuccess(res -> log.info("Evento PedidoCancelado publicado en {} para pedidoId={}",
                        topic, event.pedidoId()))
                .doOnError(ex -> log.warn("Error publicando PedidoCancelado en Kafka para pedidoId={}: {}",
                        event.pedidoId(), ex.getMessage()))
                .then();
    }
}