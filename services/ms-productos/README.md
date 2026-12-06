# Productos Service

> CRUD de productos de **BGInventory**, con relación hacia categorías y proveedores.

| | |
|---|---|
| **Puerto** | `8084` |
| **Paquete** | `BGInventory.Productos` |
| **Clase principal** | `ProductosApplication` |
| **Nombre de app** | `ms-productos` |
| **Respuestas** | HATEOAS (`EntityModel` / `CollectionModel`) |

## Endpoints

Base: `/api/v1/productos`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/productos/obtenerProductos` | Listar todos los productos |
| `GET` | `/api/v1/productos/buscarId/{id}` | Buscar producto por ID |
| `GET` | `/api/v1/productos/buscar?nombre=` | Buscar por nombre |
| `GET` | `/api/v1/productos/categoria/{categoriaId}` | Productos de una categoría |
| `GET` | `/api/v1/productos/proveedor/{proveedorId}` | Productos de un proveedor |
| `POST` | `/api/v1/productos/crear` | Crear producto (`201`) |
| `PUT` | `/api/v1/productos/actualizar/{id}` | Actualizar producto |
| `DELETE` | `/api/v1/productos/eliminarProducto/{id}` | Eliminar producto (`204`) |
| `GET` | `/api/v1/productos/interno/{id}` | **Interno** (oculto en docs): exige `X-Internal-Key` (`403` si falla) |

## Estructura (CSR)

```
src/main/java/BGInventory/Productos/
├── ProductosApplication.java
├── controller/ProductoController.java
├── service/ProductoService.java
├── repository/ProductoRepository.java
├── model/Producto.java
├── dto/             # ProductoRequestDTO, ProductoResponseDTO, DTOs externos
├── config/          # WebClientConfig, SwaggerConfig, DataInitializer
└── exception/       # GlobalExceptionHandler
```

## Dependencias con otros servicios

| Clave de configuración | Destino | Operación |
|---|---|---|
| `ms.categorias.url` | `http://localhost:8085` (MS Categorías) | `GET /api/v1/categorias/buscarId/{id}` |
| `ms.proveedores.url` | `http://localhost:8087` (MS Proveedores) | `GET /api/v1/proveedores/buscarId/{id}` |

Ambas llamadas usan `WebClient` con el header `X-Internal-Key`.

> Estos dos servicios son los únicos que exponen sus URLs como **claves de configuración** en lugar de tenerlas hardcodeadas.

## Datos semilla

`config/DataInitializer` (CommandLineRunner) crea productos de ejemplo si la tabla está vacía.

## Ejecución

```bash
cd services/ms-productos
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8084`) |
| `ms.categorias.url` | URL de MS Categorías |
| `ms.proveedores.url` | URL de MS Proveedores |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave de comunicación entre servicios — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

- `ProductosApplicationTests`
- `service/ProductoServiceTest`
