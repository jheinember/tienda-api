# Tienda API — Proyecto de práctica para entrevistas Java Jr

API REST **reactiva** con **Spring Boot 3 + WebFlux + R2DBC + Java 21**, organizada con la estructura del
[Scaffold Clean Architecture de Bancolombia](https://bancolombia.github.io/scaffold-clean-architecture/).
Se construye por **misiones**: cada una agrega funcionalidad y prepara preguntas reales de entrevistas técnicas.

- 🗺️ **[ROADMAP.md](ROADMAP.md)**: las misiones, en orden.
- 🎤 **[docs/RESPUESTAS-ENTREVISTA.md](docs/RESPUESTAS-ENTREVISTA.md)**: cada pregunta de entrevista y dónde está la respuesta en este código.

## Estructura

```
tienda-api/
├── applications/app-service        → arranque (MainApplication), config, application.yaml
├── domain/
│   ├── model                       → entidades de negocio + gateways (interfaces). Java puro + Reactor.
│   └── usecase                     → casos de uso (lógica de la aplicación). Java puro + Reactor.
├── infrastructure/
│   ├── driven-adapters/r2dbc-repository → implementación de los gateways con R2DBC
│   ├── entry-points/reactive-web        → controladores WebFlux, DTOs, manejo de errores
│   └── helpers                        → utilidades compartidas (vacío por ahora)
├── deployment/Dockerfile           → multi-etapa, usuario sin privilegios
└── docs/
```

**Regla de dependencias:** `infrastructure` → `domain`. Nunca al revés. El dominio no importa nada de Spring.

## Requisitos

Instalación de Java 21 y Docker: ver el **README de la raíz** (`../README.md`).
tienda-api no necesita Docker para arrancar (usa H2 en memoria); Docker entra desde el nivel 4.

## Correr el proyecto

```bash
chmod +x gradlew           # solo la primera vez
./gradlew build            # compila y corre los tests
./gradlew :app-service:bootRun
```

Prueba (en otra terminal):

```bash
# Crear
curl -i -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Teclado mecánico","categoria":"Tecnologia","precio":150000,"stock":10}'

# Consultar
curl -i http://localhost:8080/api/productos/1

# No existe -> 404
curl -i http://localhost:8080/api/productos/99
```

La base de datos es H2 en memoria: se borra cada vez que reinicias la app.

## Usar el plugin del scaffold

El plugin ya está declarado en `build.gradle`, así que puedes generar piezas nuevas con sus comandos. Algunos ejemplos:

```bash
./gradlew tasks --all                           # ver todos los comandos (busca generateModel, generateUseCase, gda, gep...)
./gradlew generateModel --name=Pedido           # crea el modelo + su gateway
./gradlew generateUseCase --name=CrearPedido
```

Revisa siempre lo que genera y ajústalo a tu estilo. Si el plugin da problemas de versión, comenta su línea en `build.gradle`: el proyecto compila igual sin él.

## Cómo trabajar

El flujo de ramas, commits y misiones está en el **README de la raíz** (`../README.md`, sección "Cómo trabajar las misiones").
