-- =============================================================================
-- PROYECTO: Sistema de Gestión de Inventario y Ventas para Supermercado
-- ARCHIVO: schema_and_data.sql
-- =============================================================================

DROP DATABASE IF EXISTS supermercado_db;
CREATE DATABASE supermercado_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE supermercado_db;

-- 1. TABLA: CATEGORIA
CREATE TABLE CATEGORIA (
    id_categoria INT AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_categoria PRIMARY KEY (id_categoria),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- 2. TABLA: PROVEEDOR
CREATE TABLE PROVEEDOR (
    id_proveedor INT AUTO_INCREMENT,
    rfc VARCHAR(13) NOT NULL,
    razon_social VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (id_proveedor),
    CONSTRAINT uq_proveedor_rfc UNIQUE (rfc)
) ENGINE=InnoDB;

-- 3. TABLA: PRODUCTO
CREATE TABLE PRODUCTO (
    id_producto INT AUTO_INCREMENT,
    codigo_barras VARCHAR(30) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    stock_actual INT NOT NULL,
    stock_minimo INT NOT NULL DEFAULT 5,
    id_categoria INT NOT NULL,
    id_proveedor INT NOT NULL,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto),
    CONSTRAINT uq_producto_codigo UNIQUE (codigo_barras),
    CONSTRAINT chk_producto_precio CHECK (precio_unitario > 0),
    CONSTRAINT chk_producto_stock CHECK (stock_actual >= 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) 
        REFERENCES CATEGORIA (id_categoria) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor) 
        REFERENCES PROVEEDOR (id_proveedor) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. TABLA: CLIENTE
CREATE TABLE CLIENTE (
    id_cliente INT AUTO_INCREMENT,
    rfc_o_curp VARCHAR(18) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    apellido_paterno VARCHAR(60) NOT NULL,
    apellido_materno VARCHAR(60) NULL,
    telefono VARCHAR(15) NULL,
    email VARCHAR(100) NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_documento UNIQUE (rfc_o_curp)
) ENGINE=InnoDB;

-- 5. TABLA: VENTA
CREATE TABLE VENTA (
    id_venta INT AUTO_INCREMENT,
    folio VARCHAR(20) NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) NOT NULL,
    iva DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    metodo_pago VARCHAR(20) NOT NULL,
    id_cliente INT NOT NULL,
    CONSTRAINT pk_venta PRIMARY KEY (id_venta),
    CONSTRAINT uq_venta_folio UNIQUE (folio),
    CONSTRAINT chk_venta_metodo CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA')),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) 
        REFERENCES CLIENTE (id_cliente) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. TABLA: DETALLE_VENTA
CREATE TABLE DETALLE_VENTA (
    id_detalle INT AUTO_INCREMENT,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    importe DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_detalle_venta PRIMARY KEY (id_detalle),
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) 
        REFERENCES VENTA (id_venta) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) 
        REFERENCES PRODUCTO (id_producto) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =============================================================================
-- POBLADO DE DATOS (DML - Mínimo 3 registros consistentes por tabla)
-- =============================================================================

-- Cargas para CATEGORIA
INSERT INTO CATEGORIA (nombre, descripcion, estado) VALUES
('Lácteos y Huevos', 'Productos refrigerados derivados de leche y huevos frescos', TRUE),
('Abarrotes y Granos', 'Alimentos secos, pastas, cereales y enlatados', TRUE),
('Frutas y Verduras', 'Perecederos agrícolas frescos y de temporada', TRUE),
('Limpieza del Hogar', 'Artículos detergentes, desinfectantes y jarciería', TRUE);

-- Cargas para PROVEEDOR
INSERT INTO PROVEEDOR (rfc, razon_social, telefono, email, direccion) VALUES
('LAL850212AB1', 'Lala Distribuidora S.A. de C.V.', '5551234567', 'contacto@lala.com.mx', 'Calz. Vallejo 120, CDMX'),
('BIM760815XY9', 'Grupo Bimbo S.A.B. de C.V.', '5559876543', 'pedidos@bimbo.com', 'Prolongación Paseo Reforma 1000, CDMX'),
('COL920310JK3', 'Colgate-Palmolive S.A. de C.V.', '5554567890', 'atencion@colpal.com', 'Av. Ejército Nacional 843, CDMX');

-- Cargas para PRODUCTO
INSERT INTO PRODUCTO (codigo_barras, nombre, precio_unitario, stock_actual, stock_minimo, id_categoria, id_proveedor) VALUES
('7501020512341', 'Leche Entera Ultra Pasteurizada 1L', 26.50, 150, 20, 1, 1),
('7501000112233', 'Pan Blanco Tradicional 680g', 42.00, 80, 15, 2, 2),
('7501035914567', 'Detergente Líquido Multiusos 1L', 38.50, 45, 10, 4, 3),
('7501020598765', 'Queso Panela Artesanal 400g', 58.00, 30, 8, 1, 1);

-- Cargas para CLIENTE
INSERT INTO CLIENTE (rfc_o_curp, nombre, apellido_paterno, apellido_materno, telefono, email) VALUES
('XAXX010101000', 'Público', 'General', 'Ventas', '5500000000', 'ventas@supermarket.com'),
('GARC991006HDF', 'Carlos', 'García', 'López', '5511223344', 'carlos.garcia@email.com'),
('MERN980514MDF', 'Natalia', 'Mendoza', 'Rojas', '5599887766', 'natalia.mendoza@email.com');

-- Cargas para VENTA
INSERT INTO VENTA (folio, fecha_registro, subtotal, iva, total, metodo_pago, id_cliente) VALUES
('V-2026-0001', '2026-09-08 10:30:00', 95.00, 15.20, 110.20, 'EFECTIVO', 1),
('V-2026-0002', '2026-09-09 14:15:22', 42.00, 6.72, 48.72, 'TARJETA', 2),
('V-2026-0003', '2026-09-10 18:45:10', 123.00, 19.68, 142.68, 'TRANSFERENCIA', 3);

-- Cargas para DETALLE_VENTA
INSERT INTO DETALLE_VENTA (id_venta, id_producto, cantidad, precio_unitario, importe) VALUES
(1, 1, 2, 26.50, 53.00),
(1, 2, 1, 42.00, 42.00),
(2, 2, 1, 42.00, 42.00),
(3, 3, 1, 38.50, 38.50),
(3, 1, 1, 26.50, 26.50),
(3, 4, 1, 58.00, 58.00);

-- Comprobación de integridad
SELECT 'CATEGORIA' AS Tabla, COUNT(*) AS Total FROM CATEGORIA
UNION ALL
SELECT 'PROVEEDOR', COUNT(*) FROM PROVEEDOR
UNION ALL
SELECT 'PRODUCTO', COUNT(*) FROM PRODUCTO
UNION ALL
SELECT 'CLIENTE', COUNT(*) FROM CLIENTE
UNION ALL
SELECT 'VENTA', COUNT(*) FROM VENTA
UNION ALL
SELECT 'DETALLE_VENTA', COUNT(*) FROM DETALLE_VENTA;

/*
USE supermercado_db;

SELECT * FROM CATEGORIA;
SELECT * FROM PROVEEDOR;
SELECT * FROM PRODUCTO;
SELECT * FROM CLIENTE;
SELECT * FROM VENTA;
SELECT * FROM DETALLE_VENTA;*/