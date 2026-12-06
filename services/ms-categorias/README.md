# Categorías Service

> Gestión de categorías de productos, con soporte de jerarquía (categorías raíz y subcategorías).

| | |
|---|---|
| **Puerto** | `8085` |
| **Paquete** | `BGInventory.Categoria` |
| **Clase principal** | `CategoriaApplication` |
| **Nombre de app** | `ms-categorias` |
| **Respuestas** | HATEOAS (`EntityModel` / `CollectionModel`) |

## Endpoints

Base: `/api/v1/categorias`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/categorias/obtenerCategorias` | Listar todas las categorías |
| `GET` | `/api/v1/categorias/raices` | Listar categorías raíz / padre |
| `GET` | `/api/v1/categorias/padre/{padreId}` | Subcategorías de un padre |
| `GET` | `/api/v1/categorias/buscarId/{id}` | Buscar categoría por ID |
| `GET` | `/api/v1/categorias/buscar?nombre=` | Buscar por nombre |
| `POST` | `/api/v1/categorias/crear` | Crear categoría (`201`) |
| `PUT` | `/api/v1/categorias/actualizarCategoria/{id}` | Actualizar categoría |
| `DELETE` | `/api/v1/categorias/eliminarCategoria/{id}` | Eliminar categoría (`204`) |
| `GET` | `/api/v1/categorias/interno/{id}` | **Interno** (oculto en docs): exige `X-Internal-Key` (`403` si falla) |

## Estructura (CSR)

```
src/main/java/BGInventory/Categoria/
├── CategoriaApplication.java
├── controller/CategoriaController.java
├── service/CategoriaService.java
├── repository/CategoriaRepository.java
├── model/Categoria.java
├── dto/             # CategoriaRequestDTO, CategoriaResponseDTO
├── config/          # SwaggerConfig, DataInitializer
└── exception/       # GlobalExceptionHandler
```

## Relación con otros servicios

Es **consumido por MS Productos** (`GET /api/v1/categorias/buscarId/{id}`) para resolver el nombre de la categoría de un producto. No realiza llamadas salientes.

## Datos semilla

`config/DataInitializer` crea 4 categorías de ejemplo si la tabla está vacía:

- Electrónica
- Microondas
- Herramientas
- Herramientas Eléctricas

## Ejecución

```bash
cd services/ms-categorias
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8085`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave que valida el endpoint interno — `<INTERNAL_API_KEY>` |

## Tests

```bash
./mvnw test
```

- `CategoriaApplicationTests`
- `service/CategoriaServiceTest`
