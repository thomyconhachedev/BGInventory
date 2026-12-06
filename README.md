# API Gateway — BGInventory

> Punto de entrada único del sistema. Enruta las peticiones hacia el microservicio correspondiente y valida los tokens JWT.

| | |
|---|---|
| **Puerto** | `8080` |
| **Paquete** | `bd.inventory.apigateway` |
| **Clase principal** | `ApigatewayApplication` |
| **Framework** | Spring Cloud Gateway |

## Funciones

- **Enrutamiento centralizado**: un único puerto hacia el exterior, 11 servicios por dentro.
- **Validación de JWT**: `JwtAuthFilter` (GlobalFilter, orden `-1`) valida el token en cada petición.
- **Propagación de contexto**: inyecta `X-Usuario-Email` y `X-Usuario-Rol` hacia los microservicios.
- **Swagger agregado**: sirve la documentación de los 11 servicios desde un solo lugar.

## Rutas de API

| Servicio | Prefijo | Destino |
|---|---|---|
| Auth | `/api/v1/auth/**` | `localhost:8081` |
| Usuarios | `/api/v1/users/**` | `localhost:8082` |
| Stock | `/api/v1/stock/**` | `localhost:8083` |
| Productos | `/api/v1/productos/**` | `localhost:8084` |
| Categorías | `/api/v1/categorias/**` | `localhost:8085` |
| Bodegas | `/api/v1/bodegas/**` | `localhost:8086` |
| Proveedores | `/api/v1/proveedores/**` | `localhost:8087` |
| Entradas | `/api/v1/entrada/**` | `localhost:8088` |
| Salidas | `/api/v1/salida/**` | `localhost:8089` |
| Transferencias | `/api/v1/transferencias/**` | `localhost:8090` |
| Reportes | `/api/v1/reportes/**` | `localhost:8091` |

> ⚠️ Los prefijos de **entradas** y **salidas** son singulares; el resto son plurales.

## Rutas públicas (sin token)

Definidas en `rutas.publicas`:

```
/api/v1/auth/login, /api/v1/auth/register, /swagger-ui, /v3/api-docs, /webjars,
/auth/v3, /users/v3, /stock/v3, /productos/v3, /categorias/v3, /bodegas/v3,
/proveedores/v3, /entradas/v3, /salidas/v3, /transferencias/v3, /reportes/v3
```

Toda otra ruta devuelve **401** si el token falta, expira o es inválido.

## Ejecución

```bash
./mvnw spring-boot:run
```

Debe iniciarse **último**, con los 11 microservicios levantados.

## Configuración

| Clave | Descripción |
|---|---|
| `server.port` | Puerto (`8080`) |
| `jwt.secret` | Secret para validar JWT — `<JWT_SECRET>` |
| `rutas.publicas` | Rutas que no exigen token |
| `spring.cloud.gateway.routes[N].*` | Tabla de rutas: `id`, `uri`, `predicates` |
| `springdoc.swagger-ui.urls[N]` | Servicios agregados en Swagger |

## Documentación

```
http://localhost:8080/swagger-ui.html
```

## Tests

```bash
./mvnw test
```

Clase: `src/test/java/bd/inventory/apigateway/ApigatewayApplicationTests.java`
