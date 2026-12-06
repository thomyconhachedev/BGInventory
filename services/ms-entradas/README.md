# Entradas Service

> Registro de ingresos de mercancía al inventario. Al crear una entrada, incrementa el stock de la bodega correspondiente.

| | |
|---|---|
| **Puerto** | `8088` |
| **Paquete** | `bd.inventory.entradas` |
| **Clase principal** | `EntradasApplication` |
| **Nombre de app** | `entradas` |

## Endpoints

Base: `/api/v1/entrada` *(singular)*

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/entrada/entradas` | Listar todas las entradas |
| `GET` | `/api/v1/entrada/id/{id}` | Buscar entrada por ID |
| `GET` | `/api/v1/entrada/idProd/{idProd}` | Entradas de un producto |
| `GET` | `/api/v1/entrada/idBod/{idBod}` | Entradas de una bodega |
| `GET` | `/api/v1/entrada/idProv/{idProv}` | Entradas de un proveedor |
| `POST` | `/api/v1/entrada/crearEntrada` | Crear entrada (`201`) |
| `DELETE` | `/api/v1/entrada/eliminar/{id}` | Eliminar entrada |

> ⚠️ La ruta base es **singular** (`/entrada`), no `/entradas`. Coincide con el predicado del gateway.

## Estructura (CSR)

```
src/main/java/bd/inventory/entradas/
├── EntradasApplication.java
├── controller/EntradaController.java
├── service/EntradaService.java
├── repository/IEntradaRepository.java
├── model/Entrada.java
├── dto/             # CreateEntradaRequest, UpdateStockRequest, respuestas
├── client/          # StockClient, WebClientConfig, SwaggerConfig
└── exception/       # GlobalExceptionHandler, ErrorResponse
```

## Dependencias con otros servicios

| Cliente | Destino | Operación |
|---|---|---|
| `client/StockClient` (WebClient) | `http://localhost:8083` (MS Stock) | `PATCH /api/v1/stock/ajustar` |

Envía el header `X-Internal-Key` con `internal.api.key`. La URL está hardcodeada.

## Ejecución

```bash
cd services/ms-entradas
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8088`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave de comunicación entre servicios — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

- `EntradasApplicationTests`
- `service/EntradasServiceTest`
