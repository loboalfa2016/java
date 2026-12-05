# Productos API

API REST desarrollada con **Spring Boot 3.5.6** y **Java 25** para la gestión de productos e imágenes, implementada siguiendo **Arquitectura Hexagonal (Puertos y Adaptadores)** con persistencia en **PostgreSQL** y almacenamiento de archivos en **Azure Blob Storage**.

---

## Tabla de Contenidos

- [Tecnologías](#tecnologías)
- [Arquitectura y Estructura del Proyecto](#arquitectura-y-estructura-del-proyecto)
- [Flujo del Programa](#flujo-del-programa)
  - [1. Arranque e Inyección de Dependencias](#1-arranque-e-inyección-de-dependencias)
  - [2. Flujo General de una Petición HTTP](#2-flujo-general-de-una-petición-http)
  - [3. Flujos Detallados por Operación](#3-flujos-detallados-por-operación)
  - [4. Diagrama de Secuencia: Subida de Imagen](#4-diagrama-de-secuencia-subida-de-imagen)
  - [5. Manejo Centralizado de Errores](#5-manejo-centralizado-de-errores)
- [Endpoints de la API](#endpoints-de-la-api)
- [Variables de Entorno y Configuración](#variables-de-entorno-y-configuración)
- [Cómo Ejecutar el Proyecto](#cómo-ejecutar-el-proyecto)
- [Pruebas](#pruebas)

---

## Tecnologías

- **Java 25** & **Maven**
- **Spring Boot 3.5.6** (Spring Web, Spring Data JPA)
- **PostgreSQL 16** (base de datos relacional)
- **Azure Storage Blob SDK (`12.29.1`)** (almacenamiento de imágenes)
- **SpringDoc OpenAPI (`2.8.13`)** (documentación interactiva Swagger UI)
- **Docker** y **Docker Compose**
- **JUnit 5**, **Mockito** y **H2** (pruebas unitarias e integración)

---

## Arquitectura y Estructura del Proyecto

El proyecto separa la lógica de negocio de los detalles técnicos mediante **Arquitectura Hexagonal**:

```text
productos-api/
├── docker/
│   ├── Dockerfile                  # Imagen basada en eclipse-temurin:25
│   └── docker-compose.yml          # Orquestación de PostgreSQL + API
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/reto/productos/
    │   │   ├── ProductosApiApplication.java               # Punto de entrada Spring Boot
    │   │   ├── domain/                                    # Núcleo del negocio (sin dependencias de framework)
    │   │   │   ├── model/Producto.java                    # Entidad de dominio, enum EstadoProducto y validaciones
    │   │   │   └── exception/
    │   │   │       ├── ProductoNoEncontradoException.java
    │   │   │       └── ReglaNegocioException.java
    │   │   ├── application/                               # Casos de uso y contratos (puertos)
    │   │   │   ├── port/in/GestionProductoUseCase.java    # Puerto de entrada
    │   │   │   ├── port/out/ProductoRepositoryPort.java   # Puerto de salida (persistencia)
    │   │   │   ├── port/out/ImagenStoragePort.java        # Puerto de salida (almacenamiento de imágenes)
    │   │   │   └── usecase/ProductoUseCase.java           # Orquestación de reglas de negocio
    │   │   └── infrastructure/                            # Adaptadores y configuración externa
    │   │       ├── config/BeanConfig.java                 # Ensamblaje manual de beans y adaptadores
    │   │       ├── web/                                   # Adaptador de entrada REST
    │   │       │   ├── controller/ProductoController.java
    │   │       │   ├── dto/ProductoRequest.java
    │   │       │   ├── dto/ProductoResponse.java
    │   │       │   ├── mapper/ProductoWebMapper.java
    │   │       │   └── exception/GlobalExceptionHandler.java
    │   │       ├── persistence/                           # Adaptador de salida JPA / PostgreSQL
    │   │       │   ├── adapter/ProductoPersistenceAdapter.java
    │   │       │   ├── entity/ProductoJpaEntity.java
    │   │       │   ├── mapper/ProductoPersistenceMapper.java
    │   │       │   └── repository/SpringDataProductoRepository.java
    │   │       └── storage/                               # Adaptador de salida Azure Blob Storage
    │   │           ├── adapter/AzureBlobStorageAdapter.java
    │   │           └── config/AzureBlobStorageProperties.java
    │   └── resources/application.yml
    └── test/                                              # Pruebas unitarias y de integración
```

---

## Flujo del Programa

### 1. Arranque e Inyección de Dependencias

1. `ProductosApiApplication` inicia el contexto de Spring Boot en el puerto configurado (`SERVER_PORT`, por defecto `8080`).
2. `BeanConfig` registra y conecta explícitamente las capas manteniendo el dominio y los casos de uso desacoplados de Spring:
   - Crea `ProductoPersistenceMapper` y `ProductoWebMapper`.
   - Conecta `ProductoRepositoryPort` a `ProductoPersistenceAdapter` (respaldado por `SpringDataProductoRepository` sobre PostgreSQL).
   - Carga `AzureBlobStorageProperties` con el prefijo `azure.storage` y construye `AzureBlobStorageAdapter` como implementación de `ImagenStoragePort`. Al inicializarse, valida la cadena de conexión y el nombre del contenedor, y **crea automáticamente el contenedor en Azure si aún no existe**.
   - Inyecta ambos puertos de salida en `ProductoUseCase`, expuesto mediante el puerto de entrada `GestionProductoUseCase`.
3. Hibernate (`spring.jpa.hibernate.ddl-auto=update`) sincroniza automáticamente la tabla `productos` en PostgreSQL a partir de `ProductoJpaEntity`.

### 2. Flujo General de una Petición HTTP

```mermaid
flowchart LR
    Cliente["Cliente HTTP / Swagger UI"] --> Controller["ProductoController\n(/api/productos)"]
    Controller --> WebMapper["ProductoWebMapper\n(DTO <-> Dominio)"]
    Controller --> UseCase["GestionProductoUseCase\n(ProductoUseCase)"]
    UseCase --> Domain["Producto\n(Validación de reglas)"]
    UseCase --> RepoPort["ProductoRepositoryPort"]
    UseCase --> StoragePort["ImagenStoragePort"]

    RepoPort --> JpaAdapter["ProductoPersistenceAdapter"]
    JpaAdapter --> PersistenceMapper["ProductoPersistenceMapper"]
    JpaAdapter --> SpringRepo["SpringDataProductoRepository"]
    SpringRepo --> DB[("PostgreSQL\nTabla: productos")]

    StoragePort --> AzureAdapter["AzureBlobStorageAdapter"]
    AzureAdapter --> Azure[("Azure Blob Storage\nContenedor de imágenes")]

    UseCase -. "Excepciones de dominio" .-> ErrorHandler["GlobalExceptionHandler"]
    ErrorHandler -. "JSON 400 / 404" .-> Cliente
```

Cada petición recorre siempre el mismo patrón:
1. **Entrada (`infrastructure.web`)**: `ProductoController` recibe la petición HTTP (JSON o `multipart/form-data`) y traduce los DTOs al modelo de dominio mediante `ProductoWebMapper`.
2. **Caso de uso (`application`)**: `ProductoUseCase` ejecuta la lógica de negocio, invoca validaciones del dominio y coordina los puertos de salida.
3. **Dominio (`domain`)**: `Producto.validarReglas()` garantiza la integridad del modelo antes de persistir cambios.
4. **Salida (`infrastructure.persistence` / `infrastructure.storage`)**:
   - `ProductoPersistenceAdapter` convierte `Producto` a `ProductoJpaEntity` y opera contra PostgreSQL.
   - `AzureBlobStorageAdapter` sube, descarga o elimina los blobs de imágenes en Azure Blob Storage.
5. **Respuesta**: El controlador transforma el `Producto` resultante a `ProductoResponse` y responde con el código HTTP correspondiente (o `GlobalExceptionHandler` captura cualquier excepción de dominio).

### 3. Flujos Detallados por Operación

#### Crear producto (`POST /api/productos`)
1. `ProductoController.crear` recibe `ProductoRequest` y lo convierte a `Producto`.
2. `ProductoUseCase.crearProducto` valida que el objeto no sea nulo y ejecuta `producto.validarReglas()`:
   - `nombre` obligatorio y no vacío.
   - `precio` obligatorio y mayor que `0`.
   - `stock` mayor o igual a `0`.
3. Si `estado` no fue enviado, se asigna por defecto `EstadoProducto.ACTIVO`.
4. Se asignan `fechaCreacion` y `fechaActualizacion` con la fecha/hora actual.
5. Se persiste en PostgreSQL a través de `ProductoRepositoryPort.guardar` y se retorna `201 Created` con el `ProductoResponse`.

#### Listar y consultar producto (`GET /api/productos` y `GET /api/productos/{id}`)
- **Listar**: Recupera todos los registros de la tabla `productos`, los convierte a dominio y luego a una lista de `ProductoResponse` (`200 OK`).
- **Consultar por ID**: Busca el producto en BD; si no existe, lanza `ProductoNoEncontradoException` (`404 Not Found`).

#### Actualizar producto (`PUT /api/productos/{id}`)
1. Busca el producto existente por `id` (lanza `404` si no existe).
2. Actualiza `nombre`, `descripcion`, `precio` y `stock`; el `estado` solo se reemplaza si viene distinto de `null`.
3. Ejecuta nuevamente `validarReglas()` y actualiza `fechaActualizacion`.
4. Guarda los cambios en PostgreSQL y responde `200 OK`.

#### Eliminar producto (`DELETE /api/productos/{id}`)
1. Verifica que el producto exista en PostgreSQL (si no, lanza `404`).
2. Si el producto tiene una referencia en el campo `imagen`, elimina primero el archivo correspondiente en Azure Blob Storage (`imagenStoragePort.eliminarImagen`).
3. Elimina el registro en PostgreSQL y responde `204 No Content`.

#### Subir o actualizar imagen (`POST /api/productos/{id}/imagen`)
1. Busca el producto por `id` (si no existe, lanza `404`).
2. Valida la imagen en `ProductoUseCase.validarImagen`:
   - No puede estar vacía (`tamanoBytes > 0`).
   - Tamaño máximo permitido: **5 MB** (también restringido por `spring.servlet.multipart`).
   - `Content-Type` permitido: `image/jpeg`, `image/png` o `image/webp`.
3. Si el producto ya tenía una imagen previa asociada, la elimina de Azure Blob Storage para evitar archivos huérfanos.
4. `AzureBlobStorageAdapter.subirImagen` genera un nombre único con formato `productos/<UUID>.<extension>`, sube el binario con su `Content-Type` y devuelve la referencia del blob.
5. Actualiza el campo `imagen` (`imagen_url` en BD) y `fechaActualizacion`, guarda el producto en PostgreSQL y devuelve `200 OK`.

#### Consultar / descargar imagen (`GET /api/productos/{id}/imagen`)
1. Verifica que el producto exista (`404` si no existe).
2. Verifica que tenga una imagen asociada (si no, lanza `ReglaNegocioException` → `400 Bad Request`).
3. Descarga los bytes desde Azure Blob Storage (si el blob no existe en el contenedor, lanza `ReglaNegocioException`).
4. Devuelve el contenido binario con cabecera `Content-Type: application/octet-stream` y estado `200 OK`.

### 4. Diagrama de Secuencia: Subida de Imagen

```mermaid
sequenceDiagram
    actor Cliente
    participant Controller as ProductoController
    participant UseCase as ProductoUseCase
    participant DBAdapter as ProductoPersistenceAdapter
    participant Azure as AzureBlobStorageAdapter

    Cliente->>Controller: POST /api/productos/{id}/imagen (multipart: archivo)
    Controller->>UseCase: subirOActualizarImagen(id, nombre, contentType, size, bytes)
    UseCase->>DBAdapter: buscarPorId(id)
    DBAdapter-->>UseCase: Producto existente
    UseCase->>UseCase: validarImagen (no vacía, <= 5MB, JPG/PNG/WebP)

    opt El producto ya tenía una imagen previa
        UseCase->>Azure: eliminarImagen(referenciaAnterior)
        Azure-->>UseCase: OK
    end

    UseCase->>Azure: subirImagen(nombre, contentType, size, bytes)
    Azure-->>UseCase: "productos/<UUID>.<ext>"
    UseCase->>DBAdapter: guardar(producto con nueva imagen y fechaActualizacion)
    DBAdapter-->>UseCase: Producto actualizado
    UseCase-->>Controller: Producto actualizado
    Controller-->>Cliente: 200 OK (ProductoResponse)
```

### 5. Manejo Centralizado de Errores

`GlobalExceptionHandler` (`@RestControllerAdvice`) intercepta las excepciones de dominio y devuelve respuestas JSON uniformes:

| Excepción | Código HTTP | Cuándo ocurre |
| --- | --- | --- |
| `ProductoNoEncontradoException` | `404 Not Found` | El producto con el `id` solicitado no existe. |
| `ReglaNegocioException` / `IllegalArgumentException` | `400 Bad Request` | Datos inválidos (nombre vacío, precio <= 0, stock < 0), imagen inválida/vacía/>5MB/formato no permitido, producto sin imagen o blob inexistente. |

Ejemplo de cuerpo de error:

```json
{
  "timestamp": "2026-12-04T19:15:00.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Solo se permiten imágenes en formato JPG, PNG o WebP."
}
```

---

## Endpoints de la API

Base path: `/api/productos`

| Método | Ruta | Descripción | Respuesta exitosa |
| --- | --- | --- | --- |
| `POST` | `/api/productos` | Crear un nuevo producto | `201 Created` |
| `GET` | `/api/productos` | Listar todos los productos | `200 OK` |
| `GET` | `/api/productos/{id}` | Obtener un producto por ID | `200 OK` |
| `PUT` | `/api/productos/{id}` | Actualizar un producto existente | `200 OK` |
| `DELETE` | `/api/productos/{id}` | Eliminar un producto y su imagen (si tiene) | `204 No Content` |
| `POST` | `/api/productos/{id}/imagen` | Subir o reemplazar imagen (`multipart/form-data`, campo `archivo`) | `200 OK` |
| `GET` | `/api/productos/{id}/imagen` | Descargar la imagen asociada al producto | `200 OK` (`application/octet-stream`) |

### Documentación OpenAPI / Swagger UI

Con la aplicación en ejecución, puedes explorar y probar los endpoints en:
- `http://localhost:8080/swagger-ui.html`

### Ejemplos rápidos con `curl`

```bash
# Crear un producto
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop Pro",
    "descripcion": "16GB RAM, 512GB SSD",
    "precio": 3200.00,
    "stock": 10,
    "estado": "ACTIVO"
  }'

# Subir imagen al producto 1
curl -X POST http://localhost:8080/api/productos/1/imagen \
  -F "archivo=@img/images.jpeg;type=image/jpeg"

# Descargar imagen del producto 1
curl -X GET http://localhost:8080/api/productos/1/imagen --output producto-1.jpg
```

---

## Variables de Entorno y Configuración

Definidas en `src/main/resources/application.yml`:

| Variable | Descripción | Valor por defecto |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/productos_db` |
| `SPRING_DATASOURCE_USERNAME` | Usuario de PostgreSQL | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña de PostgreSQL | `postgres` |
| `AZURE_STORAGE_CONNECTION_STRING` | Cadena de conexión de Azure Blob Storage (**obligatoria al arrancar**) | *(vacío)* |
| `AZURE_STORAGE_CONTAINER_NAME` | Nombre del contenedor en Azure Blob Storage | `productos-imagenes` |
| `SERVER_PORT` | Puerto HTTP de la aplicación | `8080` |

> **Nota:** El tamaño máximo de archivo y de petición multipart está configurado en `5MB`.

---

## Cómo Ejecutar el Proyecto

### Opción 1: Ejecución local con Maven

Requisitos: Java 25, Maven y una instancia activa de PostgreSQL.

```bash
export AZURE_STORAGE_CONNECTION_STRING="DefaultEndpointsProtocol=https;AccountName=...;AccountKey=...;EndpointSuffix=core.windows.net"
export AZURE_STORAGE_CONTAINER_NAME="productos-imagenes"

mvn spring-boot:run
```

### Opción 2: Ejecución con Docker Compose

El `Dockerfile` empaqueta el JAR generado en `target/productos-api-1.0-SNAPSHOT.jar`, por lo que primero debes compilar el proyecto:

```bash
# 1. Compilar y empaquetar el JAR
mvn clean package -DskipTests

# 2. Levantar PostgreSQL y la API (puedes pasar las variables de entorno o usar --env-file .env.azure)
docker compose -f docker/docker-compose.yml --env-file .env.azure up --build
```

`docker-compose.yml` espera a que PostgreSQL pase su `healthcheck` (`pg_isready`) antes de iniciar el contenedor `productos-api` en el puerto `8080`.

---

## Pruebas

Para ejecutar toda la suite de pruebas (unitarias e integración):

```bash
mvn test
```

La suite cubre:
- **Casos de uso (`ProductoUseCaseTest`)**: pruebas unitarias con Mockito para reglas de negocio, creación, actualización, eliminación y validación/gestión de imágenes.
- **Mappers (`ProductoWebMapperTest`, `ProductoPersistenceMapperTest`)**: conversión entre DTOs, dominio y entidades JPA.
- **Persistencia (`ProductoPersistenceAdapterIntegrationTest`)**: pruebas `@DataJpaTest` con base de datos en memoria H2.
- **Capa Web (`ProductoControllerIntegrationTest`)**: pruebas `@WebMvcTest` con `MockMvc` validando códigos `201`, `404`, `400` y manejo de excepciones.
