# BGInventory — Sistema de Gestión de Inventario

> Proyecto Semestral — Arquitectura de Microservicios  
> Asignatura: DSY1103 — Desarrollo FullStack 1  
> Institución: Duoc UC

## 

## Integrantes del Equipo



|Nombre|Rol principal|
|-|-|
|*Simón Verdejo*|*Productos, Categorías, Reportes, Transferencias, Proveedores*|
|*Thomas Martínez*|*Gateway, Bodegas, Stock, Entradas, Salidas, Users, Auth*|





## Descripción del Proyecto



**BGInventory** es un sistema distribuido de gestión de inventario desarrollado bajo una arquitectura de microservicios independientes. El sistema permite controlar el flujo completo de mercancía dentro de una organización: desde el ingreso de productos mediante entradas, su almacenamiento en bodegas, la gestión de stock, hasta las salidas y transferencias entre bodegas.

Cada microservicio está construido con **Spring Boot** siguiendo el patrón **CSR (Controller–Service–Repository/Model)**, se comunican entre sí mediante **REST (WebClient)**, están documentados con **Swagger/OpenAPI**, y son accesibles a través de un **API Gateway** centralizado (Spring Cloud Gateway). La base de datos compartida se encuentra desplegada en una instancia **EC2 de AWS (MySQL)**.



## Microservicios Implementados



|#|Microservicio|Descripción|Puerto local|
|-|-|-|:-:|
|1|**ms-auth**|Autenticación y generación de tokens JWT|8081|
|2|**ms-usuarios**|Gestión de usuarios del sistema|8082|
|3|**ms-stock**|Control de niveles de stock por producto y bodega|8083|
|4|**ms-productos**|CRUD de productos y relación con categorías y proveedores|8084|
|5|**ms-categorias**|Gestión de categorías de productos|8085|
|6|**ms-bodegas**|Administración de bodegas|8086|
|7|**ms-proveedores**|Gestión de proveedores|8087|
|8|**ms-entradas**|Registro de entradas/ingresos de mercancía|8088|
|9|**ms-salidas**|Registro de salidas/despachos de mercancía|8089|
|10|**ms-transferencias**|Transferencias de stock entre bodegas|8090|
|11|**ms-reportes**|Generación de reportes del sistema|8091|
|—|**api-gateway**|Enrutamiento centralizado de todos los servicios|8080|



## Rutas principales del API Gateway



Todas las solicitudes se realizan a través del Gateway en `http://localhost:8080`.

|Servicio|Prefijo de ruta|
|-|-|
|Autenticación|/api/v1/auth/\*\*|
|Usuarios|/api/v1/users/\*\*|
|Stock|/api/v1/stock/\*\*|
|Productos|/api/v1/productos/\*\*|
|Categorías|/api/v1/categorias/\*\*|
|Bodegas|/api/v1/bodegas/\*\*|
|Proveedores|/api/v1/proveedores/\*\*|
|Entradas|/api/v1/entrada/\*\*|
|Salidas|/api/v1/salida/\*\*|
|Transferencias|/api/v1/transferencias/\*\*|
|Reportes|/api/v1/reportes/\*\*|

\---

## Documentación Swagger / OpenAPI



La documentación de cada microservicio es accesible a través del Gateway (Swagger UI agregado):

**Swagger UI centralizado (local):**

\---
http://localhost:8080/swagger-ui.html
---

|Microservicio|URL API Docs (vía Gateway)|
|-|-|
|Auth|http://localhost:8080/auth/v3/api-docs|
|Usuarios|http://localhost:8080/users/v3/api-docs|
|Stock|http://localhost:8080/stock/v3/api-docs|
|Productos|http://localhost:8080/productos/v3/api-docs|
|Categorías|http://localhost:8080/categorias/v3/api-docs|
|Bodegas|http://localhost:8080/bodegas/v3/api-docs|
|Proveedores|http://localhost:8080/proveedores/v3/api-docs|
|Entradas|http://localhost:8080/entradas/v3/api-docs|
|Salidas|http://localhost:8080/salidas/v3/api-docs|
|Transferencias|http://localhost:8080/transferencias/v3/api-docs|
|Reportes|http://localhost:8080/reportes/v3/api-docs|





