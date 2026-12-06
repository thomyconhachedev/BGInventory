# API Gateway

> Punto de entrada único de **BGInventory**. Enruta todas las peticiones hacia el microservicio correspondiente y valida los tokens JWT.

| | |
|---|---|
| **Puerto** | `8080` |
| **Paquete** | `bd.inventory.apigateway` |
| **Clase principal** | `ApigatewayApplication` |
| **Framework** | Spring Cloud Gateway |

## Funciones

- **Enrutamiento centralizado**: expone un único puerto hacia el exterior y enruta internamente hacia los 11 microservicios.
- **Validación de JWT**: el filtro `JwtAuthFilter` (GlobalFilter, orden `-1`) valida el token en cada petición.
- **Propagación de contexto**: inyecta los headers `X-Usuario-Email` y `X-Usuario-Rol` hacia los microservicios.
- **Swagger agregado**: sirve la UI de documentación de los 11 servicios desde un solo lugar.

## Rutas

### API

| Servicio | Prefijo de ruta | Destino |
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

> ⚠️ Nota: los prefijos de **entradas** y **salidas** son singulares (`/entrada`, `/salida`), el resto son plurales.

### Documentación

Las 12 rutas `docs-*` exponen el OpenAPI de cada servicio con filtro `StripPrefix=1`:

`/auth/v3/api-docs`, `/users/v3/api-docs`, `/stock/v3/api-docs`, `/productos/v3/api-docs`, `/categorias/v3/api-docs`, `/bodegas/v3/api-docs`, `/proveedores/v3/api-docs`, `/entradas/v3/api-docs`, `/salidas/v3/api-docs`, `/transferencias/v3/api-docs`, `/reportes/v3/api-docs`

## Rutas públicas (sin token)

Definidas en la clave `rutas.publicas`:

```
/api/v1/auth/login
/api/v1/auth/register
/swagger-ui
/v3/api-docs
/webjars
/auth/v3, /users/v3, /stock/v3, /productos/v3, /categorias/v3
/bodegas/v3, /proveedores/v3, /entradas/v3, /salidas/v3
/transferencias/v3, /reportes/v3
```

Toda otra ruta devuelve **401** con un cuerpo JSON si el token falta, expira o es inválido.

## Ejecución

```bash
cd services/api-gateway
./mvnw spring-boot:run
```

Debe iniciarse **último**, cuando los 11 microservicios estén levantados.

## Configuración

`src/main/resources/application.properties`:

| Clave | Descripción |
|---|---|
| `server.port` | Puerto del gateway (`8080`) |
| `jwt.secret` | Secret para validar los JWT — `<JWT_SECRET>` |
| `rutas.publicas` | Lista de rutas que no exigen token |
| `spring.cloud.gateway.routes[N].*` | Tabla de rutas: `id`, `uri` y `predicates` |
| `springdoc.swagger-ui.urls[N]` | Servicios agregados en la UI de Swagger |

## Documentación

Con el gateway y todos los servicios levantados:

```
http://localhost:8080/swagger-ui.html
```

## Tests

`src/test/java/bd/inventory/apigateway/ApigatewayApplicationTests.java`

```bash
./mvnw test
```
