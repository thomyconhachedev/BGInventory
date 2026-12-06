# Stock Service — BGInventory

> Control de niveles de stock por producto y bodega. Servicio al que apuntan entradas, salidas y reportes.

| | |
|---|---|
| **Puerto** | `8083` |
| **Paquete** | `bg.inventory.stock` |
| **Clase principal** | `StockApplication` |
| **Nombre de app** | `stock` |

## Endpoints

Base: `/api/v1/stock`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/stock/id/{id}` | Buscar stock por ID (activo o inactivo) |
| `GET` | `/api/v1/stock/buscarId/{id}` | Buscar stock **activo** por ID |
| `GET` | `/api/v1/stock/all` | Listar todo el stock |
| `GET` | `/api/v1/stock/allStock` | Listar solo stock activo |
| `GET` | `/api/v1/stock/bod/{idBod}` | Stock de una bodega |
| `GET` | `/api/v1/stock/prod/{idProd}` | Stock de un producto |
| `GET` | `/api/v1/stock/idBodega/{idBod}/idProducto/{idProd}` | Stock de producto en bodega |
| `GET` | `/api/v1/stock/obtenerStock/idProducto/{idProd}/idBodega/{idBod}` | Cantidad disponible (`Integer`) |
| `POST` | `/api/v1/stock/create` | Crear registro (`201`) |
| `PATCH` | `/api/v1/stock/ajustar` | Ajustar por delta (`idProd`, `idBod`, `delta`) |
| `DELETE` | `/api/v1/stock/eliminar/{id}` | Eliminar / desactivar |

> `PATCH /ajustar` es el endpoint que usan **entradas** (delta positivo) y **salidas** (delta negativo).

## Estructura (CSR)

```
src/main/java/bg/inventory/stock/
├── StockApplication.java
├── controller/StockController.java
├── service/StockService.java
├── repository/IStockRepository.java
├── model/Stock.java
├── dto/             # request y response
├── config/          # BodegaClient, ProductoClient, WebClientConfig, SwaggerConfig
└── exception/       # StockInsuficienteException, CombinacionExistenteException, etc.
```

## Dependencias con otros servicios

| Cliente | Destino | Operación |
|---|---|---|
| `config/BodegaClient` | `http://localhost:8086` (MS Bodegas) | `GET /api/v1/bodegas//buscarId/{id}` |
| `config/ProductoClient` | `http://localhost:8084` (MS Productos) | `GET /api/v1/productos/buscarId/{id}` |

Ambos envían el header `X-Internal-Key`.

> ⚠️ **Nota:** la ruta que llama `BodegaClient` no existe en `BodegaController`; el endpoint real es `GET /api/v1/bodegas/id/{id}`. Documentado tal como está en el código.

## Ejecución

```bash
./mvnw spring-boot:run
```

## Configuración

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8083`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave entre servicios — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

Clase: `src/test/java/bg/inventory/stock/StockApplicationTests.java`
