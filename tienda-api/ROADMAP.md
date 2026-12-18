# 🗺️ ROADMAP — Misiones de Tienda API

Cada misión agrega una funcionalidad real al proyecto **y** te prepara para preguntas concretas de las entrevistas de TodoCode.
La referencia `(E#)` indica en qué entrevista apareció la pregunta.

**Regla de oro:** cuando termines una misión, ve a `docs/RESPUESTAS-ENTREVISTA.md` y escribe tu respuesta **en voz alta y luego por escrito**, usando tu propio código como ejemplo. Si no puedes explicarlo con tu código, la misión no está terminada.

Marca `[x]` al completar. Haz **un commit por misión** (ej: `feat(mision-2.2): filtrar productos con streams`).

---

## Dominio del proyecto

Una tienda online: **Productos → Pedidos → Facturación → Notificaciones**. Se eligió porque la entrevista #7 pregunta literalmente por *Stock, Facturación y Notificación con Kafka* y la #5 por *filtrar una lista de productos*.

---

## ✅ Nivel 0 — Base (ya resuelto, estúdialo)

Caso completo y **reactivo** (WebFlux + R2DBC): **crear y consultar un producto**, pasando por todas las capas.

- [x] Estructura de carpetas del scaffold (app-service, model, usecase, driven-adapters, entry-points)
- [x] `POST /api/productos` y `GET /api/productos/{id}`
- [x] Inyección de dependencias por constructor + `UseCasesConfig`
- [x] Manejo de 404 con `@RestControllerAdvice`
- [x] Test unitario con Mockito + **StepVerifier** (`CrearProductoUseCaseTest`)

**Tu tarea en este nivel:** recorre el código siguiendo el camino de un `POST` desde el controller hasta la BD, leyendo los comentarios `📌 ENTREVISTA`. Luego dibuja ese recorrido en papel.

Preguntas que ya puedes responder: Mono vs Flux, `map` vs `flatMap`, por qué `Mono.fromCallable` (Pragma), estructura de un proyecto Spring Boot (E5), recorrido de capas al dar de alta (E7), arquitectura de paquetes para BD (E6), inyección de dependencias (E7), `@Controller` vs `@RestController` (E6), Spring vs Spring Boot (E1, E6), qué es una annotation (E2), properties vs yml (E6), clase vs objeto (E2, E6), monolito vs microservicio (E2).

---

## 🧱 Nivel 1 — POO en el dominio

### [ ] 1.1 Categoría como `enum`
Cambia `categoria` de `String` a un `enum Categoria` (TECNOLOGIA, HOGAR, ROPA...).
📍 `domain/model/.../producto/Categoria.java`
❓ Encapsulamiento / tipado fuerte.

### [ ] 1.2 Notificaciones: clase abstracta + herencia + polimorfismo
Completa `Notificacion` (abstracta) y crea `NotificacionEmail` y `NotificacionSms`.
- Atributos comunes en la padre; `enviar()` abstracto; constructores hijos con `super(...)`.
- Sobrescribe `toString()` en las hijas (`@Override`).
- Agrega en la padre un método sobrecargado: `programar()` y `programar(LocalDateTime cuando)`.

📍 `domain/model/.../notificacion/`
❓ Pilares de la POO con ejemplo (E1, E5) · clase abstracta vs interfaz (E1, E2, E5) · palabra clave `super` (E7) · sobrecarga vs sobrescritura (E8)

### [ ] 1.3 Métodos de pago: interfaz + polimorfismo SIN herencia
Crea `interface MetodoPago { BigDecimal calcularTotal(BigDecimal subtotal); }` con implementaciones `PagoTarjeta` (recargo 3%), `PagoPse`, `PagoContraentrega`.
📍 `domain/model/.../pago/`
❓ ¿Puede existir polimorfismo sin herencia? (E8) · patrón **Strategy** (E1, E2, E5)

### [ ] 1.4 `equals` y `hashCode`
Sobrescribe ambos en `Producto` usando el `id`. Escribe un test que meta dos objetos con el mismo id en un `HashSet` — con y sin tu implementación — y observa la diferencia.
❓ ¿Para qué sirve `hashCode`? (E2)

