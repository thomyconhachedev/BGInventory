# Auth Service — BGInventory

> Autenticación de usuarios: registro, inicio de sesión y generación de tokens JWT.

| | |
|---|---|
| **Puerto** | `8081` *(lo enruta el API Gateway)* |
| **Paquete** | `bg.inventory.auth` |
| **Clase principal** | `AuthApplication` |
| **Seguridad** | Spring Security + JWT stateless |

## Endpoints

Base: `/api/v1/auth`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Iniciar sesión → retorna JWT |
| `POST` | `/api/v1/auth/register` | Registrar usuario → crea cuenta y retorna JWT (`409` si el email existe) |
| `GET` | `/api/v1/auth/me` | Cuenta del usuario autenticado |

## Estructura (CSR)

```
src/main/java/bg/inventory/auth/
├── AuthApplication.java
├── controller/AuthController.java
├── service/AuthService.java
├── repository/ITokenRepository.java
├── model/TokenAuth.java
├── dto/           # request y response
├── jwt/           # JwtService, JwtAuthenticationFilter
├── client/        # RestClient hacia MS Usuarios
├── config/        # SecurityConfig, ApplicationConfig, SwaggerConfig
└── exception/     # GlobalExceptionHandler
```

## Dependencias con otros servicios

| Cliente | Destino | Operaciones |
|---|---|---|
| `client/UserClient` (RestClient) | `http://localhost:8082` (MS Usuarios) | `POST /api/v1/users`, `GET /api/v1/users/internal/email/{email}` |

Envía el header `X-Internal-Key`.

## Seguridad

- Estado **stateless**, CSRF desactivado.
- `permitAll` para `/api/v1/auth/**` y rutas Swagger.
- CORS permitido **solo** desde `http://localhost:8080` (el gateway).
- Passwords hasheadas con **BCrypt**.

## Ejecución

```bash
./mvnw spring-boot:run
```

## Configuración

⚠️ Este servicio **no commitea** su `application.properties` (está en `.gitignore`). Usa la plantilla:

```bash
cp src/main/resources/application-example.properties src/main/resources/application.properties
```

| Clave | Descripción |
|---|---|
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `jwt.secret` | Secret base64 para firmar tokens — `<JWT_SECRET>` |
| `jwt.expiration` | Vigencia en ms (`86400000` = 24 h) |
| `internal.api.key` | Clave entre servicios — `<INTERNAL_API_KEY>` |
| `server.port` | Puerto (`8081`) |

## Tests

```bash
./mvnw test
```

Clase: `src/test/java/bg/inventory/auth/AuthApplicationTests.java`
