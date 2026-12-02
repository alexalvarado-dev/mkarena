# MKArena

Prototipo académico de **MKArena** (Java 21, Spring Boot MVC, Thymeleaf, Bootstrap 5, JPA/Hibernate, PostgreSQL).  
El proyecto sigue **SDD + Scrum** y las restricciones del curso: sin capa Service, sin REST, sin MongoDB/H2, sin servlets manuales.

> **Estado:** migración técnica en curso de MySQL a PostgreSQL para ejecución local y despliegue en Render. Los artefactos SDD/Scrum previos en `docs/` se mantienen; se agrega estructura `docs/sdd/`, `docs/adr/`, `specs/` y `scrum/`.

## Descripción
MKArena es una aplicación web MVC para gestionar combates, torneos, luchadores, arenas y supervisión por roles. La lógica de negocio vive en entidades (dominio rico), validadores, repositorios/DAO y controladores MVC, cumpliendo la restricción de no usar capa `Service`.

## Los 5 roles
| Rol | Qué puede hacer (resumen) |
|---|---|
| **ADMINISTRADOR** | Gestiona usuarios, activa/desactiva cuentas, consulta auditoría. |
| **JUGADOR** | Crea combates, juega turnos, consulta su historial y ejecuta Fatality cuando aplica. |
| **DISEÑADOR** | Gestiona catálogo (luchadores, movimientos, arenas) y consulta balance/estadísticas. |
| **ORGANIZADOR** | Crea torneos, inscribe jugadores y cierra torneos. |
| **MODERADOR** | Anula combates con motivo y suspende cuentas de jugadores. |

El visitante sin sesión tiene acceso de solo lectura a rutas públicas permitidas (inicio, ranking, catálogo público, torneos públicos según configuración).

## Requisitos
- **JDK 21** (recomendado; el proyecto compila con Java 21).
- **Maven 3.9+** (o usar el wrapper si se agrega).
- **Docker + Docker Compose** (para PostgreSQL local).
- Git (para flujo de repositorio/despliegue).

## Levantar PostgreSQL local (Docker Compose)
1. Copia variables de entorno:
   ```powershell
   Copy-Item .env.example .env
   ```
   Ajusta `POSTGRES_PASSWORD` / `DB_PASSWORD` si deseas (no subas `.env`).
2. Levanta la base de datos:
   ```powershell
   docker compose up -d
   ```
3. Verifica salud:
   ```powershell
   docker compose ps
   ```

La BD local queda en `localhost:5433` por defecto (`mkarena`/`mkarena`, password según `.env`).

## Ejecutar la aplicación
```powershell
mvn spring-boot:run
```
La app usa perfil `local` por defecto (`spring.profiles.default=local`) y se conecta a PostgreSQL local.  
URL: <http://localhost:8080>

Para forzar perfil:
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

## Cargar datos
- **Esquema**: Flyway ejecuta migraciones versionadas en `src/main/resources/db/migration/` al iniciar la app.
- **Semilla de demostración**: `DatosIniciales` carga datos ficticios solo cuando `APP_SEED=true` (o `app.seed=true`). Es idempotente y no usa datos reales de personas.
- **Carga CSV vía MVC**: pendiente de implementar/confirmar como parte del corte vertical SDD (ver `specs/` y `scrum/`).

## Usuarios de prueba (semilla demo)
> Solo para entorno local/demo. Contraseñas controladas por variables `SEED_*_PASSWORD`; por defecto `Mk2026!`.

| Rol | Email | Password por defecto | Nota |
|---|---|---|---|
| ADMINISTRADOR | `admin@mk.test` | `Mk2026!` | Gestión de usuarios/auditoría |
| JUGADOR | `jugador@mk.test` | `Mk2026!` | Combates propios |
| JUGADOR | `jugador2@mk.test` | `Mk2026!` | Segundo jugador demo |
| DISEÑADOR | `disenador@mk.test` | `Mk2026!` | Catálogo/balance |
| ORGANIZADOR | `organizador@mk.test` | `Mk2026!` | Torneos |
| MODERADOR | `moderador@mk.test` | `Mk2026!` | Moderación |

## Pruebas
```powershell
mvn test
```
Las pruebas de dominio existentes no requieren H2. Para pruebas de integración/persistencia, usar **Testcontainers** o PostgreSQL local (no H2, no MongoDB).

## Despliegue en Render
- URL de despliegue: **[PENDIENTE - completar tras despliegue]** (`https://<tu-servicio>.onrender.com`)
- Health check: `/salud`
- Blueprint: `render.yaml` (a crear en Paso 3)
- Guía: ver `docs/adr/` y sección de despliegue cuando se complete el Paso 3.

### Variables esperadas en producción (Render)
- `SPRING_PROFILES_ACTIVE=prod`
- `PORT` (inyectado por Render)
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (desde BD administrada Render)
- `APP_SEED=true|false`
- `SEED_ADMIN_PASSWORD`, `SEED_JUGADOR_PASSWORD`, `SEED_DISENADOR_PASSWORD`, `SEED_ORGANIZADOR_PASSWORD`, `SEED_MODERADOR_PASSWORD` (`sync: false`)

## Artefactos SDD y Scrum
- Constitución: [`docs/sdd/constitution.md`](docs/sdd/constitution.md)
- Especificaciones: [`docs/sdd/specs/001-mkarena/`](docs/sdd/specs/001-mkarena/)
- ADRs: [`docs/adr/`](docs/adr/)
- Scrum: [`scrum/`](scrum/)
- Docs previas del proyecto: [`docs/`](docs/)

## Estructura relevante
```text
.
├── AGENTS.md
├── Dockerfile                 # (Paso 3)
├── docker-compose.yml         # PostgreSQL local
├── render.yaml                # (Paso 3)
├── pom.xml
├── docs/
│   ├── adr/
│   ├── sdd/
│   └── 01-04...md             # artefactos previos conservados
├── scrum/
└── src/
    ├── main/java/com/mkarena/
    │   ├── config/
    │   ├── domain/
    │   ├── repo/
    │   └── web/
    └── main/resources/
        ├── application.properties
        ├── application-local.properties.example
        ├── application-prod.properties
        ├── db/migration/
        └── templates/
```

## Notas de migración
- El proyecto se migra de MySQL a PostgreSQL para unificar local/Render. El script MySQL anterior se conserva fuera del control de versiones en `legacy/` (ignorado por git).
- No se agregan H2, MongoDB, REST, capa Service ni servlets manuales.
