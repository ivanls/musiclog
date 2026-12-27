# MusicLog

[![CI](https://github.com/ivanls/musiclog/actions/workflows/ci.yml/badge.svg)](https://github.com/ivanls/musiclog/actions/workflows/ci.yml)

Diario musical: registra los álbumes que escuchas y escribe reseñas que pueden cambiar con el tiempo. A diferencia de las webs de puntuación clásicas, aquí puedes reseñar el mismo álbum varias veces, y la media pública se calcula con **la última reseña de cada usuario**, no con el histórico completo.

La búsqueda y los metadatos de artistas, álbumes y canciones se obtienen de la API de Spotify.

## Demo

| Servicio | URL |
|---|---|
| Aplicación | <https://musiclog.musiclog-projects.workers.dev> |
| API | <https://musiclog-api.onrender.com> |
| Health check | <https://musiclog-api.onrender.com/actuator/health> |

> El backend corre en el plan Free de Render, que se duerme tras 15 minutos sin tráfico. La primera petición puede tardar hasta un minuto; las siguientes son inmediatas.

## Stack

- **Backend:** Java 21, Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Spring Security con JWT), PostgreSQL 16, Flyway y springdoc OpenAPI.
- **Frontend:** Angular 22 (componentes standalone, signals, reactive forms) y Vitest.
- **Despliegue:** Docker multi-stage en Render, PostgreSQL serverless en Neon y frontend estático en Cloudflare Workers.

## Estructura del proyecto

```
musiclog/
├── backend/                          # API REST (Spring Boot)
│   ├── src/main/java/com/ivan/musiclog/
│   │   ├── config/                   # Seguridad, CORS y configuración
│   │   ├── controller/               # Endpoints REST
│   │   ├── dto/                      # Peticiones y respuestas
│   │   ├── entity/                   # Entidades JPA
│   │   ├── exception/                # Excepciones y manejo global de errores
│   │   ├── repository/               # Repositorios Spring Data
│   │   ├── security/                 # Filtro JWT y UserDetailsService
│   │   └── service/                  # Lógica de negocio
│   ├── src/main/resources/
│   │   ├── application.properties        # Configuración común (desarrollo)
│   │   ├── application-prod.properties   # Perfil de producción
│   │   └── db/migration/                 # Migraciones Flyway (V1__init.sql, ...)
│   ├── src/test/                     # Tests unitarios y de contexto
│   ├── Dockerfile                    # Build multi-stage para producción
│   ├── docker-compose.yml            # PostgreSQL local
│   └── .env.example                  # Plantilla de variables de entorno
├── frontend/                         # SPA Angular
│   ├── src/app/core/                 # Servicios, guard e interceptores
│   ├── src/app/pages/                # Vistas de la aplicación
│   ├── src/app/components/           # Componentes reutilizables (header)
│   ├── src/environments/             # URL de la API por entorno
│   ├── wrangler.jsonc                # Configuración de Cloudflare Workers
│   └── proxy.conf.json               # Proxy de desarrollo hacia el backend
└── README.md
```

## Decisiones de diseño

**Varias reseñas por álbum.** El modelo separa *escuchado* de *reseñado*. Un `AlbumListen` por usuario y álbum guarda solo el estado (escuchado o no y cuándo), mientras que `AlbumReview` permite tantas entradas como quieras. Así puedes escribir tu opinión al descubrir un disco y otra seis meses después sin perder la anterior.

**Media basada en la última opinión.** El endpoint público devuelve todas las reseñas ordenadas por fecha. El frontend agrupa por usuario, se queda con la más reciente de cada uno y calcula la media con esas. El resultado refleja lo que la comunidad opina hoy, no la acumulación de notas antiguas.

**Base de datos versionada.** El esquema lo gestiona Flyway, no Hibernate (`ddl-auto=validate`). Cada cambio de esquema es una migración nueva (`V2__...sql`); `V1__init.sql` no se toca nunca.

**Sin estado en el servidor.** La autenticación es JWT en la cabecera `Authorization`. El backend no guarda sesiones y los tokens caducan a las 24 horas.

## Requisitos

- Java 21 o superior
- Node.js 22 y npm (Angular CLI 22)
- Docker y Docker Compose (o un PostgreSQL 16 propio)
- Credenciales de una aplicación de Spotify (Client ID y Client Secret)

## Variables de entorno

Hay dos archivos `.env` y cada uno tiene una función:

| Archivo | Para qué |
|---|---|
| `.env` en la raíz del repo | Lo importa el backend al arrancar (`spring.config.import=optional:file:../.env[.properties]`) |
| `backend/.env` | Lo usa `docker-compose.yml` para crear el contenedor de PostgreSQL |

Lo más sencillo es mantener el mismo contenido en ambos. Ninguno se sube al repositorio: están en `.gitignore` y en el repo solo vive `.env.example`.

Contenido de ejemplo:

```properties
DB_URL=jdbc:postgresql://localhost:5432/musiclog
DB_USERNAME=musiclog
DB_PASSWORD=musiclog
SPOTIFY_CLIENT_ID=tu_client_id
SPOTIFY_CLIENT_SECRET=tu_client_secret
JWT_SECRET=una_cadena_larga_y_secreta_de_al_menos_32_caracteres
```

> `JWT_SECRET` debe ser lo bastante largo para el algoritmo de firma de JJWT (mínimo 32 bytes). Usa un valor distinto en producción.

## Arranque en local

### 1. Base de datos

```bash
cd backend
docker compose up -d
```

Levanta PostgreSQL 16 en `localhost:5432` con la base `musiclog`.

### 2. Backend

```bash
cd backend
./mvnw spring-boot:run            # Windows: .\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8081`.

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Health: `http://localhost:8081/actuator/health`

Al arrancar, Flyway comprueba el esquema. Si la base está vacía, aplica las migraciones pendientes.

### 3. Frontend

```bash
cd frontend
npm install
npm start
```

La aplicación queda disponible en `http://localhost:4200`. El servidor de desarrollo usa `proxy.conf.json` para reenviar `/api` y `/auth` al backend en el puerto 8081, así que en desarrollo no hay CORS de por medio.

## Tests

```bash
# Backend (25 tests)
cd backend
./mvnw test                       # Windows: .\mvnw.cmd test

# Frontend (7 tests)
cd frontend
npx ng test --watch=false
npx ng build
```

> `MusiclogApplicationTests` carga el contexto completo de Spring, por lo que necesita PostgreSQL arrancado y las variables de entorno disponibles.

## Integración continua

Cada push a `main` y cada Pull Request ejecuta el workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) en GitHub Actions:

