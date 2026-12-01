-- Base de datos Zapatería Castillo Blanco (MySQL)
-- Las claves de los usuarios de prueba están cifradas con BCrypt (formato {bcrypt} de Spring Security).
--   carlos / adm123  (Administrador)
--   laura  / 12345   (Empleado)

CREATE DATABASE IF NOT EXISTS zapateria;
USE zapateria;

CREATE TABLE IF NOT EXISTS Rol (
    idRol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS Usuario (
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    login VARCHAR(50) NOT NULL UNIQUE,
    clave VARCHAR(255) NOT NULL,
    idRol INT,
    FOREIGN KEY (idRol) REFERENCES Rol(idRol) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Producto (
    idProducto INT AUTO_INCREMENT PRIMARY KEY,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    color VARCHAR(30),
    talla VARCHAR(10),
    precio DECIMAL(10, 2) NOT NULL CHECK (precio > 0),
    cantidadDisponible INT NOT NULL DEFAULT 0 CHECK (cantidadDisponible >= 0)
);

CREATE TABLE IF NOT EXISTS MovimientoInventario (
    idMovimiento INT AUTO_INCREMENT PRIMARY KEY,
    tipoMovimiento VARCHAR(50) NOT NULL,
    cantidad INT NOT NULL,
    fecha DATE NOT NULL,
    idUsuario INT,
    idProducto INT,
    FOREIGN KEY (idUsuario) REFERENCES Usuario(idUsuario) ON DELETE SET NULL,
    FOREIGN KEY (idProducto) REFERENCES Producto(idProducto) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS ReporteInventario (
    idReporte INT AUTO_INCREMENT PRIMARY KEY,
    fechaInicio DATE NOT NULL,
    fechaFin DATE NOT NULL,
    tipoReporte VARCHAR(100) NOT NULL
);

INSERT INTO Rol (nombre) VALUES ('Administrador'), ('Empleado');

INSERT INTO Usuario (nombre, correo, login, clave, idRol) VALUES
('Carlos Mendoza', 'carlos.mendoza@gmail.com', 'carlos', '{bcrypt}$2a$10$EqNJtmnPH6oBNDjKSZufhek8EaFF42D4eI3At0z/X/k/LuwVi8fve', 1),
('Laura Gomez', 'laura.gomez@hotmail.com', 'laura', '{bcrypt}$2a$10$Oki/7c5MzLsydrrs.d91CujoCKGQQeIDF.C4lPYEMczL86vBUhoR.', 2);

INSERT INTO Producto (marca, modelo, color, talla, precio, cantidadDisponible) VALUES
('Nike', 'Air Max 90', 'Negro/Blanco', '40', 129.99, 50),
('Adidas', 'Ultraboost', 'Azul Marino', '42', 179.50, 30),
('Puma', 'Suede Classic', 'Rojo', '41', 75.00, 15),
('Under Armour', 'Charged', 'Gris', '39', 85.00, 0);

INSERT INTO MovimientoInventario (tipoMovimiento, cantidad, fecha, idUsuario, idProducto) VALUES
('Entrada', 50, '2026-11-01', 1, 1),
('Entrada', 30, '2026-11-02', 2, 2),
('Entrada', 15, '2026-11-05', 2, 3),
('Salida', 5, '2026-11-10', 2, 1);

INSERT INTO ReporteInventario (fechaInicio, fechaFin, tipoReporte) VALUES
('2026-11-01', '2026-11-15', 'Reporte General de Existencias'),
('2026-11-01', '2026-11-10', 'Reporte Diario de Movimientos');
