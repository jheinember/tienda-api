# 🎤 Banco de respuestas — "En mi proyecto lo hice así"

**Método para cada respuesta (máx. 1 minuto hablando):**
1. **Definición corta** (1 frase, sin recitar el libro).
2. **Ejemplo de MI proyecto** ("en mi API de tienda, la clase X…").
3. **Por qué importa** (qué problema evita).

Practícalas **en voz alta**, idealmente grabándote. La entrevista #8 insiste en esto: saber explicarlo con ejemplos prácticos pesa tanto como saberlo.

---

## ⭐ Ejemplo completo: "¿Cuáles son los pilares de la POO? Da ejemplos" (E1, E5)

> "Son cuatro: encapsulamiento, abstracción, herencia y polimorfismo. Te los muestro con mi proyecto, una API de tienda con Spring Boot y arquitectura limpia.
>
> **Encapsulamiento:** en mi clase `Producto` el stock es privado y no tiene setter. Solo se modifica con `descontarStock()`, que valida que no quede negativo. Así ninguna otra parte del código puede romper esa regla.
>
> **Abstracción:** el caso de uso que crea productos depende de una interfaz, `ProductoRepository`, con métodos como `guardar()` o `buscarPorId()`. No sabe si detrás hay PostgreSQL o MongoDB; solo conoce *qué* se puede hacer, no *cómo*.
>
> **Herencia:** tengo una clase abstracta `Notificacion` con lo común —destinatario, mensaje, fecha— y de ella heredan `NotificacionEmail` y `NotificacionSms`, que llaman a `super()` en su constructor.
>
> **Polimorfismo:** cuando se confirma un pedido, recorro una lista de `Notificacion` y llamo a `enviar()`. Cada una se envía a su manera sin que yo pregunte de qué tipo es. Y también tengo polimorfismo sin herencia: los métodos de pago implementan la interfaz `MetodoPago`, y el total se calcula distinto para tarjeta o para PSE."

⚠️ Herencia y la segunda parte de polimorfismo dependen de las misiones **1.2** y **1.3**. Hasta completarlas, solo puedes usar el ejemplo de `RecursoNoEncontradoException extends RuntimeException`.

---

## Fundamentos de Java

| Pregunta | Entrevistas | 📍 En mi proyecto |
|---|---|---|
| ¿Cuál es la última versión de Java / JDK? | E1, E2 | Mi proyecto usa **Java 21 (LTS)**. ⚠️ Verifica la última versión el día antes en jdk.java.net y menciona también cuál es la LTS más reciente. |
| JDK vs JRE · ¿2 herramientas para programar en Java? | E1, E2 | Compilo con el JDK (`javac` vía Gradle); el Dockerfile usa solo una imagen **JRE** porque en producción únicamente se ejecuta. |
| Clase vs objeto | E2, E6 | `Producto.java` es la clase; cada producto guardado es un objeto. |
| ¿Para qué sirve `hashCode`? | E2 | Misión 1.4 + test con `HashSet`. |
| Clase abstracta vs interfaz · ¿cuándo cada una? | E1, E2, E5 | `Notificacion` (abstracta, comparte estado) vs `MetodoPago` / `ProductoRepository` (interfaces, solo contrato). |
| ¿Qué se usa para usar los métodos de una interfaz? | E2 | `ProductoRepositoryAdapter implements ProductoRepository`. |
| Palabra clave `super` | E7 | `RecursoNoEncontradoException` y misión 1.2. |
| Sobrecarga vs sobrescritura | E8 | `programar()` / `programar(LocalDateTime)` vs `@Override enviar()`. |
| ¿Polimorfismo sin herencia? | E8 | Sí: interfaces `MetodoPago` y `ProductoRepository`. |
| ¿Qué es una annotation? | E2 | `@SpringBootApplication`, `@Entity`, `@RestController`. |
| Funcional vs imperativa · ¿desde qué versión? · lambdas y streams | E1, E2 | `ListarProductosUseCase` (misión 2.2); `orElseThrow(() -> ...)` en `ObtenerProductoUseCase`. |
| List vs Set vs Map · HashMap vs LinkedList | E1, E5 | `Carrito` con `Map` (misión 2.1). |
| Hilos: qué son, cómo se implementan, qué interfaces | E6, E7 | Notificaciones asíncronas (misión 7.1). |

## Diseño y arquitectura

| Pregunta | Entrevistas | 📍 En mi proyecto |
|---|---|---|
| Patrones de diseño que conoces (con ejemplos) | E1, E2, E5 | Adapter (`ProductoRepositoryAdapter`), Static Factory (`Producto.crear`), Strategy (`MetodoPago`), Factory (`NotificacionFactory`). |
| Principios SOLID | E1, E5 | S: cada `UseCase` una tarea · O: nuevo `MetodoPago` sin tocar los demás · L: cualquier `Notificacion` sirve donde se espera la padre · I: gateways pequeños · D: los casos de uso dependen de interfaces. |
| Monolito vs microservicio | E2 | tienda-api es un monolito modular (Clean Architecture) y ms-facturacion es un microservicio aparte, reactivo, que se comunica por WebClient y RabbitMQ. |
| Estructura básica de un proyecto Spring Boot | E5 | Las carpetas del scaffold: `applications`, `domain`, `infrastructure`, `deployment`. |
| Arquitectura de paquetes para trabajar con BD | E6 | `model/gateways` (interfaz) → `driven-adapters/jpa-repository` (Entity + JpaRepository + Adapter). |
| Recorrido de capas al dar de alta un registro | E7 | Controller → DTO → UseCase → Gateway → Adapter → Entity → BD. |
| DER vs diagrama de clases · tipos de UML | E1 | `docs/diagramas/` (misión 4.5). |

