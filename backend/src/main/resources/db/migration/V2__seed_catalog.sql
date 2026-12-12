-- Catálogo inicial (mismos datos que tenía frontend/src/data/products.ts)

INSERT INTO categories (name, code_prefix) VALUES
    ('Laptops', 'LAP'), ('Desktops', 'DES'), ('Monitores', 'MON'), ('Teclados', 'TEC'),
    ('Mouse', 'MOU'), ('Auriculares', 'AUR'), ('Almacenamiento', 'ALM'), ('Redes', 'RED'),
    ('Impresoras', 'IMP'), ('Accesorios', 'ACC');

INSERT INTO brands (name) VALUES
    ('Dell'), ('Lenovo'), ('Samsung'), ('HP'), ('Logitech'), ('ASUS'), ('Sony'), ('TP-Link'), ('Epson');

CREATE TEMPORARY TABLE seed_products (
    id             INT,
    name           VARCHAR(160),
    brand          VARCHAR(60),
    category       VARCHAR(60),
    price          DECIMAL(10, 2),
    original_price DECIMAL(10, 2),
    stock          INT,
    description    VARCHAR(255),
    image          VARCHAR(255)
);

INSERT INTO seed_products VALUES
 (1,  'Dell XPS 15 9530',           'Dell',     'Laptops',        6269.97, 7124.96, 12, 'Laptop profesional con pantalla OLED de 15.6 pulgadas.', 'dell-xps-15.jpg'),
 (2,  'Lenovo ThinkPad X1 Carbon',  'Lenovo',   'Laptops',        5445.00, 6187.50,  8, 'Ultrabook empresarial ultraligero.', 'Lenovo%20ThinkPad%20X1%20Carbon.jpg'),
 (3,  'Samsung Odyssey G7 32″',     'Samsung',  'Monitores',      2744.97, 3119.28,  5, 'Monitor gaming curvo de alta tasa de refresco.', 'Samsung%20Odyssey%20G7%2032.jpg'),
 (4,  'HP EliteDesk 800 G9',        'HP',       'Desktops',      4286.70, 4871.25,  3, 'PC empresarial de alto rendimiento.', 'HP%20EliteDesk%20800%20G9.jpg'),
 (5,  'Logitech MX Keys Advanced',  'Logitech', 'Teclados',        412.46,  468.75, 25, 'Teclado inalámbrico retroiluminado.', 'Logitech%20MX%20Keys%20Advanced.jpg'),
 (6,  'Logitech MX Master 3S',      'Logitech', 'Mouse',           337.46,  383.48, 30, 'Mouse ergonómico de alta precisión.', 'Logitech%20MX%20Master%203S.jpg'),
 (7,  'ASUS ROG Zephyrus G16',      'ASUS',     'Laptops',        7256.70, 8246.25,  4, 'Laptop gamer potente y ligera.', 'ASUS%20ROG%20Zephyrus%20G16.png'),
 (8,  'Sony WH-1000XM5',            'Sony',     'Auriculares',    1399.00, 1590.00,  9, 'Auriculares con cancelación de ruido.', 'Sony%20WH-1000XM5.jpg'),
 (9,  'Samsung SSD 990 PRO 1TB',    'Samsung',  'Almacenamiento',  469.00,  532.95, 18, 'Unidad SSD NVMe de alta velocidad.', 'Samsung%20SSD%20990%20PRO%201TB.jpg'),
 (10, 'TP-Link Archer AX55',        'TP-Link',  'Redes',           329.00,  373.86, 11, 'Router Wi-Fi 6 para el hogar.', 'TP-Link%20Archer%20AX55.jpg'),
 (11, 'Epson EcoTank L3250',        'Epson',    'Impresoras',      899.00, 1021.59,  6, 'Impresora multifuncional de tanque de tinta.', 'Epson%20EcoTank%20L3250.jpg');

INSERT INTO products (id, sku, name, category_id, brand_id, price, original_price, stock, description, image_url)
SELECT s.id,
       CONCAT(c.code_prefix, '-', LPAD(s.id::text, 4, '0')),
       s.name, c.id, b.id, s.price, s.original_price, s.stock, s.description,
       CONCAT('/images/products/', s.image)
FROM seed_products s
JOIN categories c ON c.name = s.category
JOIN brands b ON b.name = s.brand;

INSERT INTO stock_movements (product_id, type, quantity, stock_before, stock_after, note)
SELECT id, 'INITIAL', stock, 0, stock, 'Stock inicial del catálogo' FROM products;

DROP TABLE seed_products;

-- Los ids del catálogo se insertaron a mano: se avanzan los contadores
SELECT setval(pg_get_serial_sequence('products', 'id'), (SELECT MAX(id) FROM products));
SELECT setval(pg_get_serial_sequence('categories', 'id'), (SELECT MAX(id) FROM categories));
SELECT setval(pg_get_serial_sequence('brands', 'id'), (SELECT MAX(id) FROM brands));
