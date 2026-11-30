-- Esquema de la base de datos del catálogo de Shoppipai.
-- Motor: MySQL 8.0. Codificación: utf8mb4.
-- Uso: mysql -u shoppipai -p shoppipai < db/esquema.sql

CREATE DATABASE IF NOT EXISTS shoppipai
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE shoppipai;

CREATE TABLE IF NOT EXISTS producto (
    id     INT           NOT NULL AUTO_INCREMENT,
    modelo VARCHAR(60)   NOT NULL,
    marca  VARCHAR(40)   NOT NULL,
    precio DECIMAL(9, 2) NOT NULL,
    stock  SMALLINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- Datos iniciales del catálogo. La cláusula ON DUPLICATE KEY UPDATE permite
-- ejecutar el script varias veces sin duplicar registros.
INSERT INTO producto (id, modelo, marca, precio, stock) VALUES
    (1, 'Runner Lite 24', 'Shoppipai', 189900.00, 35),
    (2, 'Classic Paseo',   'Shoppipai', 129900.00, 75),
    (3, 'Trail Andes',     'Shoppipai', 239900.00, 25)
ON DUPLICATE KEY UPDATE
    modelo = VALUES(modelo),
    marca  = VALUES(marca),
    precio = VALUES(precio),
    stock  = VALUES(stock);

SELECT id, modelo, marca, precio, stock FROM producto ORDER BY id;