- **Backend:** Java 21, un PostgreSQL 16 efímero como servicio y `./mvnw test`.
- **Frontend:** Node 22, `npm ci`, `npx ng test --watch=false` y `npx ng build`.

Si algo falla, el commit aparece en rojo y el merge queda bloqueado (si activas la protección de rama).

## Despliegue

La aplicación se despliega con tres servicios gratuitos:

| Pieza | Plataforma | Notas |
|---|---|---|
| Backend | Render (Web Service, plan Free) | Construido desde `backend/Dockerfile`, perfil `prod` |
| Base de datos | Neon (Postgres serverless, plan Free) | Conexión directa, no *pooled* |
| Frontend | Cloudflare Workers (assets estáticos) | `wrangler.jsonc` con fallback SPA |

### Backend en Render

El `Dockerfile` compila con Maven y ejecuta el `.jar` sobre un JRE 21 con usuario no-root. Render lo detecta solo si el **Root Directory** es `backend`.

Variables de entorno necesarias en el panel de Render:

```properties
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://<host-neon>/<base>?sslmode=require
DB_USERNAME=<usuario>
DB_PASSWORD=<password>
JWT_SECRET=<secreto-de-produccion>
SPOTIFY_CLIENT_ID=<client-id>
SPOTIFY_CLIENT_SECRET=<client-secret>
CORS_ALLOWED_ORIGINS=https://musiclog.musiclog-projects.workers.dev
```

`PORT` lo inyecta Render y el perfil `prod` lo recoge con `${PORT:8081}`. El health check del servicio apunta a `/actuator/health`.

### Base de datos en Neon

1. Crear un proyecto en la región más cercana (Frankfurt).
2. Copiar la cadena de **Direct connection** (sin `-pooler`): Flyway necesita conexión directa.
3. Traducirla a JDBC, separando credenciales:

```
postgresql://usuario:password@host/base?sslmode=require
→ DB_URL=jdbc:postgresql://host/base?sslmode=require
→ DB_USERNAME=usuario
→ DB_PASSWORD=password
```

### Frontend en Cloudflare Workers

