# Despliegue de TechStore (Supabase + Render)

- **Base de datos:** Supabase (ya cargada con `backend/db/supabase.sql`).
- **Backend (Spring Boot):** Render, servicio web con Docker.
- **Frontend (React):** Render, sitio estático.

## 1. Subir el código a GitHub

Crea un repositorio vacío (privado) en GitHub y, desde esta carpeta:

```powershell
git init -b main
git add .
git status --short   # NO deben aparecer application.yml ni supabase.sql
git commit -m "TechStore"
git remote add origin https://github.com/<tu-usuario>/<tu-repo>.git
git push -u origin main
```

## 2. Crear los servicios en Render

1. Render → **New → Blueprint** → elige el repositorio. Lee `render.yaml` y crea
   `techstore-api` (backend) y `techstore-web` (frontend).
2. Rellena las variables cuando las pida:

| Servicio | Variable | Valor |
|---|---|---|
| techstore-api | `DB_URL` | `jdbc:postgresql://<host-session-pooler>:5432/postgres` |
| techstore-api | `DB_USER` | `postgres.<id-del-proyecto>` |
| techstore-api | `DB_PASSWORD` | la contraseña de la base en Supabase |
| techstore-api | `CORS_ORIGINS` | URL del frontend, ej. `https://techstore-web.onrender.com` |
| techstore-web | `VITE_API_URL` | URL del backend, ej. `https://techstore-api.onrender.com` |

   `JWT_SECRET` se genera solo. El host y el usuario salen en Supabase → **Connect → Session pooler**
   (no uses el Transaction pooler, puerto 6543).
3. Si Render cambia el nombre de las URLs, corrige `CORS_ORIGINS` y `VITE_API_URL` y vuelve a desplegar
   (el frontend lee `VITE_API_URL` al compilar).

## 3. Comprobar

- `https://<backend>/api/products` debe devolver los 12 productos.
- Abre la URL del frontend: catálogo, registro, compra y panel admin.

## Notas

- El plan gratuito de Render duerme el backend tras 15 min sin uso: la primera visita tarda ~1 minuto.
  Ábrelo antes de la presentación.
- Cambia la clave del administrador (`admin@techstore.pe`) antes de publicar la URL.
