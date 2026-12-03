# Tasks 001 — MKArena

> **ID:** TASKS-MKA-001 · **Versión:** v1.0 · **Estado:** Borrador para Puerta 3
> **Deriva de:** `spec.md` v1.0 + `plan.md` v1.0 · **Fecha:** 2026-12-02
> **Regla:** cada tarea de implementación tiene su prueba antes del código. Una tarea está hecha solo si su prueba pasa en CI y el criterio de aceptación está demostrado.

## Leyenda

- **Tipo**: `Test` (prueba primero), `Impl` (código), `Doc` (artefacto SDD/Scrum), `Ops` (CI/Render).
- **Estado**: `Pendiente`, `En curso`, `Hecha`.
- **Estimación**: puntos de historia (1, 2, 3, 5, 8).

## Sprint 0 — Puertas SDD (hecho)

| ID | Tipo | Tarea | Salida | Estado |
|---|---|---|---|---|
| T001 | Doc | Diagnóstico Fase 0 y propuesta de roles/sprints | Informe al PO | Hecha |
| T002 | Doc | Aprobar Fase 0 (5 roles y 3 sprints) | Decisión del PO | Hecha |
| T003 | Doc | Redactar `spec.md` con REQ/NFR/BR/AC | `docs/sdd/specs/001-mkarena/spec.md` | Hecha |
| T004 | Doc | Redactar `plan.md` técnico | `docs/sdd/specs/001-mkarena/plan.md` | Hecha |
| T005 | Doc | Redactar `tasks.md` | Este archivo | Hecha |
| T006 | Doc | ADR-002…ADR-007 | `docs/adr/` | Hecha |
| T007 | Doc | Product Goal, Product Backlog, DoR/DoD y working agreement | `scrum/` | Hecha |
| T008 | Doc | Matriz de trazabilidad inicial | `docs/trazabilidad.md` | Hecha |
| T009 | Doc | Alinear `docs/01`–`docs/04` a PostgreSQL y a la spec | Notas de supersesión | Hecha |

## Sprint 1 — “Ver y consultar la arena”

**Sprint Goal:** cualquier visitante entiende MKArena y explora el catálogo; los 5 roles entran y ven su panel.

**Sprint Backlog:** PBI-01 a PBI-06 (ver `scrum/sprint-1/backlog.md`).

