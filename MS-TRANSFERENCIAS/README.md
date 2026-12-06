# Transferencias Service — BGInventory

> Transferencias de stock entre bodegas, con flujo de estados `PENDIENTE` → `COMPLETADA` / `CANCELADA`.

| | |
|---|---|
| **Puerto** | `8090` |
| **Paquete** | `BGInventory.Transferencia` |
| **Clase principal** | `TransferenciaApplication` |
| **Nombre de app** | `ms-transferencias` |
| **Respuestas** | HATEOAS (`EntityModel` / `CollectionModel`) |

## Endpoints

Base: `/api/v1/transferencias`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/transferencias/obtenerTransferencias` | Listar todas las transferencias |
| `GET` | `/api/v1/transferencias/buscarId/{id}` | Buscar transferencia por ID |
| `GET` | `/api/v1/transferencias/estado/{estado}` | Filtrar por estado |
| `GET` | `/api/v1/transferencias/producto/{productoId}` | Filtrar por producto |
| `GET` | `/api/v1/transferencias/bodega-origen/{bodegaId}` | Filtrar por bodega origen |
| `GET` | `/api/v1/transferencias/bodega-destino/{bodegaId}` | Filtrar por bodega destino |
| `POST` | `/api/v1/transferencias/crear` | Crear transferencia en `PENDIENTE` (`201`) |
| `PATCH` | `/api/v1/transferencias/cambiarEstado/{id}/completar` | Marcar como `COMPLETADA` |
| `PATCH` | `/api/v1/transferencias/cambiarEstado/{id}/cancelar` | Marcar como `CANCELADA` |
| `GET` | `/api/v1/transferencias/interno` | **Interno** (oculto): lista completa, exige `X-Internal-Key` |

### Estados

`PENDIENTE` · `COMPLETADA` · `CANCELADA` — en `model/EstadoTransferencia.java`.

## Estructura (CSR)

```
src/main/java/BGInventory/Transferencia/
├── TransferenciaApplication.java
├── controller/TransferenciaController.java
├── service/TransferenciaService.java
├── repository/TransferenciaRepository.java
├── model/           # Transferencia, EstadoTransferencia
├── dto/             # TransferenciaRequestDTO, TransferenciaResponseDTO, ProductoExternoDTO
├── config/          # WebClientConfig, SwaggerConfig, DataInitializer
└── exception/       # GlobalExceptionHandler
```

## Dependencias con otros servicios

| Clave de configuración | Destino | Operación |
|---|---|---|
| `ms.productos.url` | `http://localhost:8084` (MS Productos) | `GET /api/v1/productos/interno/{productoId}` |
| `ms.bodegas.url` | `http://localhost:8086` (MS Bodegas) | `GET /api/v1/bodegas/id/{bodegaId}` |

Usan `WebClient` con el header `X-Internal-Key`.

## Datos semilla

`config/DataInitializer` crea 3 transferencias de ejemplo si la tabla está vacía (una en cada estado).

## Ejecución

```bash
./mvnw spring-boot:run
```

## Configuración

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8090`) |
| `ms.productos.url` | URL de MS Productos |
| `ms.bodegas.url` | URL de MS Bodegas |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave entre servicios — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

- `TransferenciaApplicationTests`
- `service/TransferenciaServiceTest`
