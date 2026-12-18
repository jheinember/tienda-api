# Roadmap `pedidos-service`

- [x] Estructura base Bancolombia Clean Architecture `3.25.0` + Spring Boot `3.5.6`
- [x] `CrearPedidoUseCase` con validación de precio y stock
- [x] `TiendaRestConsumer` (`@LoadBalanced WebClient.Builder` + Eureka + Resilience4j Circuit Breaker)
- [x] `PedidoController` (`POST /api/pedidos`) propagando JWT
- [x] Pruebas unitarias base en `CrearPedidoUseCaseTest`
- [ ] Agregar driven adapter R2DBC + PostgreSQL (`./gradlew generateDrivenAdapter --type=r2dbc`) para persistir pedidos
- [ ] Agregar `GET /api/pedidos` y `GET /api/pedidos/{id}`
- [ ] Manejar eventos asíncronos (SQS / RabbitMQ) al confirmar pedido
- [ ] Documentar carpeta `03 - Pedidos Service` en Postman
