# Microservicios de Simón — BGInventory

Esta rama contiene **4 microservicios** de la plataforma [BGInventory](https://github.com/thomyconhachedev/BGInventory):

| Servicio | Puerto | Carpeta | README |
|---|:-:|---|---|
| Productos | 8084 | `MS-PRODUCTOS/` | [Ver](MS-PRODUCTOS/README.md) |
| Categorías | 8085 | `MS-CATEGORIAS/` | [Ver](MS-CATEGORIAS/README.md) |
| Proveedores | 8087 | `MS-PROVEEDORES/` | [Ver](MS-PROVEEDORES/README.md) |
| Transferencias | 8090 | `MS-TRANSFERENCIAS/` | [Ver](MS-TRANSFERENCIAS/README.md) |

Cada carpeta es un proyecto Maven independiente con su propio `pom.xml` y `mvnw`.

## Ejecución

```bash
cd MS-CATEGORIAS && ./mvnw spring-boot:run
cd MS-PRODUCTOS  && ./mvnw spring-boot:run
cd MS-PROVEEDORES && ./mvnw spring-boot:run
cd MS-TRANSFERENCIAS && ./mvnw spring-boot:run
```

Todos requieren la base de datos MySQL configurada en su `application.properties`.

## Relaciones entre estos servicios

```
MS-PRODUCTOS ──▶ MS-CATEGORIAS      (ms.categorias.url)
MS-PRODUCTOS ──▶ MS-PROVEEDORES     (ms.proveedores.url)
MS-TRANSFERENCIAS ──▶ MS-PRODUCTOS  (ms.productos.url)
MS-TRANSFERENCIAS ──▶ MS-BODEGAS    (ms.bodegas.url, en otra rama)
```

Las llamadas entre servicios envían el header `X-Internal-Key`.

## Configuración

Todos usan la misma estructura de `application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto del servicio |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave de comunicación entre servicios — `<INTERNAL_API_KEY>` |
