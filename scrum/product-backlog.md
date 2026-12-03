# Product Backlog — MKArena

> **Versión:** v1.0 · **Fecha:** 2026-12-02 · **PO:** usuario
> **Estimación:** puntos de historia (1, 2, 3, 5, 8). Prioridad: `Must`, `Should`, `Could`.
> El detalle de tareas vive en `docs/sdd/specs/001-mkarena/tasks.md`.

| PBI | Historia | REQ | Sprint | Prioridad | Est. | Criterio de aceptación |
|---|---|---|---|---:|---:|---|
| PBI-01 | Como visitante quiero una landing que explique MKArena y me lleve a ingresar o ver torneos | REQ-MKA-026, 028–032 | 1 | Must | 13 | AC-026.1, AC-028.1…032.1 |
| PBI-02 | Como visitante quiero ver el resumen de la arena en `/arena` | REQ-MKA-024, 027 | 1 | Must | 3 | AC-027.1, AC-024.1 |
| PBI-03 | Como visitante quiero buscar, filtrar y paginar luchadores, arenas y torneos | REQ-MKA-010, 033 | 1 | Must | 8 | AC-033.1, AC-010.1 |
| PBI-04 | Como usuario quiero iniciar sesión y ver solo mi panel según mi rol | REQ-MKA-001–004, 006, 032 | 1 | Must | 8 | AC-001.1…006.1, AC-032.2 |
| PBI-05 | Como rol autorizado quiero importar CSV por formulario MVC con errores por línea | REQ-MKA-034 | 1 | Must | 8 | AC-034.1/.2/.3 |
| PBI-06 | Como equipo quiero datos demo suficientes y ficticios para que la landing no esté vacía | REQ-MKA-041 | 1 | Must | 8 | AC-041.1 |
| PBI-07 | Como equipo quiero accesibilidad, responsive, estados vacíos y rendimiento medido | NFR-MKA-010…014 | 1 | Must | 8 | NFR-MKA-010…014 |
| PBI-08 | Como DISEÑADOR/ADMIN quiero editar y borrar catálogo con validación | REQ-MKA-035 | 2 | Must | 8 | AC-035.1 |
| PBI-09 | Como JUGADOR/ORGANIZADOR quiero inscribirme con cupo y sin duplicados | REQ-MKA-018, 036 | 2 | Must | 8 | AC-036.1, AC-018.1 |
| PBI-10 | Como ORGANIZADOR quiero programar combates y registrar resultados oficiales | REQ-MKA-037 | 2 | Must | 8 | AC-037.1 |
| PBI-11 | Como ADMIN/MODERADOR quiero auditar cambios con usuario, fecha UTC y motivo | REQ-MKA-023, 039 | 3 | Must | 5 | AC-023.1, AC-039.1 |
| PBI-12 | Como visitante quiero un ranking con 3 puntos, desempates y filtro por torneo | REQ-MKA-019, 038 | 3 | Must | 5 | AC-019.1, AC-038.1 |
| PBI-13 | Como ORGANIZADOR/ADMIN quiero exportar resultados a CSV por MVC | REQ-MKA-040 | 3 | Must | 3 | AC-040.1 |
| PBI-14 | Como PO quiero una release verificada, trazable y desplegada | NFR-MKA-003, 008, 009 | 3 | Must | 5 | Checklist de release |
| PBI-15 | Como usuario quiero recuperar contraseña por correo | — | — | Could | — | Fuera de alcance |
| PBI-16 | Como jugador quiero combates en tiempo real contra otra persona | — | — | Could | — | Fuera de alcance |

## Priorización

1. **Sprint 1** entrega valor visible y usable (landing, catálogo, datos, roles).
2. **Sprint 2** habilita la operación real de torneos.
3. **Sprint 3** cierra confianza, exportación y release.

## Historias del Sprint 1