### [ ] 1.5 Patrón Factory
Crea `NotificacionFactory.crear(TipoNotificacion tipo, ...)` que devuelva la subclase correcta.
❓ ¿Qué patrones de diseño conoces? Da ejemplos (E1, E2, E5). Al terminar podrás nombrar 4 **de tu propio código**: Adapter, Strategy, Factory, Builder/Static Factory.

---

## 🔁 Nivel 2 — Colecciones y programación funcional

### [ ] 2.1 Carrito de compras
`Carrito` con un `Map<Long, Integer>` (idProducto → cantidad). Métodos: agregar, quitar, total de unidades.
❓ List vs Set vs Map (E5) · HashMap vs LinkedList (E1)

### [ ] 2.2 Listar y filtrar productos con Streams
`ListarProductosUseCase.ejecutar(categoria, precioMin, precioMax, soloConStock)` usando `stream().filter(...).sorted(...).toList()`.
Endpoint: `GET /api/productos?categoria=TECNOLOGIA&precioMax=200000` con `@RequestParam(required = false)`.
❓ ¿Cómo filtrarías una lista de productos? (E5) · programación funcional vs imperativa (E1, E2) · lambdas y streams (E2) · ¿desde qué versión de Java? (E1) · `@RequestParam` vs `@PathVariable` vs `@RequestBody` (E8)

**Extra:** escribe el mismo filtro con un `for` clásico (imperativo) en un test, y compara.

---

## 🌐 Nivel 3 — API REST completa

### [ ] 3.1 CRUD con los 4 métodos HTTP
`PUT /api/productos/{id}` y `PATCH /api/productos/{id}/stock`.
❓ Los 4 métodos HTTP más usados (E7) · diferencia PUT vs PATCH

### [ ] 3.2 Probar sin frontend
Crea `docs/requests.http` (o una colección de Postman) con todas las peticiones. Opcional: agrega Swagger con `springdoc-openapi`.
❓ ¿Cómo haces pruebas de backend si no tienes frontend? (E1)

### [ ] 3.3 Pedidos y un DTO que combina varias clases
Entidades `Cliente`, `Pedido`, `DetallePedido`. Caso de uso `CrearPedidoUseCase` que **descuenta stock** usando `Producto.descontarStock()`.
`PedidoResponse` combina cliente + detalle de productos + total.
❓ ¿Qué son los DTO? ¿Puedo combinar datos de varias clases en un DTO? (E7)

### [ ] 3.4 Manejo de errores completo
En `GlobalExceptionHandler`: `ReglaNegocioException`, `WebExchangeBindException` (400, es lo que lanza `@Valid` en WebFlux) y `Exception` (500).
Organiza las excepciones en una jerarquía (una madre de negocio y una de "no encontrado", como en ms-facturacion) y usa un `ErrorResponse` con métodos de fábrica y mensajes en constantes.
📎 CrediYa: `model/exceptions/**`, `ErrorResponse`, `ErrorValidationMessage` (ver `../docs/REFERENCIA-CREDIYA.md`, puntos 1, 3 y 4; y las fallas 1 y 2 para no repetirlas)
❓ ¿Qué status code devolver en cada caso? (E6)

### [ ] 3.5 Correlation ID
Un filtro que agregue `X-Correlation-ID` a cada respuesta y lo ponga en los logs (MDC). Lo necesitarás para la misión R2.3 de ms-facturacion.
📎 CrediYa: `CorrelationWebFilter`, `logback-spring.xml` (allá es reactivo; aquí usa un `OncePerRequestFilter`)

---

## 🗄️ Nivel 4 — Base de datos

### [ ] 4.1 PostgreSQL con Docker + perfiles
Usa el PostgreSQL del `docker-compose.yml` de la raíz (crea una BD `tienda_db`), perfiles `dev` (H2) y `prod` (Postgres), credenciales por variables de entorno (`.env`).
Cambia `io.r2dbc:r2dbc-h2` por `org.postgresql:r2dbc-postgresql` y la URL a `r2dbc:postgresql://...`.
❓ ¿Qué SGBD usaste? ¿Qué conexiones hiciste? (E1) · ¿Qué es clave en application.properties? (E5)

