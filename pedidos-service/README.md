# pedidos-service

Microservicio reactivo (**Spring WebFlux**) con la misma estructura de **Bancolombia Clean Architecture (`3.25.0`)** y **Spring Boot (`3.5.6`)** que `tienda-api`.

## 1. Pasos antes de compilar

1. Reemplaza el contenido de `E:\Proyectos\tienda-microservicios\pedidos-service\` con este ZIP.
2. Copia el Gradle Wrapper desde `tienda-api`:
   ```powershell
   cd E:\Proyectos\tienda-microservicios\pedidos-service
   Copy-Item ..\tienda-api\gradlew, ..\tienda-api\gradlew.bat .
   Copy-Item ..\tienda-api\gradle\wrapper\* .\gradle\wrapper\ -Force
   ```
3. Verifica `gradle.properties`:
   - `javaVersion=21` (si `tienda-api` usa Java 17, cámbialo a `17` y actualiza `eclipse-temurin:21-*` a `17-*` en `Dockerfile` y `deployment/Dockerfile`).
   - `springCloudVersion=2025.0.0` (confirma que coincida con la versión de Spring Cloud de `tienda-api/main.gradle` o `tienda-api/gradle.properties`).
4. Ejecuta validación de arquitectura, pruebas y build:
   ```powershell
   .\gradlew validateStructure test jacocoMergedReport build
   ```

## 2. Conectar con tu ecosistema actual

- En `api-gateway`: copia el bloque de `deployment/gateway-route.snippet.yml`.
- En `docker-compose.yml` (en la raíz de `tienda-microservicios`): copia el bloque de `deployment/docker-compose.snippet.yml`.
- Si lo ejecutas desde IntelliJ fuera de Docker, define `EUREKA_URL=http://127.0.0.1:8761/eureka/`.

## 3. Comandos útiles del plugin Bancolombia

- Generar driven adapter R2DBC para guardar pedidos en PostgreSQL:
  ```powershell
  .\gradlew generateDrivenAdapter --type=r2dbc
  ```
- Generar un nuevo caso de uso:
  ```powershell
  .\gradlew generateUseCase --name=obtenerPedido
  ```

## 4. Prueba rápida en Postman

- **Camino feliz (`201 Created`):** `POST {{base_url}}/api/pedidos` con `Authorization: Bearer {{token}}`:
  ```json
  {
    "productoId": 1,
    "cantidad": 2,
    "precioEsperado": 45.50
  }
  ```
- **Precio distinto (`409 Conflict`):** envía `"precioEsperado": 10.00`.
- **Circuit Breaker (`503 Service Unavailable`):** ejecuta `docker compose stop tienda-api` y lanza 5 peticiones seguidas.
