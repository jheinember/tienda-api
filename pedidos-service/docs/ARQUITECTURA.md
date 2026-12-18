# Arquitectura de `pedidos-service`

Microservicio reactivo (**Spring WebFlux**) generado con la estructura exacta del plugin **Bancolombia Clean Architecture (`3.25.0`)** sobre **Spring Boot `3.5.6`**.

## Capas

| Módulo | Responsabilidad |
| :--- | :--- |
| `applications/app-service` | Arranque de Spring Boot, Eureka Client, `UseCasesConfig` y `application.yaml`. |
| `domain/model` | Modelos puros (`Producto`, `Pedido`), excepción (`NegocioPedidoException`) y puerto (`ProductoGateway`). |
| `domain/usecase` | Lógica de negocio (`CrearPedidoUseCase`), sin dependencias de Spring Web ni `WebClient`. |
| `infrastructure/driven-adapters/rest-consumer` | `TiendaRestConsumer` usando `@LoadBalanced WebClient.Builder` + Resilience4j Circuit Breaker hacia `http://TIENDA-API`. |
| `infrastructure/entry-points/reactive-web` | `PedidoController` exponiendo `POST /api/pedidos` con validación (`@Valid`) y propagación de `Authorization`. |
| `infrastructure/helpers` | Carpeta reservada para utilidades transversales futuras. |

## Flujo de creación de pedido

1. `POST /api/pedidos` entra por `api-gateway` (`8090`) hacia `lb://PEDIDOS-SERVICE` (`8083`).
2. `PedidoController` lee el header `Authorization: Bearer <token>` y delega en `CrearPedidoUseCase`.
3. `TiendaRestConsumer` llama `GET http://TIENDA-API/api/productos/{id}` reenviando el JWT.
4. El caso de uso valida precio (`compareTo`) y stock disponible; si falla responde `409 Conflict` sin abrir el Circuit Breaker.
5. Si es válido, llama `PATCH http://TIENDA-API/api/productos/{id}/descontar-stock` y devuelve el `Pedido` confirmado (`201 Created`).
6. Si `TIENDA-API` cae, tarda más de 3s o responde `5xx`, el Circuit Breaker (`tiendaApi`) aplica fallback y devuelve `503 Service Unavailable`.
