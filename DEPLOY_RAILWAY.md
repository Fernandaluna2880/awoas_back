# Despliegue del backend GeoTour en Railway

Este repositorio (`awoas_back`) se despliega con el `Dockerfile` incluido y una base
de datos PostgreSQL de Railway. El frontend (`awoas_front`) consume esta API.

> La guía completa de despliegue (frontend + backend) se mantiene localmente y no se publica en GitHub.

## 1. Base de datos

1. En Railway: **New Project → Empty Project**.
2. **New → Database → Add PostgreSQL** (servicio `Postgres`).

## 2. Servicio backend

1. **New → GitHub Repo → `awoas_back`**. Railway detecta `Dockerfile` y `railway.json`.
2. **Settings → Networking → Generate Domain** y copia la URL pública.
3. **Variables → Raw Editor** y pega:

```env
SPRING_PROFILES_ACTIVE=prod

DATABASE_URL=postgresql://postgres:TU_PASSWORD@postgres.railway.internal:5432/railway

# Necesario en el primer arranque (BD vacía). Los scripts son idempotentes.
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_SQL_INIT_MODE=always

# Seguridad: genera DOS valores con `openssl rand -hex 32` y pégalos aquí.
# Debe ser hexadecimal (0-9, a-f). NO pegues el comando ni los signos < >.
JWT_SECRET_KEY=REEMPLAZA_CON_64_CARACTERES_HEX
JWT_EXPIRATION_MS=86400000
TWO_FACTOR_ISSUER=GeoTour
TWO_FACTOR_ENCRYPTION_KEY=REEMPLAZA_CON_64_CARACTERES_HEX
TWO_FACTOR_CHALLENGE_MS=300000
TWO_FACTOR_RECOVERY_CODES=8

OPENWEATHER_API_KEY=
OPENWEATHER_BASE_URL=https://api.openweathermap.org/data/2.5
CLIMA_CACHE_TTL_MINUTES=30

CORS_ALLOWED_ORIGINS=https://<frontend>.up.railway.app

ADMIN_EMAIL=admin@geotour.mx
ADMIN_PASSWORD=Admin123!
USER_EMAIL=usuario@geotour.mx
USER_PASSWORD=User123!

UPLOADS_DIR=/data/uploads/destinos
OPENAPI_SERVER_URL=https://awoasback-production.up.railway.app
OPENAPI_SERVER_DESCRIPTION=Servidor de producción
```

> ⚠️ **JWT_SECRET_KEY y TWO_FACTOR_ENCRYPTION_KEY:** ejecuta `openssl rand -hex 32`
> y pega **solo la salida** (64 caracteres `0-9a-f`). No pegues el texto con
> `< >`: provoca `NumberFormatException: not a hexadecimal digit: "<"`.

## 3. Volumen para imágenes (recomendado)

**Settings → Volumes → Add Volume**, mount path `/data`.
Así las imágenes subidas sobreviven a los redeploys.

## 4. Verificar

- `https://awoasback-production.up.railway.app/v3/api-docs`
- `https://awoasback-production.up.railway.app/swagger-ui.html`

## Detalles relevantes

- **Puerto:** Railway inyecta `PORT`; `application.yml` usa
  `${PORT:${SERVER_PORT:8080}}`.
- **Esquema:** `schema.sql`/`data.sql` usan `IF NOT EXISTS` / `ON CONFLICT`, por lo
  que `SPRING_SQL_INIT_MODE=always` es seguro. `DataSeeder` siembra roles, usuarios
  y destinos de ejemplo de forma idempotente.
- **Clima:** si `OPENWEATHER_API_KEY` está vacía, la app arranca igual (sin datos de
  clima).
- **No subas `.env`:** ya está en `.gitignore`; usa las variables de Railway.