### [ ] 4.2 Relaciones entre tablas (sin ORM)
Tablas `clientes`, `pedidos` y `detalle_pedido` con llaves foráneas. R2DBC **no** tiene `@ManyToOne` ni `@OneToMany`: arma el pedido completo tú mismo, con un `JOIN` en `@Query` o con `flatMap` + `collectList()` para traer los detalles.
❓ Relaciones entre tablas (E1) · ¿Qué es un ORM? (E6) · Hibernate: ¿qué es y de qué tecnología? (E7)
💡 Gran respuesta de entrevista: "JPA/Hibernate es un ORM completo que arma las relaciones por mí, pero es bloqueante. Como mi servicio es reactivo uso R2DBC, que no es un ORM completo, así que las relaciones las armo yo con SQL y operadores."

### [ ] 4.3 Borrado lógico
`DELETE /api/productos/{id}` → marca `activo = false` y responde **204**. Los listados no muestran inactivos.
❓ ¿Es correcto eliminar un registro de forma física? (E7)

### [ ] 4.4 Consultas y subconsultas
Con `@Query` (SQL nativo; R2DBC no tiene JPQL): (a) productos que nunca se han vendido (subconsulta `NOT IN` / `NOT EXISTS`); (b) top 5 más vendidos (`JOIN` + `GROUP BY`).
❓ ¿Sabes hacer consultas, subconsultas, relaciones? (E1)

### [ ] 4.5 Diagramas
En `docs/diagramas/`: un **DER** de las tablas y un **diagrama de clases** del dominio (draw.io o PlantUML). Nota cómo `Producto` y `ProductoData` aparecen en uno y otro.
❓ DER vs diagrama de clases (E1) · ¿Qué tipos de UML existen? (E1)

### [ ] 4.6 Migraciones con Flyway
Reemplaza `schema.sql` por `db/migration/V1__...sql`. Flyway usa JDBC aunque la app use R2DBC: necesitas el driver JDBC y `spring.flyway.url`. ❓ "¿Cómo versionas los cambios de la BD?"
📎 CrediYa: `resources/db/migration/**`

---

## 🧪 Nivel 5 — Testing

### [ ] 5.1 Tests unitarios de todos los casos de uso (Mockito)
### [ ] 5.2 Test de integración
`@SpringBootTest` + `WebTestClient` que haga un `POST` y luego un `GET` real contra H2. Opcional: Testcontainers con PostgreSQL.
### [ ] 5.3 Cobertura
`./gradlew test jacocoTestReport` y revisa el reporte HTML. Meta: >80% en `usecase`.

❓ Test unitario vs integración, ¿cuándo cada uno? (E7) · ¿Qué herramientas? (E7) · ¿Por qué tests si uso CI/CD? (E7)

---

## 🔐 Nivel 6 — Seguridad

### [ ] 6.1 Login con JWT
Spring Security + endpoint `POST /api/auth/login` que devuelve un JWT **firmado**.
### [ ] 6.2 Roles y permisos
`ADMIN` crea/edita/borra productos; `CLIENTE` solo consulta y crea pedidos. Verifica que respondes **401** sin token y **403** con rol equivocado.

📎 CrediYa: `SecurityFilterConfig`, `JwtProviderAdapter` (también es reactivo: `SecurityWebFilterChain` + `ReactiveAuthenticationManager`, igual que vas a necesitar aquí). Ojo con sus fallas 1 y 8: devuelve 401 donde va 403, y usa una versión vieja de jjwt.

❓ Autenticación vs autorización (E5) · ¿Cómo lo implementarías con Spring Security? (E5) · roles y permisos en caso práctico (E7) · token firmado vs no firmado (E5) · 401 vs 403 (E8)

---

## 🧵 Nivel 7 — Concurrencia

### [ ] 7.1 Enviar notificaciones en otro hilo
Al crear un pedido, envía la notificación sin bloquear la respuesta.
- Primero en Java "puro" (en un test o un `main` aparte): `Thread` + `Runnable`, `ExecutorService` + `Callable`, `CompletableFuture`. Son las preguntas clásicas de hilos.
- Luego en la app reactiva: `notificar(...).subscribeOn(Schedulers.boundedElastic()).subscribe()` (dispara y olvida) o `Mono.when(...)` para esperar varias tareas en paralelo.
❓ ¿Qué son los hilos? ¿Cómo se implementan? ¿Qué interfaces se implementan? (E6, E7) — `Runnable`, `Callable`, `Thread`

