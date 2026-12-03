# Constitution — MKArena

> **Estado:** Aprobado v1.0 — Puerta 0 aprobada por el PO el 2026-12-02.  
> Este documento establece principios y restricciones innegociables. Los artefactos históricos `docs/01-*.md` a `docs/04-*.md` quedan superados por esta constitución y por `docs/sdd/specs/001-mkarena/spec.md`; la migración a PostgreSQL/Render se registra en `ADR-001`.

## Metadatos
| Campo | Valor |
|---|---|
| ID | CONST-MKA-001 |
| Versión | v1.0 |
| Estado | Aprobado — Puerta 0 |
| Fecha | 2026-12-02 |
| Autor | Equipo de ingeniería (Developers, SDD/Scrum) |
| Aprobador (PO) | Usuario (PO del curso) — aprobación registrada 2026-12-02 |

## Principios
- **PR-MKA-001 Spec primero**: el qué/porqué en spec; el cómo en plan.
- **PR-MKA-002 Sin ambigüedad**: sin “rápido/fácil/adecuado/etc./debería/y/o”; usar umbrales medibles.
- **PR-MKA-003 Trazabilidad**: IDs `REQ-MKA-###`, `NFR-MKA-###`, `BR-MKA-###`, `HU-##`, `AC-###.#`, `ADR-###`, `T###`, `PBI-##`.
- **PR-MKA-004 Pruebas antes del código**.
- **PR-MKA-005 Cambios controlados**: spec solo cambia con aprobación del PO.
- **PR-MKA-006 Supuestos explícitos**: `[NECESITA ACLARACIÓN]` / `[SUPUESTO]`.
- **PR-MKA-007 Sin datos reales ni secretos**.

## Restricciones técnicas innegociables
### Permitido
Java + Spring Boot + Spring MVC (servlet interno), Thymeleaf, Bootstrap, JPA/Hibernate, Spring Data JPA/DAO/EntityManager, **PostgreSQL** local (Docker Compose) y administrado en Render. Carga local por CSV vía Spring MVC y/o semilla/Flyway sobre PostgreSQL. Interfaz: `@Controller` + Thymeleaf, POST-Redirect-GET, formularios HTML, subida/descarga MVC, Spring Security login por formulario. SOAP solo si el PO lo pide.

### Prohibido
- **PRO-MKA-001** NO capa Service (`*Service`, `@Service`). Lógica en entidades (dominio rico), validadores, DAO/repositorios y controladores MVC. Transacciones declaradas en ADR.
- **PRO-MKA-002** NO REST (`@RestController`, `@ResponseBody` como API, Spring Data REST).
- **PRO-MKA-003** NO MongoDB, NO H2 (ni en pruebas).
- **PRO-MKA-004** NO servlets manuales (`HttpServlet`, `web.xml`, `@WebServlet`).

## Riesgos / aclaraciones abiertas
| ID | Tipo | Descripción | Estado |
|---|---|---|---|
| RSK-MKA-001 | Aclaración | `[NECESITA ACLARACIÓN]` Confirmar dominio/alcance final de MKArena con el PO. | Abierto |
| RSK-MKA-002 | Aclaración | `[NECESITA ACLARACIÓN]` Confirmar lista cerrada de APIs no REST aceptables con el profesor. | Abierto |
| RSK-MKA-003 | Decisión | Migración MySQL→PostgreSQL confirmada por el usuario para despliegue Render; documentada en `ADR-001` y `ADR-003`. | Cerrado |

## Sugerencias para el PO
- SUG-MKA-001: Puerta 0 aprobada el 2026-12-02; alcance del Sprint 1 confirmado.
- SUG-MKA-002: Dominio actual (combates/torneos/luchadores) confirmado como alcance de MKArena.
- SUG-MKA-003: Aprobar las Puertas 1–3 (`spec.md`, `plan.md`, `tasks.md`) antes de iniciar el Sprint 1.
