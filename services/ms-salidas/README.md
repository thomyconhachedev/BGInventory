# Salidas Service

> Registro de despachos de mercancía. Al crear una salida, decrementa el stock de la bodega correspondiente.

| | |
|---|---|
| **Puerto** | `8089` |
| **Paquete** | `bd.inventory.salidas` |
| **Clase principal** | `SalidasApplication` |
| **Nombre de app** | `salidas` |

## Endpoints

Base: `/api/v1/salida` *(singular)*

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/salida/salidas` | Listar todas las salidas |
| `GET` | `/api/v1/salida/id/{id}` | Buscar salida por ID |
| `GET` | `/api/v1/salida/producto/{idProd}` | Salidas de un producto |
| `GET` | `/api/v1/salida/bodega/{idBod}` | Salidas de una bodega |
| `GET` | `/api/v1/salida/proveedor/{idProv}` | Salidas de un proveedor |
| `POST` | `/api/v1/salida/crearSalida` | Crear salida (`201`) |
| `DELETE` | `/api/v1/salida/eliminarSalida/{id}` | Eliminar salida |

> ⚠️ La ruta base es **singular** (`/salida`), no `/salidas`. Coincide con el predicado del gateway.

## Estructura (CSR)

```
src/main/java/bd/inventory/salidas/
├── SalidasApplication.java
├── controller/SalidaController.java
├── service/SalidaService.java
├── repository/ISalidaRepository.java
├── model/Salida.java
├── dto/             # CreateSalidaRequest, UpdateStockRequest, respuestas
├── config/          # StockClient, WebClientConfig, SwaggerConfig
└── exception/       # GlobalExceptionHandler, ErrorResponse
```

## Dependencias con otros servicios

| Cliente | Destino | Operaciones |
|---|---|---|
| `config/StockClient` (WebClient) | `http://localhost:8083` (MS Stock) | `PATCH /api/v1/stock/ajustar`, `GET /api/v1/stock/obtenerStock/idProducto/{idProd}/idBodega/{idBod}` |

Envía el header `X-Internal-Key` con `internal.api.key`. La URL está hardcodeada.

> Antes de descontar stock, consulta la cantidad disponible y valida que sea suficiente.

## Ejecución

```bash
cd services/ms-salidas
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8089`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave de comunicación entre servicios — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

- `SalidasApplicationTests`
- `service/SalidasServiceTest`
