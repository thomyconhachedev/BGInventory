# BGInventory — Sistema de Gestión de Inventario

> **Proyecto Semestral — Arquitectura de Microservicios**
> Asignatura: DSY1103 — Desarrollo FullStack 1 · Institución: Duoc UC

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-black?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-AWS_EC2-blue?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Microservices](https://img.shields.io/badge/Microservices-12-green)](#microservicios)
[![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?logo=swagger&logoColor=black)](#documentación-swagger--openapi)

## Integrantes del Equipo

| Nombre | Rol principal |
|---|---|
| **Simón Verdejo** | Productos, Categorías, Reportes, Transferencias, Proveedores |
| **Thomas Martínez** | Gateway, Bodegas, Stock, Entradas, Salidas, Users, Auth |

## Descripción del Proyecto

**BGInventory** es un sistema distribuido de gestión de inventario desarrollado bajo una arquitectura de microservicios independientes. El sistema permite controlar el flujo completo de mercancía dentro de una organización: desde el ingreso de productos mediante entradas, su almacenamiento en bodegas, la gestión de stock, hasta las salidas y transferencias entre bodegas.

Cada microservicio está construido con **Spring Boot** siguiendo el patrón **CSR (Controller–Service–Repository/Model)**, se comunican entre sí mediante **REST (WebClient)**, están documentados con **Swagger/OpenAPI**, y son accesibles a través de un **API Gateway** centralizado (Spring Cloud Gateway). La base de datos compartida se encuentra desplegada en una instancia **EC2 de AWS (MySQL)**.

## Arquitectura

```mermaid
flowchart TB
    Client[Cliente / Navegador]
    GW["API Gateway<br/>:8080<br/>JWT + Enrutamiento"]

    Client --> GW

    subgraph Auth["Autenticación"]
        AUTH["ms-auth<br/>:8081"]
        USERS["ms-usuarios<br/>:8082"]
    end

    subgraph Catalogo["Catálogo"]
        PROD["ms-productos<br/>:8084"]
        CAT["ms-categorias<br/>:8085"]
        PROV["ms-proveedores<br/>:8087"]
    end

    subgraph Inventario["Inventario"]
        BOD["ms-bodegas<br/>:8086"]
        STOCK["ms-stock<br/>:8083"]
    end

    subgraph Movimientos["Movimientos"]
        ENT["ms-entradas<br/>:8088"]
        SAL["ms-salidas<br/>:8089"]
        TRANS["ms-transferencias<br/>:8090"]
    end

    REP["ms-reportes<br/>:8091"]

    GW --> AUTH & USERS & PROD & CAT & PROV & BOD & STOCK & ENT & SAL & TRANS & REP

    AUTH --> USERS
    PROD --> CAT
    PROD --> PROV
    ENT --> STOCK
    SAL --> STOCK
    TRANS --> PROD
    TRANS --> BOD
    STOCK --> BOD
    STOCK --> PROD
    REP --> STOCK
    REP --> ENT
    REP --> SAL

    style GW fill:#1a73e8,color:#fff
    style Client fill:#5f6368,color:#fff
```

## Microservicios Implementados

Cada microservicio tiene su propio README con endpoints, configuración y dependencias.

| # | Microservicio | Descripción | Puerto | Documentación |
|:-:|---|---|:-:|---|
| 1 | **ms-auth** | Autenticación y generación de tokens JWT | 8081 | [README](services/ms-auth/README.md) |
| 2 | **ms-usuarios** | Gestión de usuarios del sistema | 8082 | [README](services/ms-usuarios/README.md) |
| 3 | **ms-stock** | Control de niveles de stock por producto y bodega | 8083 | [README](services/ms-stock/README.md) |
| 4 | **ms-productos** | CRUD de productos y relación con categorías y proveedores | 8084 | [README](services/ms-productos/README.md) |
| 5 | **ms-categorias** | Gestión de categorías de productos | 8085 | [README](services/ms-categorias/README.md) |
| 6 | **ms-bodegas** | Administración de bodegas | 8086 | [README](services/ms-bodegas/README.md) |
| 7 | **ms-proveedores** | Gestión de proveedores | 8087 | [README](services/ms-proveedores/README.md) |
| 8 | **ms-entradas** | Registro de entradas / ingresos de mercancía | 8088 | [README](services/ms-entradas/README.md) |
| 9 | **ms-salidas** | Registro de salidas / despachos de mercancía | 8089 | [README](services/ms-salidas/README.md) |
| 10 | **ms-transferencias** | Transferencias de stock entre bodegas | 8090 | [README](services/ms-transferencias/README.md) |
| 11 | **ms-reportes** | Generación de reportes del sistema | 8091 | [README](services/ms-reportes/README.md) |
| — | **api-gateway** | Enrutamiento centralizado de todos los servicios | 8080 | [README](services/api-gateway/README.md) |

## Rutas principales del API Gateway

Todas las solicitudes se realizan a través del Gateway en `http://localhost:8080`.

| Servicio | Prefijo de ruta |
|---|---|
| Autenticación | `/api/v1/auth/**` |
| Usuarios | `/api/v1/users/**` |
| Stock | `/api/v1/stock/**` |
| Productos | `/api/v1/productos/**` |
| Categorías | `/api/v1/categorias/**` |
| Bodegas | `/api/v1/bodegas/**` |
| Proveedores | `/api/v1/proveedores/**` |
| Entradas | `/api/v1/entrada/**` |
| Salidas | `/api/v1/salida/**` |
| Transferencias | `/api/v1/transferencias/**` |
| Reportes | `/api/v1/reportes/**` |

> ⚠️ Las rutas de **entradas** y **salidas** son singulares (`/entrada`, `/salida`); el resto son plurales.

## Documentación Swagger / OpenAPI

La documentación de cada microservicio es accesible a través del Gateway (Swagger UI agregado):

**Swagger UI centralizado (local):**

```
http://localhost:8080/swagger-ui.html
```

| Microservicio | URL API Docs (vía Gateway) |
|---|---|
| Auth | `http://localhost:8080/auth/v3/api-docs` |
| Usuarios | `http://localhost:8080/users/v3/api-docs` |
| Stock | `http://localhost:8080/stock/v3/api-docs` |
| Productos | `http://localhost:8080/productos/v3/api-docs` |
| Categorías | `http://localhost:8080/categorias/v3/api-docs` |
| Bodegas | `http://localhost:8080/bodegas/v3/api-docs` |
| Proveedores | `http://localhost:8080/proveedores/v3/api-docs` |
| Entradas | `http://localhost:8080/entradas/v3/api-docs` |
| Salidas | `http://localhost:8080/salidas/v3/api-docs` |
| Transferencias | `http://localhost:8080/transferencias/v3/api-docs` |
| Reportes | `http://localhost:8080/reportes/v3/api-docs` |

## Instrucciones de Ejecución

### Requisitos previos

- Java 17+
- Maven 3.8+ (o usar el wrapper `mvnw` incluido en cada servicio)
- IntelliJ IDEA o VS Code con extensiones Java
- Docker Desktop (opcional, para despliegue containerizado)
- Postman u otro cliente REST (para pruebas)
- Acceso a internet (para descargar dependencias Maven y conectar a la BD en EC2)

### Ejecución local (desde IDE)

1. Clona el repositorio:

   ```bash
   git clone https://github.com/thomyconhachedev/BGInventory.git
   cd BGInventory
   ```

2. Abre cada microservicio como proyecto Maven independiente en el IDE. Cada uno vive en su propia carpeta bajo `services/`.

3. Configura las variables de entorno o el archivo `application.properties` de cada servicio si es necesario (ver sección de configuración).

4. Ejecuta los microservicios en el siguiente orden recomendado:

   | Orden | Servicio | Puerto |
   |:-:|---|:-:|
   | 1 | ms-auth | 8081 |
   | 2 | ms-usuarios | 8082 |
   | 3 | ms-categorias | 8085 |
   | 4 | ms-proveedores | 8087 |
   | 5 | ms-productos | 8084 |
   | 6 | ms-bodegas | 8086 |
   | 7 | ms-stock | 8083 |
   | 8 | ms-entradas | 8088 |
   | 9 | ms-salidas | 8089 |
   | 10 | ms-transferencias | 8090 |
   | 11 | ms-reportes | 8091 |
   | 12 | **api-gateway** | 8080 ← iniciar último |

5. Verifica que todos los servicios estén activos accediendo a:

   ```
   http://localhost:8080/swagger-ui.html
   ```

### Ejecución con Docker (por microservicio)

Dentro de cada carpeta de microservicio que contenga un `Dockerfile`:

```bash
# Construir la imagen
docker build -t bginventory/<nombre-servicio> .

# Ejecutar el contenedor
docker run -p <puerto>:<puerto> bginventory/<nombre-servicio>
```

Ejemplo para el API Gateway:

```bash
docker build -t bginventory/apigateway:latest .
docker run -p 8080:8080 bginventory/apigateway:latest
```

### Ejecución con Docker Compose (todo el sistema)

Levanta **MySQL + los 11 microservicios + API Gateway + frontend** de una sola vez:

```bash
cp .env.example .env        # revisa contraseñas, JWT_SECRET, heap JVM
docker compose up -d --build
```

| Recurso | URL |
|---|---|
| Swagger agregado | `http://localhost:8080/swagger-ui.html` |
| API Gateway | `http://localhost:8080/api/v1/...` |
| Frontend | `http://localhost:3000` |
| MySQL (solo local) | `127.0.0.1:3306` |

- Configuración por servicio: `deploy/config/<servicio>/application.properties`
- Inicialización de la BD: `deploy/db/init/01-init.sql` (11 bases, una por microservicio)
- Frontend integrado en `frontend/` (React + Vite): lo construye el propio compose
- Guía completa de despliegue en AWS: [`deploy/EC2-REQUISITOS.md`](deploy/EC2-REQUISITOS.md)

### Despliegue remoto

Los microservicios están desplegados utilizando una base de datos MySQL en una instancia **AWS EC2** (`44.218.8.19`). Cada servicio se conecta automáticamente a su base de datos correspondiente mediante la configuración en `application.properties`.

## Configuración YAML / Properties

Cada microservicio gestiona su configuración a través de `src/main/resources/application.properties`, incluyendo:

- Puerto del servidor (`server.port`)
- Conexión a base de datos (`spring.datasource.*`)
- Configuración de Swagger/OpenAPI (`springdoc.*`)
- API Key interna para comunicación entre servicios (`internal.api.key`)
- URLs de microservicios dependientes (ej. `ms.productos.url`, `ms.bodegas.url`)

El **API Gateway** centraliza la configuración de rutas en su propio `application.properties`, definiendo predicados, prefijos de ruta y URLs destino de cada microservicio.

> Para configurar el proyecto en un entorno diferente, copia `application-example.properties` (disponible en `services/ms-auth`) y completa los valores requeridos.

### Variables sensibles

Los siguientes valores **no deben commitearse**. Defínelos en tu archivo local `application.properties` (ignorado por git) o en variables de entorno:

| Variable | Descripción |
|---|---|
| `<DB_URL>` | URL JDBC de MySQL |
| `<DB_USER>` | Usuario de base de datos |
| `<DB_PASSWORD>` | Password de base de datos |
| `<JWT_SECRET>` | Secret en base64 para firmar tokens |
| `<INTERNAL_API_KEY>` | Clave de comunicación entre microservicios |

## Pruebas Unitarias

Las pruebas se encuentran en `src/test/java` de cada microservicio. Se implementaron usando **JUnit 5** y **Mockito**, siguiendo la estructura **Given–When–Then**.

Para ejecutar las pruebas de un microservicio, desde la terminal:

```bash
cd services/<nombre-servicio>
./mvnw test
```

O desde IntelliJ IDEA: dirigirse a `src/test/java`, hacer clic derecho en la clase y seleccionar **Run**.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Spring Boot 3 | Framework base de cada microservicio |
| Spring Cloud Gateway | API Gateway y enrutamiento |
| Spring Data JPA / Hibernate | Persistencia de datos |
| MySQL (AWS EC2) | Base de datos relacional |
| WebClient | Comunicación REST entre microservicios |
| springdoc-openapi | Documentación Swagger/OpenAPI |
| JUnit 5 + Mockito | Pruebas unitarias |
| Docker | Contenedorización de servicios |
| GitHub | Control de versiones y colaboración |
| Trello | Gestión de tareas y avance del equipo |

## Estructura del Repositorio

```
BGInventory/
├── README.md
├── .gitignore
└── services/
    ├── api-gateway/        # :8080  Enrutamiento y validación JWT
    ├── ms-auth/            # :8081  Autenticación
    ├── ms-usuarios/        # :8082  Gestión de usuarios
    ├── ms-stock/           # :8083  Control de stock
    ├── ms-productos/       # :8084  CRUD de productos
    ├── ms-categorias/      # :8085  Categorías de productos
    ├── ms-bodegas/         # :8086  Administración de bodegas
    ├── ms-proveedores/     # :8087  Proveedores
    ├── ms-entradas/        # :8088  Ingresos de mercancía
    ├── ms-salidas/         # :8089  Despachos de mercancía
    ├── ms-transferencias/  # :8090  Transferencias entre bodegas
    └── ms-reportes/        # :8091  Reportes del sistema
```

Cada carpeta es un proyecto Maven independiente con su propio `pom.xml`, `mvnw` y `README.md`.