---

## 📨 Nivel 8 — Integraciones y eventos

### [ ] 8.1 Pedido pagado (vía ms-pagos)
El webhook de la pasarela ahora vive en **ms-pagos** (su misión P5). Aquí solo consumes el evento `PagoAprobado` y pasas el pedido a `PAGADO` (misión P6 de ms-pagos).
❓ ¿Qué es un webhook? (E7) · webhook vs WebSocket (E8)

### [ ] 8.2 Publicar `PedidoCreado` en RabbitMQ
Al crear un pedido, tienda-api publica el evento. **ms-facturacion** lo consume y genera la factura (misiones R3.1 y R3.2 de `../ms-facturacion/ROADMAP.md`).
📍 Productor en `driven-adapters/` (async event bus del scaffold o Spring AMQP).
❓ Síncrono vs asíncrono (E8) · RabbitMQ vs OpenFeign vs Kafka (E8)

### [ ] 8.3 Kafka (teoría + opcional)
Escribe en `docs/` cómo resolverías Stock + Facturación + Notificación con Kafka (un tópico, tres grupos de consumidores) y en qué se diferencia de RabbitMQ.
❓ ¿Qué conoces de Kafka? (E7) · Stock + Facturación + Notificación con Kafka (E7)

---

## 🚀 Nivel 9 — Git, deploy y CI/CD

### [ ] 9.1 Git: deshacer commits
En una rama de práctica: haz un commit malo y deshazlo con `git revert` (ya publicado) y con `git reset --soft/--hard` (local). Escribe la diferencia.
❓ ¿Cómo volver un commit atrás? (E1)

### [x] 9.2 Docker multi-etapa
Ya resuelto: `deployment/Dockerfile` compila dentro de Docker y corre sin root, y tienda-api está en el `docker-compose.yml` de la raíz (perfil `apps`).
Tu tarea: léelo hasta poder explicar cada línea, y cuando pases a PostgreSQL (paso 5.2) agrega sus variables `DB_*` y `depends_on` en el compose.

### [ ] 9.3 Pipeline de CI/CD
`.github/workflows/ci.yml`: en cada push → compilar, correr tests, construir imagen Docker. Si un test falla, el pipeline se detiene.
❓ ¿Qué es CI/CD? ¿Qué significan las siglas? ¿Qué es un pipeline? (E6) · pasos para armar un deploy (E1, E2) · ¿qué proceso hay antes de llevar a producción? (E5)

### [ ] 9.4 Gestión ágil del proyecto
Crea un tablero en GitHub Projects con estas misiones como issues. Trabaja en "sprints" de una semana.
❓ ¿Qué metodologías ágiles conoces? (E1)

---

## 🧩 Nivel 10 — Microservicios

Ya no es opcional: el segundo microservicio es **ms-facturacion** (reactivo). Sigue su ROADMAP en `../ms-facturacion/ROADMAP.md`.
Comunicación síncrona (WebClient, R2), asíncrona (RabbitMQ, R3), tolerancia a fallos (R4), Floci y Terraform (R5) y Eureka (R6).
❓ Monolito vs microservicio (E2) · ¿Qué es Eureka? ¿Qué pasa si se cae? (E8)

---

## 🤖 Nivel 11 — IA

### [ ] 11.1 Spring AI
Endpoint que genera la descripción de un producto a partir de su nombre y categoría.
### [ ] 11.2 Bitácora de IA
En `docs/USO-DE-IA.md`, registra cuándo usaste IA en este proyecto, qué te generó, qué tuviste que corregir y cómo lo verificaste.

❓ ¿Cómo incorporarías IA en un proyecto? (E5) · ¿Cómo usas la IA en tu día a día? (E5, E7) · asistentes vs agentes (E8) · ¿alcanza con que el código de IA pase los tests? (E8) · ¿cómo revisar la seguridad del código generado por IA? (E8)
