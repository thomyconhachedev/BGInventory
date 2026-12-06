# Bodegas Service

> Administración de bodegas donde se almacena la mercancía.

| | |
|---|---|
| **Puerto** | `8086` |
| **Paquete** | `bg.inventory.bodegas` |
| **Clase principal** | `BodegasApplication` |
| **Nombre de app** | `bodegas` |
| **Respuestas** | HATEOAS (`EntityModel` / `CollectionModel`) |

## Endpoints

Base: `/api/v1/bodegas`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/bodegas/id/{id}` | Buscar bodega por ID |
| `GET` | `/api/v1/bodegas/allBodegas` | Listar todas las bodegas |
| `GET` | `/api/v1/bodegas/allBodegasActivas` | Listar solo bodegas activas |
| `GET` | `/api/v1/bodegas/nombre/{nombre}` | Buscar bodega por nombre |
| `POST` | `/api/v1/bodegas/crearBodega` | Crear bodega (`201`, `409` si el nombre está duplicado) |
| `POST` | `/api/v1/bodegas/activar/{id}` | Reactivar una bodega |
| `PATCH` | `/api/v1/bodegas/actualizar/{id}` | Actualizar bodega |
| `DELETE` | `/api/v1/bodegas/desactivar/{id}` | Borrado lógico (desactivar) |

## Estructura (CSR)

```
src/main/java/bg/inventory/bodegas/
├── BodegasApplication.java
├── controller/BodegaController.java
├── service/BodegaService.java
├── repository/IBodegaRepository.java
├── model/Bodega.java
├── dto/             # CreateBodegaRequest, UpdateBodegaRequest, BodegaResponse
├── config/SwaggerConfig.java
└── exception/       # GlobalExceptionHandler, BodegaNotFoundException, BodegaDuplicadaException
```

## Relación con otros servicios

Es **consumido por MS Stock** y **MS Transferencias** para validar la existencia de las bodegas. No realiza llamadas salientes.

> Nota: este servicio no valida el header `X-Internal-Key` en sus rutas de entrada, aunque otros microservicios lo envían.

## Ejecución

```bash
cd services/ms-bodegas
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8086`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `springdoc.info.title` | Título del Swagger (`Bodegas MS`) |
| `springdoc.info.version` | Versión (`1.0.0`) |

## Tests

```bash
./mvnw test
```

- `BodegasApplicationTests`
- `service/BodegasServiceTest`
