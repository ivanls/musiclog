# MusicLog

Aplicación para registrar los álbumes que escuchas, puntuarlos y escribir reseñas. La búsqueda y los metadatos de artistas, álbumes y canciones se obtienen de la API de Spotify.

## Stack

- **Backend:** Java 21, Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Spring Security con JWT), PostgreSQL 16, Spotify Web API y springdoc OpenAPI.
- **Frontend:** Angular 22 (componentes standalone, signals, reactive forms) y Vitest para los tests.
- **Base de datos local:** PostgreSQL 16 mediante Docker Compose.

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
│   ├── src/test/                     # Tests unitarios y de contexto
│   ├── docker-compose.yml            # PostgreSQL local
│   └── .env.example                  # Plantilla de variables de entorno
├── frontend/                         # SPA Angular
│   ├── src/app/core/                 # Servicios y guard/interceptor
│   ├── src/app/pages/                # Vistas de la aplicación
│   ├── src/app/components/           # Componentes reutilizables (header)
│   └── proxy.conf.json               # Proxy de desarrollo hacia el backend
└── README.md
```

## Requisitos

- Java 21 o superior
- Node.js y npm (Angular CLI 22)
- Docker y Docker Compose (o un PostgreSQL 16 propio)
- Credenciales de una aplicación de Spotify (Client ID y Client Secret)

## Variables de entorno

Parte de `backend/.env.example` y crea un archivo `.env` (nunca lo subas al repositorio; ya está en `.gitignore`).

El backend importa `../.env`, es decir, el `.env` situado en la **raíz del repositorio**:

```properties
spring.config.import=optional:file:../.env[.properties]
```

Docker Compose, si se ejecuta desde `backend/`, lee `backend/.env` para sustituir las variables del contenedor. Lo más cómodo es tener el mismo archivo en ambos sitios.

Contenido de ejemplo:

```properties
DB_URL=jdbc:postgresql://localhost:5432/musiclog
DB_USERNAME=musiclog
DB_PASSWORD=musiclog
SPOTIFY_CLIENT_ID=tu_client_id
SPOTIFY_CLIENT_SECRET=tu_client_secret
JWT_SECRET=una_cadena_larga_y_secreta_de_al_menos_32_caracteres
```

> `JWT_SECRET` debe ser lo suficientemente largo para el algoritmo de firma de JJWT. Usa valores distintos en producción.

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

### 3. Frontend

```bash
cd frontend
npm install
npm start
```

La aplicación queda disponible en `http://localhost:4200`. El servidor de desarrollo usa `proxy.conf.json` para reenviar `/api` y `/auth` al backend en el puerto 8081.

## Tests

```bash
# Backend
cd backend
./mvnw test                       # Windows: .\mvnw.cmd test

# Frontend
cd frontend
npx ng test --watch=false
npx ng build
```

> `MusiclogApplicationTests` carga el contexto completo de Spring, por lo que necesita PostgreSQL arrancado y las variables de entorno disponibles.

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
| GET | `/api/reviews/album/{spotifyAlbumId}` | Reseñas públicas de un álbum | No |
| GET | `/api/reviews/me?albumId=&artistId=&page=&size=` | Mis reseñas paginadas y filtrables | Sí |
| GET | `/api/reviews/{reviewId}` | Detalle de una reseña | No |
| PATCH | `/api/reviews/{reviewId}` | Editar una reseña propia | Sí |
| DELETE | `/api/reviews/{reviewId}` | Borrar una reseña propia | Sí |
