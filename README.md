# Usuarios Service — BGInventory

> Gestión de usuarios: alta, consulta, actualización de datos y cambio de rol.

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
| `GET` | `/api/v1/users/internal/email/{email}` | **Interno**: exige header `X-Internal-Key` (`401` si no coincide) |
| `POST` | `/api/v1/users` | Crear usuario (`201`, `409` si email duplicado) |
| `PATCH` | `/api/v1/users/update/{id}` | Actualizar usuario parcialmente |
| `PATCH` | `/api/v1/users/changeRole/{id}` | Cambiar rol del usuario |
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
└── exception/       # GlobalExceptionHandler + excepciones de dominio
```

**Excepciones:** `UsuarioNotFoundException`, `EmailDuplicadoException`, `RolInvalidoException`.

## Relación con otros servicios

Es **consumido por MS Auth** para verificar credenciales en el login y en el registro. No realiza llamadas salientes.

## Ejecución

```bash
./mvnw spring-boot:run
```

## Configuración

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8082`) |
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `internal.api.key` | Clave del endpoint interno — `<INTERNAL_API_KEY>` |
| `springdoc.swagger-ui.enabled` | `false` (docs en `/api-docs`) |

## Seguridad

`SecurityConfig` deja todas las rutas en `permitAll` (sin token) con `PasswordEncoder` BCrypt.

## Tests

```bash
./mvnw test
```

Clase: `src/test/java/bg/inventory/user/UserApplicationTests.java`
