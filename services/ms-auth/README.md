# Auth Service

> Autenticación de usuarios de **BGInventory**: registro, inicio de sesión y generación de tokens JWT.

| | |
|---|---|
| **Puerto** | `8081` *(lo define el entorno local; el gateway lo enruta a este puerto)* |
| **Paquete** | `bg.inventory.auth` |
| **Clase principal** | `AuthApplication` |
| **Seguridad** | Spring Security + JWT stateless |

## Endpoints

Base: `/api/v1/auth`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Iniciar sesión → retorna JWT |
| `POST` | `/api/v1/auth/register` | Registrar usuario → crea cuenta y retorna JWT (`409` si el email ya existe) |
| `GET` | `/api/v1/auth/me` | Obtener la cuenta del usuario autenticado |

### Ejemplo

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@ejemplo.com","password":"*****"}'
```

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

Las peticiones salientes incluyen el header `X-Internal-Key`.

## Seguridad

- Estado **stateless**, CSRF desactivado.
- `permitAll` para `/api/v1/auth/**` y las rutas de Swagger; el resto requiere token.
- CORS permitido **solo** desde `http://localhost:8080` (el gateway).
- `JwtAuthenticationFilter` se instala antes de `UsernamePasswordPasswordAuthenticationFilter`.
- Passwords hasheadas con **BCrypt**.

## Ejecución

```bash
cd services/ms-auth
./mvnw spring-boot:run
```

## Configuración

⚠️ Este servicio **no commitea** su `application.properties` (está en `.gitignore`). Usa la plantilla incluida:

```bash
cp src/main/resources/application-example.properties src/main/resources/application.properties
```

| Clave | Descripción |
|---|---|
| `spring.datasource.url` | JDBC de MySQL — `<DB_URL>` |
| `spring.datasource.username` | Usuario de BD — `<DB_USER>` |
| `spring.datasource.password` | Password de BD — `<DB_PASSWORD>` |
| `jwt.secret` | Secret base64 para firmar tokens — `<JWT_SECRET>` |
| `jwt.expiration` | Vigencia del token en ms (`86400000` = 24 h) |
| `internal.api.key` | Clave para llamadas a otros servicios — `<INTERNAL_API_KEY>` |
| `server.port` | Puerto — `8081` |

## Tests

```bash
./mvnw test
```

Clases en `src/test/java/bg/inventory/auth/`.