| HU | Historia | PBI | REQ |
|---|---|---|---|
| HU-01 | Como visitante quiero una landing con propuesta de valor y cifras reales | PBI-01 | REQ-MKA-026, 028–031 |
| HU-02 | Como visitante quiero navegar a ingresar o a mi panel según tenga sesión | PBI-01/04 | REQ-MKA-032 |
| HU-03 | Como visitante quiero ver el resumen de la arena en `/arena` | PBI-02 | REQ-MKA-024, 027 |
| HU-04 | Como visitante quiero buscar, filtrar y paginar el catálogo | PBI-03 | REQ-MKA-010, 033 |
| HU-05 | Como usuario quiero entrar con mi rol y ver solo mis opciones | PBI-04 | REQ-MKA-001–006 |
| HU-06 | Como rol autorizado quiero importar CSV y corregir errores por línea | PBI-05 | REQ-MKA-034 |
| HU-07 | Como equipo quiero una semilla ficticia e idempotente | PBI-06 | REQ-MKA-041 |
| HU-08 | Como visitante quiero estados vacíos amables y una página rápida y accesible | PBI-07 | NFR-MKA-010–014 |

### EARS + Given/When/Then (Sprint 1)

- **HU-01** Cuando un visitante abra `/`, el sistema mostrará las 8 secciones en orden.
  - AC-026.1 Given visitante sin sesión, When `GET /`, Then 200 y las 8 secciones en orden.
- **HU-02** Cuando un usuario abra la landing, el sistema mostrará “Ingresar” o “Mi panel” según sesión.
  - AC-032.1 Given sin sesión, Then “Ingresar” → `/login`; Given sesión, Then “Mi panel” → panel del rol.
- **HU-03** Cuando cualquier usuario abra `/arena`, el sistema mostrará ranking y últimos combates.
  - AC-027.1 Given datos, Then ranking con 3 pts y últimos 10 combates.
- **HU-04** Cuando el visitante consulte luchadores, arenas o torneos, el sistema permitirá buscar por nombre, filtrar y paginar de 10 en 10.
  - AC-033.1 Given 25 luchadores, When `?page=2&size=10`, Then 10 filas y 3 páginas.
- **HU-05** Cuando un usuario envíe credenciales válidas, el sistema iniciará sesión y mostrará su menú.
  - AC-001.1 Given credenciales válidas, Then redirect a `/` y nav con su nombre.
  - AC-006.1 Given JUGADOR, When `GET /admin/usuarios`, Then 403.
- **HU-06** Cuando un usuario autorizado suba un CSV, el sistema validará cada fila y aplicará todo o nada.
  - AC-034.1 Given una fila inválida, Then no se guarda ninguna y se listan errores con línea.
- **HU-07** Con `APP_SEED=true`, el sistema garantizará 8 luchadores, 3 arenas, 2 torneos, 12 jugadores y 30 combates finalizados.
  - AC-041.1 Given BD vacía, Then cantidades; Given segundo arranque, Then sin duplicados.
- **HU-08** Al renderizar la landing, el sistema mostrará estados vacíos y responderá en menos de 2 s p95.
  - AC-026.2 Given BD vacía, Then estados vacíos y 200.
  - AC-026.4 Given 1.000 combates, Then p95 < 2 s.

## Historias de sprints 2 y 3 (resumen)

| HU | Historia | Sprint | REQ |
|---|---|---|---|
| HU-09 | Como DISEÑADOR/ADMIN quiero editar y borrar catálogo con validación | 2 | REQ-MKA-035 |
| HU-10 | Como JUGADOR quiero inscribirme a un torneo con cupo | 2 | REQ-MKA-036 |
| HU-11 | Como ORGANIZADOR quiero programar y registrar resultados oficiales | 2 | REQ-MKA-037 |
| HU-12 | Como equipo quiero reglas y permisos probados por rol | 2 | REQ-MKA-005, 018, 035–037 |
| HU-13 | Como visitante quiero un ranking con desempates y filtro por torneo | 3 | REQ-MKA-019, 038 |
| HU-14 | Como ADMIN quiero auditoría UTC con motivo | 3 | REQ-MKA-023, 039 |
| HU-15 | Como ORGANIZADOR quiero exportar resultados a CSV | 3 | REQ-MKA-040 |
| HU-16 | Como PO quiero una release verificada y desplegada | 3 | NFR-MKA-003, 008, 009 |
