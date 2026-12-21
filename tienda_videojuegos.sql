-- CREACIÓN DE LA BD
CREATE DATABASE tienda_videojuegos CHARSET utf8mb4 COLLATE utf8mb4_spanish2_ci;
-- ACTIVAR LA BD
USE tienda_videojuegos;
-- CREAR TABLA videojuegos;
CREATE TABLE videojuegos(
	idVideojuego INT AUTO_INCREMENT,
    titulo VARCHAR(100) NOT NULL,
    plataforma VARCHAR(45) NOT NULL,
    precio DECIMAL(6,2) NOT NULL,
    PRIMARY KEY (idVideojuego)
);
-- CREAR USUARIO
CREATE USER 'adminTienda'@'localhost' IDENTIFIED BY 'Studium2025';

GRANT SELECT, INSERT, UPDATE, DELETE ON tienda_videojuegos.* TO 'adminTienda'@'localhost';

FLUSH PRIVILEGES;