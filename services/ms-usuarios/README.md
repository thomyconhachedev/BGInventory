# Usuarios Service

> Gestión de usuarios del sistema **BGInventory**: alta, consulta, actualización de datos y cambio de rol.

| | |
|---|---|
| **Puerto** | `8082` |
| **Paquete** | `bg.inventory.user` |
| **Clase principal** | `UserApplication` |
| **Nombre de app** | `user` |

## Endpoints

Base: `/api/v1/users`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/users` | Listar todos los usuarios |
| `GET` | `/api/v1/users/findById/{id}` | Obtener usuario por ID |
| `GET` | `/api/v1/users/findByEmail/{email}` | Obtener usuario por email |
| `GET` | `/api/v1/users/internal/email/{email}` | **Interno**: consulta entre microservicios. Exige header `X-Internal-Key` (`401` si no coincide) |
| `POST` | `/api/v1/users` | Crear usuario (`201`, `409` si el email está duplicado) |
| `PATCH` | `/api/v1/users/update/{id}` | Actualizar usuario parcialmente |
| `PATCH` | `/api/v1/users/changeRole/{id}` | Cambiar el rol del usuario |
| `DELETE` | `/api/v1/users/eliminar/{id}` | Eliminar usuario |

## Estructura (CSR)

```
src/main/java/bg/inventory/user/
├── UserApplication.java
├── controller/UserController.java
├── service/UserService.java
├── repository/IUserRepository.java
├── model/           # Users, Role
├── dto/             # request y response
├── config/          # SecurityConfig, SwaggerConfig
└── exception/       # GlobalExceptionHandler y excepciones de dominio
```

**Excepciones de dominio:** `UsuarioNotFoundException`, `EmailDuplicadoException`, `RolInvalidoException`.

## Relación con otros servicios

Es **consumido por MS Auth** a través de `GET /api/v1/users/internal/email/{email}` (verificación de credenciales en login) y `POST /api/v1/users` (registro). No realiza llamadas salientes.

## Ejecución

```bash
cd services/ms-usuarios
./mvnw spring-boot:run
```

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8082`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave que valida el endpoint interno — `<INTERNAL_API_KEY>` |
| `spring.jpa.hibernate.ddl-auto` | `update` |
| `springdoc.swagger-ui.enabled` | `false` (UI deshabilitada; docs en `/api-docs`) |

## Seguridad

`SecurityConfig` tiene todas las rutas en `permitAll` (sin token) y un `PasswordEncoder` BCrypt.

## Tests

```bash
./mvnw test
```

Clase: `src/test/java/bg/inventory/user/UserApplicationTests.java`.