| ID | Tipo | Tarea | Requisito | Prueba / evidencia | Est. |
|---|---|---|---|---|---|
| T101 | Doc | Aprobar Puertas 1–3 | — | Firma del PO | — |
| T102 | Test | `LuchadorRepositoryTest`: paginación, filtro por estilo y proyección de victorias | REQ-MKA-029, REQ-MKA-033 | Testcontainers + JPA | 2 |
| T103 | Impl | Migración `V2__landing_cupo_estilo.sql` + campos `estilo`, `fechaInicio`, `arena`, `cupoMax` | REQ-MKA-028…030, REQ-MKA-036 | `mvn verify` + Flyway validate | 3 |
| T104 | Impl | Consultas de cifras, destacados, próximos torneos y top 5 | REQ-MKA-028…030 | Repositorios + `LandingStats` | 2 |
| T105 | Test | `LandingControllerTest`: 200, 8 secciones, cifras exactas, nav Ingresar/Mi panel, estados vacíos | AC-026.1/.2, AC-028.1, AC-032.1 | MockMvc + Testcontainers | 3 |
| T106 | Impl | `LandingController` y plantilla `inicio.html` con las 8 secciones | REQ-MKA-026, REQ-MKA-028…032 | Vistas Thymeleaf | 5 |
| T107 | Impl | `ArenaController` + `arena/resumen.html`; `/ranking` como alias | REQ-MKA-027 | `GET /arena` y `/ranking` | 2 |
| T108 | Impl | `fragments.html`: nav con sesión + `footer` con spec y repo | REQ-MKA-032 | Inspección + test de plantilla | 2 |
| T109 | Test | `CatalogoControllerTest`: búsqueda, filtro, paginación 10, enlaces de detalle y estados vacíos | AC-033.1, AC-010.1 | MockMvc | 3 |
| T110 | Impl | Paginación/búsqueda/filtro en luchadores, arenas y torneos + detalle | REQ-MKA-033, REQ-MKA-010 | Repos + controladores + vistas | 5 |
| T111 | Test | `CsvFileTest`: comillas, BOM, CRLF, límite, línea inválida | REQ-MKA-034 | JUnit puro | 2 |
| T112 | Impl | Parser `CsvFile` y validadores `desdeCsv` en entidades | REQ-MKA-034 | `AccionInvalidaException` por línea | 3 |
| T113 | Test | `CsvImportControllerTest`: éxito, todo o nada, 403 por rol, auditoría | AC-034.1/.2/.3 | MockMvc + `MockMultipartFile` | 3 |
| T114 | Impl | `POST /importar/luchadores|arenas|torneos` + formularios en listados | REQ-MKA-034 | Controlador + plantillas | 5 |
| T115 | Test | `SeedDataTest`: 8/3/2/12/30, idempotencia en segundo arranque | AC-041.1 | Testcontainers + `APP_SEED=true` | 3 |
| T116 | Impl | Ampliar `DatosIniciales` con datos originales y 30 combates simulados | REQ-MKA-041 | Runner idempotente | 5 |
| T117 | Impl | Reglas de seguridad de rutas nuevas (`/arena`, `/importar/**`) | REQ-MKA-032, REQ-MKA-034 | `SecurityConfig` | 2 |
| T118 | Test | `SecurityAccessTest` + `UsuarioAdminTest`: login 5 roles, 403, inactivo, alta y estado de usuarios | AC-001.1, AC-002.1, AC-006.1, AC-032.2 | MockMvc `formLogin` | 3 |
| T119 | Impl | Estados vacíos amables en todas las secciones dinámicas | NFR-MKA-013 | 18 plantillas revisadas | 2 |
| T120 | Impl | Responsive 360/768/1366, contraste AA, labels, foco visible, objetivos ≥44 px | NFR-MKA-010, NFR-MKA-011 | CSS + inspección + Lighthouse | 3 |
| T121 | Test | `LandingPerformanceTest`: 1.000 combates, 20 ejecuciones, p95 < 2 s; consultas p95 < 300 ms | NFR-MKA-012 | Testcontainers + cronómetro | 5 |
| T122 | Doc | Actualizar ER (Mermaid, diccionario, V2), matriz de trazabilidad y matriz rol × caso de uso | NFR-MKA-003 | `docs/02-modelo-er.md`, `docs/trazabilidad.md` | 2 |
| T123 | Doc | Review y retro del Sprint 1 + notas de demo | — | `scrum/sprint-1/review.md`, `retro.md` | 1 |
| T124 | Ops | `mvn verify` verde, push a `main`, deploy Render Live, `/salud` y login 5 roles | NFR-MKA-008, NFR-MKA-009 | CI + Render | 2 |
| T125 | Test | Regresión de combates simulados, historial inmutable, moderación y balance existentes | REQ-MKA-011…017, 020, 021, 025 | `CombateWebTest`, `ModeracionTest`, `BalanceTest` | 3 |

**Total Sprint 1:** 65 puntos (incluye pruebas y documentación).

### Sprint 1 — Cierre (extensión aprobada por el PO, 2026-12-03)

**Motivo:** el Sprint 1 tenía código sin commit y Render seguía sirviendo la versión anterior. El cierre
completa el hero, los cupos disponibles, el detalle de arena, la semilla y la evidencia de rendimiento,
y termina con commit, push y deploy.

