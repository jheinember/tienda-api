package co.com.tienda.r2dbc.producto.notification;

import co.com.tienda.model.notificacion.gateways.NotificacionGateway;
import co.com.tienda.model.producto.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * DRIVEN ADAPTER DE NOTIFICACIONES:
 * Implementa NotificacionGateway de forma no bloqueante usando Mono.fromRunnable(...).
 * En producción este adaptador puede reemplazarse por un productor de Kafka o SES
 * sin tocar una sola línea del dominio ni de los casos de uso.
 */
@Component
public class NotificacionLogAdapter implements NotificacionGateway {

    private static final Logger log = LoggerFactory.getLogger(NotificacionLogAdapter.class);

    @Override
    public Mono<Void> notificarStockBajo(Producto producto) {
        return Mono.fromRunnable(() ->
                log.warn("🚨 [ALERTA DE INVENTARIO] Stock bajo para '{}' (ID: {}): quedan {} unidades.",
                        producto.getNombre(), producto.getId(), producto.getStock())
        );
    }
}