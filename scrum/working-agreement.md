# Working Agreement — MKArena

> **Versión:** v1.0 · **Fecha:** 2026-12-02 · **PO:** usuario · **Developers:** equipo de agentes

## Cadencia

- Trabajo por sprints de duración acordada con el PO; cada sprint termina en una Review y una Retro.
- No se inicia un sprint sin la Review aprobada del anterior.
- Las puertas SDD (0–3) se detienen a esperar aprobación explícita.

## Ramas y commits

- Rama principal: `main`; cada push a `main` despliega en Render.
- Commits en **Conventional Commits**: `feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `chore:`.
- Cambios pequeños y verificables; un commit no mezcla refactor masivo con funcionalidad.
- No se hace `force push` a `main` sin autorización del PO.

## Calidad

- Pruebas antes del código; sin prueba no se considera terminado.
- PostgreSQL 16 en local y CI; nunca H2.
- `mvn -B verify` debe estar verde antes de cada push.
- Prohibido: capa Service, REST, MongoDB, H2, servlets manuales.
- Revisión de seguridad por rol en cada ruta nueva.

## Datos y secretos

- Solo datos ficticios (`@mk.test`); sin datos reales de personas.
- Contraseñas y claves por variables de entorno; `render.yaml` con `sync: false`.
- La API key de Render no se versiona y se rota al cierre del release.

## Comunicación

- El PO decide alcance, prioridad y release.
- Las dudas se registran como `[NECESITA ACLARACIÓN]`; los supuestos, como `[SUPUESTO]`.
- Las mejoras fuera de alcance se registran como “Sugerencias para el PO”, no se implementan solas.

## Impedimentos

| ID | Impedimento | Estado | Acción |
|---|---|---|---|
| IMP-01 | El plan free de Render duerme por inactividad | Aceptado | Documentado; no se usa para medir rendimiento |
| IMP-02 | La BD free de Render vence el 2027-01-02 | Aceptado | Avisar al PO antes del vencimiento |
| IMP-03 | `docs/01–04` históricos en MySQL | Resuelto | Nota de supersesión + `spec.md` como fuente de verdad |
