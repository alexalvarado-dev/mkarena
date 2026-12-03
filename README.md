# MKArena

Prototipo académico de **MKArena** (Java 21, Spring Boot MVC, Thymeleaf, Bootstrap 5, JPA/Hibernate, PostgreSQL).  
El proyecto sigue **SDD + Scrum** y las restricciones del curso: sin capa Service, sin REST, sin MongoDB/H2, sin servlets manuales.

> **Estado:** Fase 0 + Puertas SDD 1–3 documentadas y Sprint 1 implementado (landing de 8 secciones, `/arena`, catálogo paginado, importación CSV y semilla demo). Cierre del Sprint 1 en curso: falta el `mvn verify` en CI y el deploy Live. Los artefactos históricos de `docs/` se conservan con nota de supersesión.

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
   ```bash
   cp .env.example .env
   ```
   Ajusta `POSTGRES_PASSWORD` / `DB_PASSWORD` si deseas (no subas `.env`).
2. Levanta la base de datos:
   ```bash
   docker compose up -d
   ```
3. Verifica salud:
   ```bash
   docker compose ps
   ```

La BD local queda en `localhost:5433` por defecto (`mkarena`/`mkarena`, password según `.env`).

## Ejecutar la aplicación
```bash
mvn spring-boot:run
```
La app usa perfil `local` por defecto (`spring.profiles.default=local`) y se conecta a PostgreSQL local.  
URL: <http://localhost:8080>

Para forzar perfil:
```bash
mvn spring-boot:run '-Dspring-boot.run.profiles=local'
```

## Cargar datos
- **Esquema**: Flyway ejecuta migraciones versionadas en `src/main/resources/db/migration/` al iniciar la app.
- **Semilla de demostración**: `DatosIniciales` carga datos ficticios solo cuando `APP_SEED=true` (o `app.seed=true`). Es idempotente y no usa datos reales de personas.
- **Carga CSV vía MVC**: rutas `POST /importar/luchadores`, `/importar/arenas` y `/importar/torneos` con validación todo o nada y errores por línea (ADR-005). Disponible desde los listados para DISEÑADOR/ADMINISTRADOR y ORGANIZADOR/ADMINISTRADOR según el catálogo.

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
```bash
mvn verify
```
Las pruebas de dominio no requieren base de datos. Las pruebas de integración levantan PostgreSQL 16 con **Testcontainers** (requiere Docker) o usan el servicio PostgreSQL del CI; no se usa H2 ni MongoDB.

## Despliegue en Render

- **URL de despliegue:** [https://mkarena.onrender.com](https://mkarena.onrender.com)
- **Health check:** `GET /salud` (MVC/Thymeleaf, sin REST)
- **Blueprint:** [`render.yaml`](render.yaml)
- **ADR:** [`docs/adr/ADR-001-despliegue-render.md`](docs/adr/ADR-001-despliegue-render.md)

### Pasos exactos en el panel de Render (los haces tú)
1. En Render: **New +** → **Blueprint**.
2. Conecta el repositorio GitHub `alexalvarado-dev/mkarena` y selecciona la rama `main`.
3. Render detectará `render.yaml`. Revisa los recursos a crear:
   - Web Service `mkarena` (Docker, plan free, health check `/salud`).
   - PostgreSQL `mkarena-db` (plan free).
4. Antes de aplicar, completa las variables marcadas `sync: false`:
   - `SEED_ADMIN_PASSWORD`
   - `SEED_JUGADOR_PASSWORD`
   - `SEED_DISENADOR_PASSWORD`
   - `SEED_ORGANIZADOR_PASSWORD`
   - `SEED_MODERADOR_PASSWORD`
   Usa contraseñas fuertes (no uses las de demo local en producción pública).
5. Haz clic en **Apply/Create**. Render aprovisionará la BD y construirá la imagen Docker.
6. Verifica logs:
   - **Dashboard del servicio → Logs**: revisa build Docker y arranque Spring Boot.
   - Busca `Started MkArenaApplication` y que Flyway aplique `V1__init.sql`.
   - Si falla por BD, revisa que `DB_*` se hayan inyectado desde `fromDatabase`.
7. Auto-deploy:
   - En el servicio, **Settings → Build & Deploy → Auto-Deploy** = `Yes` (para deploy en cada push a `main`).
8. Carga de datos de demostración en producción:
   - Opción A: `APP_SEED=true` (ya está en `render.yaml`) y credenciales `SEED_*` configuradas; al arrancar, `DatosIniciales` inserta datos ficticios idempotentes.
   - Opción B: usar el formulario de importación CSV por Spring MVC (catálogo y torneos).
9. Prueba final: abre `https://<tu-servicio>.onrender.com/salud` y luego login con los 5 roles.

### Variables de entorno (Render)
| Variable | Origen | Nota |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `render.yaml` | `prod` |
| `PORT` | Render | Inyectado automáticamente |
| `DB_HOST/PORT/NAME/USER/PASSWORD` | `fromDatabase` | Desde `mkarena-db` |
| `APP_SEED` | `render.yaml` | `true/false` |
| `SEED_*_PASSWORD` | Panel Render | `sync:false`, las defines tú |

### Límites del plan gratuito (verificar vigencia)
- El Web Service gratuito puede entrar en suspensión por inactividad y tardar en “despertar” en la siguiente petición.
- La base de datos PostgreSQL gratuita tiene límites y puede tener vencimiento/política de retención según la documentación vigente de Render. **Verifica la documentación actual de Render antes de la entrega/demo**.

## Artefactos SDD y Scrum
- Constitución: [`docs/sdd/constitution.md`](docs/sdd/constitution.md)
- Spec: [`docs/sdd/specs/001-mkarena/spec.md`](docs/sdd/specs/001-mkarena/spec.md)
- Plan: [`docs/sdd/specs/001-mkarena/plan.md`](docs/sdd/specs/001-mkarena/plan.md)
- Tareas: [`docs/sdd/specs/001-mkarena/tasks.md`](docs/sdd/specs/001-mkarena/tasks.md)
- Trazabilidad: [`docs/trazabilidad.md`](docs/trazabilidad.md)
- Verificación final: [`docs/verificacion-final.md`](docs/verificacion-final.md)
- Modelo ER: [`docs/02-modelo-er.md`](docs/02-modelo-er.md)
- ADRs: [`docs/adr/`](docs/adr/)
- Scrum: [`scrum/`](scrum/)
- Docs previas del proyecto: [`docs/`](docs/) (históricas, con nota de supersesión)

## Estructura relevante
```text
.
├── AGENTS.md
├── Dockerfile                 # build multietapa para Render
├── docker-compose.yml         # PostgreSQL local
├── render.yaml                # Blueprint Render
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
