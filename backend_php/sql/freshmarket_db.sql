-- ============================================================================
-- FreshMarket App - Base de Datos Multi-idioma (MySQL / MariaDB)
-- Soporta múltiples idiomas (es / en) y usuario de app móvil (usu_mvl)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS freshmarket_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE freshmarket_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS lineas_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS usuarios_app;
DROP TABLE IF EXISTS productos_traducciones;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS categorias_traducciones;
DROP TABLE IF EXISTS categorias;
DROP TABLE IF EXISTS idiomas;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Idiomas soportados
CREATE TABLE idiomas (
    codigo VARCHAR(5) NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Categorías y traducciones
CREATE TABLE categorias (
    id INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categorias_codigo (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categorias_traducciones (
    categoria_id INT NOT NULL,
    idioma_codigo VARCHAR(5) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    PRIMARY KEY (categoria_id, idioma_codigo),
    CONSTRAINT fk_cat_trad_cat FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_cat_trad_lang FOREIGN KEY (idioma_codigo) REFERENCES idiomas(codigo) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Productos (atributos neutros) y traducciones
CREATE TABLE productos (
    id INT NOT NULL AUTO_INCREMENT,
    categoria_id INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    imagen_url VARCHAR(255) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT fk_productos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE productos_traducciones (
    producto_id INT NOT NULL,
    idioma_codigo VARCHAR(5) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NOT NULL,
    PRIMARY KEY (producto_id, idioma_codigo),
    CONSTRAINT fk_prod_trad_prod FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_prod_trad_lang FOREIGN KEY (idioma_codigo) REFERENCES idiomas(codigo) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Usuarios de la aplicación móvil (usu_mvl)
CREATE TABLE usuarios_app (
    id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    direccion_defecto VARCHAR(200) NOT NULL DEFAULT '',
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Pedidos y líneas de pedido
CREATE TABLE pedidos (
    id INT NOT NULL AUTO_INCREMENT,
    usuario_id INT NULL,
    cliente_nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    notas VARCHAR(255) NOT NULL DEFAULT '',
    idioma_codigo VARCHAR(5) NOT NULL DEFAULT 'es',
    total DECIMAL(10,2) NOT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedidos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios_app(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_pedidos_idioma FOREIGN KEY (idioma_codigo) REFERENCES idiomas(codigo) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lineas_pedido (
    id INT NOT NULL AUTO_INCREMENT,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    nombre_producto VARCHAR(100) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_lineas_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_lineas_producto FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DATOS DE EJEMPLO (Multi-idioma: es / en)
-- ============================================================================

INSERT INTO idiomas (codigo, nombre, activo) VALUES
('es', 'Español', 1),
('en', 'English', 1);

INSERT INTO categorias (id, codigo) VALUES
(1, 'lacteos'),
(2, 'fruteria'),
(3, 'panaderia'),
(4, 'bebidas'),
(5, 'carniceria'),
(6, 'despensa');

INSERT INTO categorias_traducciones (categoria_id, idioma_codigo, nombre) VALUES
(1, 'es', 'Lácteos'),
(1, 'en', 'Dairy'),
(2, 'es', 'Frutería'),
(2, 'en', 'Produce'),
(3, 'es', 'Panadería'),
(3, 'en', 'Bakery'),
(4, 'es', 'Bebidas'),
(4, 'en', 'Beverages'),
(5, 'es', 'Carnicería'),
(5, 'en', 'Butcher'),
(6, 'es', 'Despensa'),
(6, 'en', 'Pantry');

-- 15 productos variados con imágenes servidas desde el Web Server local
INSERT INTO productos (id, categoria_id, precio, stock, imagen_url, activo) VALUES
(1,  1, 1.15, 42, 'http://10.0.2.2/freshmarket_web/imagenes/leche_entera.jpg', 1),
(2,  2, 2.89, 18, 'http://10.0.2.2/freshmarket_web/imagenes/aguacate.jpg', 1),
(3,  3, 1.40, 25, 'http://10.0.2.2/freshmarket_web/imagenes/pan.jpg', 1),
(4,  4, 1.95, 30, 'http://10.0.2.2/freshmarket_web/imagenes/zumo_naranja_botella_01.jpg', 1),
(5,  5, 5.49, 15, 'http://10.0.2.2/freshmarket_web/imagenes/pollo.jpg', 1),
(6,  1, 2.35, 22, 'http://10.0.2.2/freshmarket_web/imagenes/yogur.jpg', 1),
(7,  2, 1.80, 35, 'http://10.0.2.2/freshmarket_web/imagenes/platano.jpg', 1),
(8,  2, 2.20, 28, 'http://10.0.2.2/freshmarket_web/imagenes/tomate.jpg', 1),
(9,  3, 2.10, 16, 'http://10.0.2.2/freshmarket_web/imagenes/croissant.jpg', 1),
(10, 4, 0.85, 60, 'http://10.0.2.2/freshmarket_web/imagenes/agua.jpg', 1),
(11, 6, 4.95, 20, 'http://10.0.2.2/freshmarket_web/imagenes/aceite.jpg', 1),
(12, 6, 1.25, 45, 'http://10.0.2.2/freshmarket_web/imagenes/spaghetti.jpg', 1),
(13, 1, 3.60, 14, 'http://10.0.2.2/freshmarket_web/imagenes/queso.jpg', 1),
(14, 5, 6.90, 12, 'http://10.0.2.2/freshmarket_web/imagenes/carne_picada.jpg', 1),
(15, 6, 3.40, 24, 'http://10.0.2.2/freshmarket_web/imagenes/cafe.jpg', 1);

INSERT INTO productos_traducciones (producto_id, idioma_codigo, nombre, descripcion) VALUES
(1, 'es', 'Leche Entera Asturiana 1L', 'Brick de leche entera UHT de origen nacional, rica en calcio.'),
(1, 'en', 'Whole Milk 1L', 'UHT whole milk carton of national origin, rich in calcium.'),

(2, 'es', 'Aguacate Hass (Malla 500g)', 'Aguacate maduro en su punto listo para consumir en ensaladas o tostadas.'),
(2, 'en', 'Hass Avocados (500g Net)', 'Ripe avocados ready to eat in salads or on toast.'),

(3, 'es', 'Pan Rústico Masa Madre', 'Barra horneada diariamente con fermentación lenta de masa madre.'),
(3, 'en', 'Sourdough Rustic Bread', 'Daily baked loaf crafted with slow sourdough fermentation.'),

(4, 'es', 'Zumo de Naranja Natural 1L', 'Zumo 100% exprimido sin azúcares añadidos ni conservantes.'),
(4, 'en', 'Fresh Orange Juice 1L', '100% squeezed orange juice with no added sugar or preservatives.'),

(5, 'es', 'Pechuga de Pollo de Corral 500g', 'Filetes frescos de pechuga de pollo criados en libertad.'),
(5, 'en', 'Free-Range Chicken Breast 500g', 'Fresh free-range chicken breast fillets ready to cook.'),

(6, 'es', 'Yogur Griego Natural (Pack 4)', 'Yogur cremoso estilo griego elaborado con leche fresca pasteurizada.'),
(6, 'en', 'Plain Greek Yogurt (4-Pack)', 'Creamy Greek-style yogurt made with fresh pasteurized milk.'),

(7, 'es', 'Plátano de Canarias (1 kg)', 'Plátano dulce con indicación geográfica protegida, fuente de potasio.'),
(7, 'en', 'Canary Islands Bananas (1 kg)', 'Sweet bananas rich in potassium and natural energy.'),

(8, 'es', 'Tomate Rama Seleccionado (1 kg)', 'Tomates frescos de huerta en rama con aroma intenso.'),
(8, 'en', 'Vine Tomatoes (1 kg)', 'Fresh garden vine tomatoes with rich aroma.'),

(9, 'es', 'Croissant de Mantequilla (4 uds)', 'Bollería artesana hojaldrada con mantequilla fresca.'),
(9, 'en', 'Butter Croissants (4 pcs)', 'Artisan flaky pastries baked with fresh butter.'),

(10, 'es', 'Agua Mineral Natural 1.5L', 'Agua mineral de mineralización débil procedente de manantial.'),
(10, 'en', 'Natural Mineral Water 1.5L', 'Low-mineralization natural spring water.'),

(11, 'es', 'Aceite de Oliva Virgen Extra 750ml', 'Aceite de primera presión en frío ideal para crudo y cocina.'),
(11, 'en', 'Extra Virgin Olive Oil 750ml', 'Cold-pressed olive oil ideal for dressings and cooking.'),

(12, 'es', 'Espaguetis de Trigo Duro 500g', 'Pasta italiana tradicional elaborada con sémola de trigo duro.'),
(12, 'en', 'Durum Wheat Spaghetti 500g', 'Traditional Italian pasta crafted from durum wheat semolina.'),

(13, 'es', 'Queso Curado de Oveja 250g', 'Cuña de queso curado con 6 meses de maduración.'),
(13, 'en', 'Aged Sheep Cheese 250g', 'Wedge of cured sheep cheese aged for 6 months.'),

(14, 'es', 'Carne Picada Mixta 500g', 'Preparado fresco de vacuno y cerdo ideal para salsas y hamburguesas.'),
(14, 'en', 'Mixed Ground Meat 500g', 'Fresh beef and pork blend ideal for sauces and burgers.'),

(15, 'es', 'Café Molido Natural 250g', 'Tueste natural equilibrado con notas de cacao y frutos secos.'),
(15, 'en', 'Ground Roasted Coffee 250g', 'Balanced natural roast coffee with cocoa and nutty notes.');

-- Usuario de la app móvil: usu_mvl (contraseña: 1234)
INSERT INTO usuarios_app (id, username, password_hash, nombre_completo, direccion_defecto, activo) VALUES
(1, 'usu_mvl', '$2y$12$wP/wIueO/4mHm/Erz1pj0.FbC47bO2h.TXSylL9pO9Zk0hozgk9Ey', 'Usuario Móvil FreshMarket', 'Calle Mayor 14, 3ºB', 1);

-- Pedido inicial de ejemplo
INSERT INTO pedidos (id, usuario_id, cliente_nombre, direccion, notas, idioma_codigo, total, fecha_pedido) VALUES
(1, 1, 'Usuario Móvil FreshMarket', 'Calle Mayor 14, 3ºB', 'Entregar por la tarde', 'es', 5.19, NOW());

INSERT INTO lineas_pedido (pedido_id, producto_id, nombre_producto, cantidad, precio_unitario) VALUES
(1, 1, 'Leche Entera Asturiana 1L', 2, 1.15),
(1, 2, 'Aguacate Hass (Malla 500g)', 1, 2.89);