| ID | Tipo | Tarea | Requisito | Prueba / evidencia | Est. | Estado |
|---|---|---|---|---|---:|---|
| T126 | Test | `LandingControllerTest#heroOfreceIngresarYVerTorneos` | AC-026.1, REQ-MKA-032 | MockMvc + Testcontainers | 2 | En curso (CI pendiente) |
| T127 | Impl | Hero con botones “Ingresar” y “Ver torneos” | REQ-MKA-026, 032 | `inicio.html` | 1 | Hecha |
| T128 | Test + Impl | Cupos disponibles por torneo en la landing (consulta agregada) | REQ-MKA-030, AC-030.1 | `LandingControllerTest#proximosTorneosMuestranCuposDisponibles` | 3 | En curso (CI pendiente) |
| T129 | Test | `ArenaDetalleTest`: datos, torneos, combates, estados vacíos y enlace desde la lista | REQ-MKA-033, AC-010.1 | MockMvc + Testcontainers | 2 | En curso (CI pendiente) |
| T130 | Impl | `GET /arenas/{id}` + `arenas/detalle.html` + regla de seguridad pública | REQ-MKA-033 | Controlador, vista y `SecurityConfig` | 3 | Hecha |
| T131 | Test | `SeedDataTest`: cifras 8/3/2/12/30, sin torneos cerrados, idempotencia | REQ-MKA-041, AC-041.1 | Testcontainers + `app.seed=true` | 2 | En curso (CI pendiente) |
| T132 | Impl | Semilla: inscripciones y combates solo sobre torneos ABIERTO | BR-MKA-003, REQ-MKA-041 | `DatosIniciales` | 2 | Hecha |
| T133 | Test | `LandingPerformanceTest`: 1.000 combates, 20 ejecuciones, p95 < 2 s | NFR-MKA-012, AC-026.4 | Testcontainers + cronómetro | 3 | En curso (CI pendiente) |
| T134 | Doc | Tasks, trazabilidad, README, modelo ER y Scrum del cierre | NFR-MKA-003 | Documentos actualizados | 2 | Hecha |
| T135 | Ops | `mvn verify` en CI, commit, push a `main`, Render Live, `/salud` y login de 5 roles | NFR-MKA-008, 009 | CI + URL pública | 2 | En curso |

**Total del cierre:** 22 puntos.

## Sprint 2 — “Organizar y competir”

**Sprint Goal:** los roles gestionan el ciclo completo de un torneo con reglas verificables y resultados oficiales.

| ID | Tipo | Tarea | Requisito | Prueba / evidencia | Est. |
|---|---|---|---|---|---|
| T201 | Test | `TorneoRulesTest`: cupo, duplicado, cerrado, solo JUGADOR, dueño, resultado 2–0/2–1 | BR-MKA-001…006, BR-MKA-010 | JUnit + Testcontainers | 3 |
| T202 | Impl | Migración `V3__combate_oficial.sql` + enum `ModoCombate` + campos de resultado | REQ-MKA-037 | Flyway + entidades | 3 |
| T203 | Impl | Métodos de dominio: `Torneo.inscribir`, `Torneo.hayCupo`, `Combate.programarOficial`, `Combate.registrarResultado` | REQ-MKA-036, REQ-MKA-037 | `AccionInvalidaException` | 5 |
| T204 | Test | `TorneoWebTest`: inscripción con cupo, duplicado, auto-inscripción y cierre | AC-036.1, AC-018.1 | MockMvc | 3 |
| T205 | Impl | Inscripción del JUGADOR y del ORGANIZADOR con control de cupo | REQ-MKA-036 | Controlador + vista | 3 |
| T206 | Test | `CombateOficialWebTest`: programar y registrar resultado; ranking del torneo; 403 | AC-037.1 | MockMvc | 3 |
| T207 | Impl | Programación y registro de resultado oficial por ORGANIZADOR/ADMIN | REQ-MKA-037 | Controlador + vistas | 5 |
| T208 | Test | `CrudPermisosTest`: editar/borrar luchador, arena, movimiento, torneo y usuario por rol | AC-035.1 | MockMvc | 5 |
| T209 | Impl | CRUD con edición/borrado y validación en catálogo, torneos y usuarios | REQ-MKA-035 | Formularios + PRG | 8 |
| T210 | Impl | Regla de dueño del torneo y bloqueo de edición de FINALIZADO salvo ADMIN | BR-MKA-005, BR-MKA-006 | Tests T208 | 3 |
| T211 | Impl | Auditoría de cada cambio de estado con motivo cuando aplique | REQ-MKA-023 | `Auditoria` en controladores | 2 |
| T212 | Test | `RoleMatrixTest`: 5 roles × rutas nuevas, 200/403 esperados | NFR-MKA-004 | MockMvc parametrizado | 3 |
| T213 | Doc | Review/retro del Sprint 2, trazabilidad y notas de demo | — | `scrum/sprint-2/` | 1 |
| T214 | Ops | Deploy Render Live y verificación de escritura por rol | NFR-MKA-008 | CI + Render | 2 |

