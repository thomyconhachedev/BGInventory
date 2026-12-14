-- ============================================================
-- BGInventory — Inicialización de MySQL en contenedor
-- Se ejecuta automáticamente la primera vez que levanta el
-- servicio `db` del docker-compose (carpeta docker-entrypoint-initdb.d).
-- Crea una base de datos y un usuario dedicado por microservicio.
-- Las tablas las crea Hibernate (spring.jpa.hibernate.ddl-auto=update).
-- ============================================================

CREATE DATABASE IF NOT EXISTS authdb           CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS usersdb          CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS stockdb          CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS productosdb      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS categoriasdb     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bodegasdb        CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS proveedoresdb    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS entradasdb       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS salidasdb        CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS transferenciasdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS reportesdb       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Usuarios por microservicio (solo accesibles desde la red interna de Docker)
CREATE USER IF NOT EXISTS 'authms'           @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'userms'           @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'stockms'          @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'productosms'      @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'categoriasms'     @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'bodegasms'        @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'proveedoresms'    @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'entradasms'       @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'salidasms'        @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'transferenciasms' @'%' IDENTIFIED BY 'Duocuc12345.';
CREATE USER IF NOT EXISTS 'reportesms'       @'%' IDENTIFIED BY 'Duocuc12345.';

GRANT ALL PRIVILEGES ON authdb.*           TO 'authms'@'%';
GRANT ALL PRIVILEGES ON usersdb.*          TO 'userms'@'%';
GRANT ALL PRIVILEGES ON stockdb.*          TO 'stockms'@'%';
GRANT ALL PRIVILEGES ON productosdb.*      TO 'productosms'@'%';
GRANT ALL PRIVILEGES ON categoriasdb.*     TO 'categoriasms'@'%';
GRANT ALL PRIVILEGES ON bodegasdb.*        TO 'bodegasms'@'%';
GRANT ALL PRIVILEGES ON proveedoresdb.*    TO 'proveedoresms'@'%';
GRANT ALL PRIVILEGES ON entradasdb.*       TO 'entradasms'@'%';
GRANT ALL PRIVILEGES ON salidasdb.*        TO 'salidasms'@'%';
GRANT ALL PRIVILEGES ON transferenciasdb.* TO 'transferenciasms'@'%';
GRANT ALL PRIVILEGES ON reportesdb.*       TO 'reportesms'@'%';

FLUSH PRIVILEGES;

-- ============================================================
-- Semilla requerida por ms-reportes (ReporteService.guardarReporte
-- hace findByNombreTipo("STOCK"/"ENTRADA"/"SALIDA") y lanza 500
-- si la fila no existe). Se crea la tabla aquí para que Hibernate
-- (ddl-auto=update) la detecte ya existente al arrancar.
-- ============================================================
CREATE TABLE IF NOT EXISTS reportesdb.tipo_reporte (
    id_tipo     BIGINT NOT NULL AUTO_INCREMENT,
    nombre_tipo VARCHAR(255),
    PRIMARY KEY (id_tipo)
) ENGINE=InnoDB;

INSERT INTO reportesdb.tipo_reporte (nombre_tipo)
SELECT * FROM (
    SELECT 'STOCK'   AS nombre_tipo
    UNION ALL SELECT 'ENTRADA'
    UNION ALL SELECT 'SALIDA'
) AS semilla
WHERE NOT EXISTS (SELECT 1 FROM reportesdb.tipo_reporte);
