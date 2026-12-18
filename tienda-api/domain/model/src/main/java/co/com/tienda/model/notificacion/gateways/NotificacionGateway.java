package co.com.tienda.model.notificacion.gateways;

import co.com.tienda.model.producto.Producto;
import reactor.core.publisher.Mono;

/**
 * GATEWAY DE NOTIFICACIONES (Puerto de Salida):
 * El dominio declara QUÉ necesita notificar, sin saber si saldrá por consola,
 * correo electrónico, Kafka o RabbitMQ.
 */
public interface NotificacionGateway {

    Mono<Void> notificarStockBajo(Producto producto);
}