**Total Sprint 2:** 49 puntos.

## Sprint 3 — “Ranking, auditoría y liberación”

**Sprint Goal:** resultados confiables, auditables y exportables; release aprobada por el PO.

| ID | Tipo | Tarea | Requisito | Prueba / evidencia | Est. |
|---|---|---|---|---|---|
| T301 | Test | `RankingTest`: 3 pts, exclusión de anulados, desempate puntos→victorias→nombre, filtro por torneo | AC-019.1, AC-038.1 | JUnit + Testcontainers | 3 |
| T302 | Impl | Ranking con desempates y filtro por torneo en `/arena` y detalle de torneo | REQ-MKA-019, REQ-MKA-038 | Consultas + vistas | 3 |
| T303 | Test | `AuditoriaTest`: UTC, motivo obligatorio, filtros por usuario/acción/fecha | AC-022.1, AC-023.1, AC-039.1 | MockMvc + BD | 3 |
| T304 | Impl | Migración `V4__auditoria_utc_motivo.sql` + `Auditoria` con `Instant` y motivo | REQ-MKA-023, REQ-MKA-039 | Flyway + entidad | 3 |
| T305 | Impl | Registrar motivo en anulación, cierre y cambios de estado; vista ISO-8601 | REQ-MKA-039 | Controladores + plantilla | 3 |
| T306 | Test | `ExportCsvTest`: `text/csv`, `Content-Disposition`, filas, 403 por rol | AC-040.1 | MockMvc | 2 |
| T307 | Impl | Exportación CSV con `HttpServletResponse` (sin REST) | REQ-MKA-040 | Controlador + servicio MVC | 3 |
| T308 | Test | `QueryPerformanceTest`: p95 < 300 ms en ranking, landing y listados con 1.000 combates | NFR-MKA-012 | Testcontainers + cronómetro | 3 |
| T309 | Impl | Índices y ajustes de consultas si la medición supera el umbral | NFR-MKA-012 | `EXPLAIN` + migración aditiva | 2 |
| T310 | Doc | Matriz de trazabilidad completa y matriz rol × caso de uso final | NFR-MKA-003 | `docs/trazabilidad.md` | 2 |
| T311 | Doc | Notas de versión y checklist de release | NFR-MKA-008 | `docs/release-notes.md` | 1 |
| T312 | Ops | `mvn verify` verde, deploy Live, `/salud`, login 5 roles y exportación | NFR-MKA-008, NFR-MKA-009 | CI + Render | 2 |
| T313 | Doc | Review/retro del Sprint 3 y decisión de release del PO | — | `scrum/sprint-3/` | 1 |

**Total Sprint 3:** 31 puntos.

## Resumen de esfuerzo

| Sprint | Puntos | Entregable |
|---|---:|---|
| 0 | — | Puertas 0–3 y artefactos SDD/Scrum |
| 1 | 65 | Landing, `/arena`, catálogo paginado, CSV, semilla, pruebas |
| 2 | 49 | CRUD, cupo, inscripciones, combate oficial, permisos |
| 3 | 31 | Ranking, auditoría UTC, exportación, rendimiento y release |

## Definition of Done (resumen)

Una tarea se considera `Hecha` cuando: (1) su prueba existe y pasa; (2) el criterio de aceptación se demuestra en local; (3) no introduce Service/REST/MongoDB/H2/servlets; (4) la documentación y la matriz de trazabilidad están actualizadas; (5) `mvn verify` está en verde; (6) el deploy de Render queda Live si la tarea toca `main`.
