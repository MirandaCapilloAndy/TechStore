-- Permite guardar imágenes por URL (las de CDN suelen superar 255 caracteres)
ALTER TABLE products ALTER COLUMN image_url TYPE VARCHAR(1000);