## Instrucciones de Ejecución



### Requisitos previos

* Java 17+
* Maven 3.8+
* IntelliJ IDEA o VS Code con extensiones Java
* Docker Desktop (opcional, para despliegue containerizado)
* Postman u otro cliente REST (para pruebas)
* Acceso a internet (para descargar dependencias Maven y conectar a la BD en EC2)





### Ejecución local (desde IDE)



1. Clona el repositorio:

&#x20;  bash
   git clone <URL\_DEL\_REPOSITORIO>
   cd BGInventory
   

2. Abre cada microservicio como proyecto Maven independiente en el IDE.

3. Configura las variables de entorno o el archivo application.properties de cada servicio si es necesario (ver sección de configuración).

4. Ejecuta los microservicios en el siguiente orden recomendado:


   1. ms-auth          (puerto 8081)
   2. ms-usuarios      (puerto 8082)
   3. ms-categorias    (puerto 8085)
   4. ms-proveedores   (puerto 8087)
   5. ms-productos     (puerto 8084)
   6. ms-bodegas       (puerto 8086)
   7. ms-stock         (puerto 8083)
   8. ms-entradas      (puerto 8088)
   9. ms-salidas       (puerto 8089)
   10. ms-transferencias (puerto 8090)
   11. ms-reportes     (puerto 8091)
   12. api-gateway     (puerto 8080)  ← iniciar último
   

5. Verifica que todos los servicios estén activos accediendo a:


   http://localhost:8080/swagger-ui.html
   



### Ejecución con Docker (por microservicio)



Dentro de cada carpeta de microservicio que contenga un Dockerfile:

&#x20; bash


  Construir la imagen
  docker build -t bginventory/<nombre-servicio>:latest .

 Ejecutar el contenedor


docker run -p <puerto>:<puerto> bginventory/<nombre-servicio>:latest


Ejemplo para el API Gateway:



&#x20;  bash
   docker build -t bginventory/apigateway:latest .
   docker run -p 8080:8080 bginventory/apigateway:latest




### Despliegue remoto



Los microservicios están desplegados utilizando una base de datos MySQL en una instancia **AWS EC2** (`44.218.8.19`). Cada servicio se conecta automáticamente a su base de datos correspondiente mediante la configuración en application.properties.



## Configuración YAML / Properties



Cada microservicio gestiona su configuración a través de src/main/resources/application.properties, incluyendo:

* Puerto del servidor (server.port)
* Conexión a base de datos (spring.datasource.\*)
* Configuración de Swagger/OpenAPI (springdoc.\*)
* API Key interna para comunicación entre servicios (internal.api.key)
* URLs de microservicios dependientes (ej. ms.productos.url, ms.bodegas.url)

El **API Gateway** centraliza la configuración de rutas en su propio application.properties, definiendo predicados, prefijos de ruta y URLs destino de cada microservicio.



> Para configurar el proyecto en un entorno diferente, copia application-example.properties (disponible en ms-auth) y completa los valores requeridos.



## Pruebas Unitarias



Las pruebas se encuentran en src/test/java de cada microservicio. Se implementaron usando **JUnit 5** y **Mockito**, siguiendo la estructura **Given–When–Then**.

Para ejecutar las pruebas de un microservicio:



EN EL IDE (INTELIJJ) DIRIGIRSE A 'src/test/java/service' -> Dar click derecho en la clase y clickear "RUN"



## Tecnologías utilizadas



|Tecnología|Uso|
|-|-|
|Spring Boot 3|Framework base de cada microservicio|
|Spring Cloud Gateway|API Gateway y enrutamiento|
|Spring Data JPA / Hibernate|Persistencia de datos|
|MySQL (AWS EC2)|Base de datos relacional|
|WebClient|Comunicación REST entre microservicios|
|springdoc-openapi|Documentación Swagger/OpenAPI|
|JUnit 5 + Mockito|Pruebas unitarias|
|Docker|Contenedorización de servicios|
|GitHub|Control de versiones y colaboración|
|Trello|Gestión de tareas y avance del equipo|