## Spring

| Pregunta | Entrevistas | 📍 En mi proyecto |
|---|---|---|
| Spring vs Spring Boot | E1, E6 | `MainApplication.java` (comentario). |
| Inyección de dependencias en Spring Boot | E7 | Constructores de los `UseCase` + `UseCasesConfig`. |
| `@Controller` vs `@RestController` | E6 | `ProductoController`. |
| `@RequestParam` vs `@PathVariable` vs `@RequestBody` | E8 | `ProductoController` + misión 2.2. |
| properties vs yml · qué es clave en ese archivo | E5, E6 | `application.yaml` + perfiles (misión 4.1). |
| ¿Qué son los DTO? ¿Varias clases en uno? | E7 | `CrearProductoRequest`, `ProductoResponse`, `PedidoResponse` (misión 3.3). |

## API, BD y seguridad

| Pregunta | Entrevistas | 📍 En mi proyecto |
|---|---|---|
| 4 métodos HTTP | E7 | CRUD de productos (misión 3.1). |
| ¿Qué status code en cada caso? · 401 vs 403 | E6, E8 | `GlobalExceptionHandler` (misión 3.4) + nivel 6. |
| Probar backend sin frontend | E1 | `docs/requests.http` / Postman / Swagger (misión 3.2). |
| ¿Qué SGBD usaste? ¿Conexiones? | E1 | H2 → PostgreSQL con Docker (misión 4.1). |
| ORM · Hibernate | E6, E7 | `ProductoData` + sus comentarios: JPA/Hibernate es un ORM completo y bloqueante; R2DBC es reactivo y no es un ORM completo. |
| Consultas, subconsultas, relaciones | E1 | Misiones 4.2 y 4.4. |
| ¿Borrado físico o lógico? | E7 | Misión 4.3. |
| Autenticación vs autorización · Spring Security · roles · token firmado | E5, E7 | Nivel 6. |
| Webhook · webhook vs WebSocket | E7, E8 | Misión 8.1. |
| Kafka · síncrono vs asíncrono · RabbitMQ/OpenFeign/Kafka | E7, E8 | Misiones 8.2 y 8.3; ms-facturacion R2 (WebClient) y R3 (RabbitMQ). |
| Eureka y qué pasa si se cae | E8 | ms-facturacion R6. |

## Testing, Git y deploy

| Pregunta | Entrevistas | 📍 En mi proyecto |
|---|---|---|
| Test unitario vs integración · herramientas | E7 | `CrearProductoUseCaseTest` (Mockito) + misión 5.2. |
| ¿Por qué tests si uso CI/CD? | E7 | Misión 9.3: el pipeline no despliega si un test falla. |
| ¿Cómo volver un commit atrás? | E1 | Misión 9.1. |
| Pasos de un deploy · antes de producción | E1, E2, E5 | Build → tests → imagen Docker → deploy (misiones 9.2–9.3). |
| CI/CD · siglas · pipeline | E6 | `.github/workflows/ci.yml`. |
| ¿Qué asegura que un deploy salga bien en cualquier ambiente? | E7 | Docker (`deployment/Dockerfile`). |
| Metodologías ágiles | E1 | Tablero del proyecto (misión 9.4). |

## Reactivo y nube (vacante Pragma)

| Pregunta | Fuente | 📍 En mi proyecto |
|---|---|---|
| Mono vs Flux · ¿cuándo se ejecuta un flujo reactivo? | Pragma | `FacturaRepository`, `ConsultarFacturaUseCase` (ms-facturacion). |
| `map` vs `flatMap` · `switchIfEmpty` · `zip` | Pragma | `ConsultarFacturaUseCase` + misión R2.2. |
| ¿Cómo pruebas código reactivo? | Pragma | `ConsultarFacturaUseCaseTest` con StepVerifier. |
| JPA vs R2DBC | Pragma | `ProductoData` (comentario `📌 JPA/Hibernate vs R2DBC`). |
| ¿Qué haces con código bloqueante en WebFlux? | Pragma | Misión R2.4 (`boundedElastic`). |
| ¿Cómo haces un sistema tolerante a fallos? | Pragma | Misiones R4.1–R4.4 (timeout, retry, circuit breaker, DLQ). |
| Terraform · SDK de AWS · regiones, AZ, roles, políticas | Pragma | Misiones R5.1–R5.3 con Floci. |

## IA

| Pregunta | Entrevistas | 📍 En mi proyecto |
|---|---|---|
| IA en un proyecto (Spring AI) | E5 | Misión 11.1. |
| ¿Cómo usas la IA a diario? | E5, E7 | `docs/USO-DE-IA.md` (misión 11.2). |
| Asistentes vs agentes · ¿basta con que pase los tests? · seguridad del código IA | E8 | Bitácora de IA: qué corregiste y cómo lo verificaste. |

---

## 🙋 Preguntas personales (prepáralas también con este proyecto)

| Pregunta | Entrevistas | Guion |
|---|---|---|
| ¿Cuál es tu background? Formación | E2, E5, E6, E7 | Ingeniero de Sistemas → backend Java → este proyecto. |
| ¿Proyecto más relevante / desafiante? ¿Tecnologías? | E1, E2 | Elige uno (este o uno real de tu trabajo). Usa **situación → reto → qué hiciste → resultado**. |
| ¿Qué te llevó a este puesto? ¿Te sientes preparado? | E2 | Conecta lo que pide la vacante con misiones que ya hiciste. |
| Escenarios ("¿qué harías si…?") | E2 | Piensa en voz alta: preguntar, priorizar, proponer, validar. |
| Pregunta tuya al final | E7 | "¿Qué tendría que lograr en los primeros meses para que consideren que fui un acierto?" |
