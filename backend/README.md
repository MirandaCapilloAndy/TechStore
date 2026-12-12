# TechStore · Backend

API REST con **Spring Boot 3.3 · Java 21 · PostgreSQL 14+ · JWT**.

## 1. Crear la base de datos (una sola vez)

En pgAdmin o en `psql`, con el usuario `postgres`:

```sql
CREATE DATABASE techstore ENCODING 'UTF8';
```

(Si prefieres un usuario propio: `CREATE USER techstore WITH PASSWORD 'tu_clave';` y
`ALTER DATABASE techstore OWNER TO techstore;`.)

## 2. Poner tus datos de PostgreSQL

Edita `backend/config/application.yml` (usuario, contraseña, puerto, clave JWT
y contraseña del admin). Spring Boot lo lee solo y no se sube a git.
`config/application.example.yml` es una copia de referencia.

Si prefieres no usar el archivo, también sirven las variables de entorno
`DB_URL`, `DB_USER` y `DB_PASSWORD`.

Flyway crea las tablas y carga el catálogo inicial al arrancar
(`src/main/resources/db/migration`). Las fechas son `TIMESTAMPTZ` (UTC) y el número de pedido sale de la secuencia `order_number_seq`.

## 2. Ejecutar

```powershell
mvn spring-boot:run
```

Variables opcionales: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`,
`CORS_ORIGINS`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`.

Al primer arranque se crea el administrador `admin@techstore.pe`
(contraseña por defecto `Admin123!`, **cámbiala** con `ADMIN_PASSWORD`).

## 3. Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | público |
| GET | `/api/auth/me` | sesión |
| GET | `/api/products`, `/api/products/{id}`, `/api/categories`, `/api/brands` | público |
| GET | `/api/products/admin` | admin (incluye ocultos) |
| POST / PUT / DELETE | `/api/products[/{id}]` | admin (DELETE oculta el producto) |
| POST | `/api/orders` | cliente (descuenta stock) |
| GET | `/api/orders/mine` | cliente |
| GET | `/api/orders` | admin |
| PATCH | `/api/orders/{id}/status` | admin (cancelar devuelve el stock) |
| GET | `/api/inventory/movements` | admin |
| POST | `/api/inventory/adjust` | admin |

Autenticación: cabecera `Authorization: Bearer <token>`.
Los errores devuelven `{ "message": "..." }`.

## Pendiente

Las tablas `addresses`, `carts`, `cart_items` y `reviews` ya existen en el
esquema, pero aún no tienen endpoints.
