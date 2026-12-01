PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS categoria (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE
);


CREATE TABLE IF NOT EXISTS proveedor (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL
);


CREATE TABLE IF NOT EXISTS producto (
    codigo_barra TEXT PRIMARY KEY,
    nombre TEXT NOT NULL,
    marca TEXT,
    precio REAL NOT NULL CHECK (precio > 0),
    existencia INTEGER NOT NULL CHECK (existencia >= 0),
    tipo_producto TEXT NOT NULL CHECK (tipo_producto IN ('GRAVADO', 'EXENTO', 'PERECEDERO')),
    fecha_vencimiento TEXT, 
    id_categoria INTEGER NOT NULL,
    id_proveedor INTEGER NOT NULL,
    FOREIGN KEY (id_categoria) REFERENCES categoria(id) ON DELETE RESTRICT,
    FOREIGN KEY (id_proveedor) REFERENCES proveedor(id) ON DELETE RESTRICT
);


CREATE TABLE IF NOT EXISTS entrada_inventario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_proveedor INTEGER NOT NULL,
    codigo_barra_producto TEXT NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    fecha TEXT NOT NULL,
    FOREIGN KEY (id_proveedor) REFERENCES proveedor(id) ON DELETE RESTRICT,
    FOREIGN KEY (codigo_barra_producto) REFERENCES producto(codigo_barra) ON DELETE RESTRICT
);


CREATE TABLE IF NOT EXISTS venta (
    numero INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha TEXT NOT NULL,
    subtotal REAL NOT NULL,
    impuesto REAL NOT NULL,
    total REAL NOT NULL
);


CREATE TABLE IF NOT EXISTS detalle_venta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_venta INTEGER NOT NULL,
    codigo_barra_producto TEXT NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unitario REAL NOT NULL,
    impuesto REAL NOT NULL,
    FOREIGN KEY (numero_venta) REFERENCES venta(numero) ON DELETE CASCADE,
    FOREIGN KEY (codigo_barra_producto) REFERENCES producto(codigo_barra) ON DELETE RESTRICT
);


INSERT OR IGNORE INTO categoria (id, nombre) VALUES
(1, 'Lácteos y Refrigerados'),
(2, 'Granos Básicos y Canasta'),
(3, 'Bebidas y Refrescos'),
(4, 'Snacks y Golosinas'),
(5, 'Limpieza y Hogar');

INSERT OR IGNORE INTO proveedor (id, nombre, telefono) VALUES
(1, 'Distribuidora Sula S.A.', '2550-1122'),
(2, 'Comercializadora Hondureña de Granos', '2552-3344'),
(3, 'Embotelladora de Sula (EMSULA)', '2556-7788'),
(4, 'Inversiones y Limpieza del Norte', '2558-9900');


INSERT OR IGNORE INTO producto (codigo_barra, nombre, marca, precio, existencia, tipo_producto, fecha_vencimiento, id_categoria, id_proveedor) VALUES
('7401001100101', 'Leche Entera UHT 1L', 'Sula', 32.00, 25, 'PERECEDERO', date('now', '+15 days'), 1, 1),
('7401001100102', 'Yogurt Fresa 500ml', 'Sula', 28.00, 8, 'PERECEDERO', date('now', '+2 days'), 1, 1), 
('7401001100103', 'Queso Crema 200g', 'Ceteco', 45.00, 4, 'PERECEDERO', date('now', '-2 days'), 1, 1), 
('7401001100104', 'Crema Ácida 250ml', 'Leyde', 22.00, 3, 'PERECEDERO', date('now', '+1 days'), 1, 1), 
('7402002200201', 'Arroz Blanco 1 lb', 'Progreso', 14.50, 50, 'EXENTO', NULL, 2, 2),
('7402002200202', 'Frijoles Rojos 1 lb', 'Del Campo', 18.00, 40, 'EXENTO', NULL, 2, 2),
('7402002200203', 'Azúcar Morena 2 lb', 'El Cañal', 26.00, 35, 'EXENTO', NULL, 2, 2),
('7402002200204', 'Harina de Maíz 1 kg', 'Maseca', 24.00, 3, 'EXENTO', NULL, 2, 2), 
('737628064502',  'Fideos de Arroz Thai', 'Thai Kitchen', 65.00, 15, 'GRAVADO', NULL, 2, 2),
('7403003300301', 'Refresco Cola 2L', 'Pepsi', 42.00, 30, 'GRAVADO', NULL, 3, 3),
('7404004400401', 'Papas Fritas Clásicas 150g', 'Zambos', 30.00, 20, 'GRAVADO', NULL, 4, 3),
('7405005500501', 'Detergente en Polvo 1kg', 'Xtra', 55.00, 2, 'GRAVADO', NULL, 5, 4); 


INSERT OR IGNORE INTO entrada_inventario (id, id_proveedor, codigo_barra_producto, cantidad, fecha) VALUES
(1, 1, '7401001100101', 25, datetime('now', '-3 days')),
(2, 2, '7402002200201', 50, datetime('now', '-3 days')),
(3, 3, '7403003300301', 30, datetime('now', '-2 days')),
(4, 4, '7405005500501', 10, datetime('now', '-2 days'));


INSERT OR IGNORE INTO venta (numero, fecha, subtotal, impuesto, total) VALUES
(1, datetime('now', '-2 hours'), 74.50, 6.30, 80.80),
(2, datetime('now', '-1 hours'), 60.00, 9.00, 69.00);

INSERT OR IGNORE INTO detalle_venta (id, numero_venta, codigo_barra_producto, cantidad, precio_unitario, impuesto) VALUES
(1, 1, '7402002200201', 1, 14.50, 0.00),
(2, 1, '7403003300301', 1, 42.00, 6.30),
(3, 1, '7402002200202', 1, 18.00, 0.00),
(4, 2, '7404004400401', 2, 30.00, 9.00);
