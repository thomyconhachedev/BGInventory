# Reportes Service

> Generación de reportes del sistema: stock, entradas, salidas y un consolidado general.

| | |
|---|---|
| **Puerto** | `8091` |
| **Paquete** | `bg.inventory.reportes` |
| **Clase principal** | `ReportesApplication` |
| **Nombre de app** | `reportes` |
| **Respuestas** | HATEOAS (`EntityModel` / `CollectionModel`) |

## Endpoints

Base: `/api/v1/reportes` — todos son `GET`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/reportes/allReportes` | Listar todos los reportes registrados |
| `GET` | `/api/v1/reportes/stock` | Reporte de stock actual (por producto y bodega) |
| `GET` | `/api/v1/reportes/entradas` | Reporte de todas las entradas |
| `GET` | `/api/v1/reportes/salidas` | Reporte de todas las salidas |
| `GET` | `/api/v1/reportes/consolidado` | Reporte consolidado (stock + entradas + salidas) |

## Estructura (CSR)

```
src/main/java/bg/inventory/reportes/
├── ReportesApplication.java
├── controller/ReporteController.java
├── service/ReporteService.java
├── repository/      # IReporteRepository, ITipoReporteRepository
├── model/           # Reporte, TipoReporte
├── dto/reponse/     # ReporteResponse y derivados (nota: el paquete se escribe "reponse")
├── client/          # StockClient, EntradaClient, SalidaClient, WebClientConfig, SwaggerConfig
└── exception/       # GlobalExceptionHandler, MsNoDisponibleException
```

## Dependencias con otros servicios

| Cliente | Destino | Operación |
|---|---|---|
| `client/StockClient` | `http://localhost:8083` (MS Stock) | `GET /api/v1/stock/allStock` |
| `client/EntradaClient` | `http://localhost:8088` (MS Entradas) | `GET /api/v1/entrada/entradas` |
| `client/SalidaClient` | `http://localhost:8089` (MS Salidas) | `GET /api/v1/salida/salidas` |

Todas usan `WebClient` con el header `X-Internal-Key`. Las URLs están hardcodeadas.

> Este es el servicio con **más dependencias**: si alguno de los tres no responde, lanza `MsNoDisponibleException`.

## Ejecución

```bash
cd services/ms-reportes
./mvnw spring-boot:run
```

> Requiere **stock**, **entradas** y **salidas** levantados para funcionar.

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8091`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave de comunicación entre servicios — `<INTERNAL_API_KEY>` |
| `springdoc.info.title` | Título del Swagger (`Reportes MS`) |

## Tests

```bash
./mvnw test
```

- `ReportesApplicationTests`
- `service/ReportesServiceTest`
