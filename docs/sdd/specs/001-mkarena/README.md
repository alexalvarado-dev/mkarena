# Specs 001-mkarena

> **Estado:** Puerta 1–3 en revisión del PO (2026-12-02).
> **Fuente de verdad:** `spec.md` (qué/porqué) → `plan.md` (cómo) → `tasks.md` (trabajo).

| Artefacto | Estado | Contenido |
|---|---|---|
| `spec.md` | Borrador para Puerta 1 | 41 requisitos `REQ-MKA`, 16 `NFR-MKA`, 15 `BR-MKA`, criterios `AC-###.#`, actores y alcance |
| `plan.md` | Borrador para Puerta 2 | Arquitectura sin Service, migraciones V2–V4, landing, CSV, semilla, seguridad, pruebas y Render |
| `tasks.md` | Borrador para Puerta 3 | Tareas T001–T313 con prueba antes del código, estimación y evidencia |

## Documentos de apoyo

- `../../adr/ADR-001-despliegue-render.md` — Docker + PostgreSQL en Render.
- `../../adr/ADR-002-sin-capa-service.md` — dominio rico y transacciones MVC.
- `../../adr/ADR-003-migracion-v2-landing.md` — fecha, arena, cupo y estilo.
- `../../adr/ADR-004-combate-oficial.md` — combate simulado vs. oficial.
- `../../adr/ADR-005-csv-mvc.md` — importación/exportación sin REST.
- `../../adr/ADR-006-landing-accesibilidad.md` — landing, WCAG y WebJar.
- `../../adr/ADR-007-auditoria-utc.md` — auditoría UTC con motivo.
- `../../../trazabilidad.md` — matriz requisito → criterio → prueba → tarea.
- `../../../02-modelo-er.md` — modelo ER, diccionario y migraciones.
- `../../../../scrum/` — Product Goal, backlog, sprints y Reviews.

## Regla de cambio

La spec solo cambia con aprobación del PO. Las mejoras se registran como “Sugerencias para el PO”.
