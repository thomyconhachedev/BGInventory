# Proveedores Service

> Gestión de proveedores de mercancía.

| | |
|---|---|
| **Puerto** | `8087` |
| **Paquete** | `BGInventory.Proveedores` |
| **Clase principal** | `ProveedoresApplication` |
| **Nombre de app** | `ms-proveedores` |
| **Respuestas** | HATEOAS (`EntityModel` / `CollectionModel`) |

## Endpoints

Base: `/api/v1/proveedores`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/proveedores/obtenerProveedores` | Listar todos los proveedores |
| `GET` | `/api/v1/proveedores/buscarId/{id}` | Buscar proveedor por ID |
| `GET` | `/api/v1/proveedores/rut/{rut}` | Buscar proveedor por RUT |
| `GET` | `/api/v1/proveedores/buscar?nombre=` | Buscar por nombre |
| `POST` | `/api/v1/proveedores/crear` | Crear proveedor (`201`) |
| `PUT` | `/api/v1/proveedores/actualizar/{id}` | Actualizar proveedor |
| `DELETE` | `/api/v1/proveedores/eliminarProveedor/{id}` | Eliminar proveedor (`204`) |
| `GET` | `/api/v1/proveedores/interno/{id}` | **Interno** (oculto en docs): exige `X-Internal-Key` (`403` si falla) |

## Estructura (CSR)

```
src/main/java/BGInventory/Proveedores/
├── ProveedoresApplication.java
├── controller/ProveedorController.java
├── service/ProveedorService.java
├── repository/ProveedorRepository.java
├── model/Proveedor.java
├── dto/             # ProveedorRequestDTO, ProveedorResponseDTO
├── config/          # SwaggerConfig, DataInitializer
└── exception/       # GlobalExceptionHandler
```

## Relación con otros servicios

Es **consumido por MS Productos** (`GET /api/v1/proveedores/buscarId/{id}`) para resolver el proveedor de un producto. No realiza llamadas salientes.

## Datos semilla

`config/DataInitializer` crea 2 proveedores de ejemplo si la tabla está vacía:

- Distribuidora Sur
- Importaciones Norte

## Ejecución

```bash
cd services/ms-proveedores
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8087`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave que valida el endpoint interno — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

- `ProveedoresApplicationTests`
- `service/ProveedoresServiceTest`