1. Crear un Worker conectado al repositorio, con **Root directory** `frontend`.
2. Build command: `npm run build`. Deploy command: `npx wrangler deploy`.
3. `wrangler.jsonc` publica `dist/frontend/browser` como assets y activa `not_found_handling: "single-page-application"` para que las rutas de Angular funcionen al refrescar.

La URL de la API se selecciona en tiempo de compilación con `fileReplacements`:

| Archivo | `apiBaseUrl` | Uso |
|---|---|---|
| `src/environments/environment.ts` | `''` (rutas relativas + proxy) | Desarrollo |
| `src/environments/environment.prod.ts` | `https://musiclog-api.onrender.com` | Producción |

`ng build` usa la configuración `production` por defecto y aplica el reemplazo; `ng serve` usa `development` y mantiene las rutas relativas.

### Cambios de esquema

```bash
# 1. Crear la migración
backend/src/main/resources/db/migration/V2__descripcion.sql

# 2. Aplicarla en local (al arrancar el backend) y verificar
docker exec musiclog-postgres psql -U postgres -d musiclog \
  -c "SELECT version, description, success FROM flyway_schema_history;"

# 3. Commit y push: Render aplica las migraciones pendientes al arrancar
```

Nunca modifiques una migración ya aplicada; crea una nueva.

## API REST

Todas las respuestas de error tienen el formato:

```json
{ "status": 400, "message": "Descripción del error" }
```

La autenticación se envía en la cabecera `Authorization: Bearer <token>`.

### Autenticación (`/auth`)

| Método | Ruta | Descripción | Autenticación |
|--------|------|-------------|---------------|
| POST | `/auth/register` | Registrar usuario y devolver JWT | No |
| POST | `/auth/login` | Iniciar sesión (usuario o email) y devolver JWT | No |
| GET | `/auth/me` | Datos del usuario actual | Sí |
| DELETE | `/auth/me` | Borrar datos del usuario actual | Sí |
| PATCH | `/auth/me/password` | Cambiar la contraseña del usuario actual | Sí |



### Spotify (`/api/spotify`)

| Método | Ruta | Descripción | Autenticación |
|--------|------|-------------|---------------|
| GET | `/api/spotify/search?q=` | Buscar artistas, álbumes y canciones | No |
| GET | `/api/spotify/artists/{id}` | Detalle de artista | No |
| GET | `/api/spotify/artists/{id}/albums` | Álbumes de un artista | No |
| GET | `/api/spotify/albums/{id}` | Detalle de álbum | No |
| GET | `/api/spotify/tracks/{id}` | Detalle de canción | No |

### Escuchados (`/api/album-listens`)

| Método | Ruta | Descripción | Autenticación |
|--------|------|-------------|---------------|
| POST | `/api/album-listens/{spotifyAlbumId}` | Marcar álbum como escuchado | Sí |
| PATCH | `/api/album-listens/{spotifyAlbumId}/unlisten` | Quitar de escuchados (falla si tiene reseña) | Sí |
| GET | `/api/album-listens/me` | Mis escuchados paginados | Sí |
| GET | `/api/album-listens/{spotifyAlbumId}/me` | Estado del álbum para el usuario actual | Sí |
| GET | `/api/album-listens/{spotifyAlbumId}` | Alias del endpoint anterior | Sí |

### Reseñas (`/api/reviews`)

| Método | Ruta | Descripción | Autenticación |
|--------|------|-------------|---------------|
| POST | `/api/reviews` | Crear reseña (marca el álbum como escuchado) | Sí |
| GET | `/api/reviews/album/{spotifyAlbumId}` | Reseñas públicas de un álbum, de más reciente a más antigua | No |
| GET | `/api/reviews/me?albumId=&artistId=&page=&size=` | Mis reseñas paginadas y filtrables | Sí |
| GET | `/api/reviews/{reviewId}` | Detalle de una reseña | No |
| PATCH | `/api/reviews/{reviewId}` | Editar una reseña propia | Sí |
| DELETE | `/api/reviews/{reviewId}` | Borrar una reseña propia | Sí |
| GET | `/api/reviews/topAlbums?size=5` | Álbumes mejor valorados por la comunidad | No |
| GET | `/api/reviews/recent?size=4` | Últimas reseñas en home | No |


### Operación

| Método | Ruta | Descripción | Autenticación |
|--------|------|-------------|---------------|
| GET | `/actuator/health` | Estado del servicio | No |
