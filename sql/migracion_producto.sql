-- Solo si la base "zapateria" YA existe (para instalaciones nuevas basta con zapateria.sql).
-- RF08: un producto con movimientos no debe poder borrarse (antes ON DELETE CASCADE borraba el historial).
USE zapateria;

-- 1) Ver el nombre real de la llave foránea de idProducto:
--    SHOW CREATE TABLE MovimientoInventario;
--    (normalmente es MovimientoInventario_ibfk_2)
ALTER TABLE MovimientoInventario DROP FOREIGN KEY MovimientoInventario_ibfk_2;
ALTER TABLE MovimientoInventario
    ADD CONSTRAINT fk_movimiento_producto
    FOREIGN KEY (idProducto) REFERENCES Producto(idProducto) ON DELETE RESTRICT;

-- 2) Integridad de datos de Producto (RNF09)
ALTER TABLE Producto MODIFY cantidadDisponible INT NOT NULL DEFAULT 0;
ALTER TABLE Producto ADD CONSTRAINT chk_producto_precio CHECK (precio > 0);
ALTER TABLE Producto ADD CONSTRAINT chk_producto_cantidad CHECK (cantidadDisponible >= 0);
