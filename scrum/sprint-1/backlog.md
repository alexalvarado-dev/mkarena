# Sprint 1 — Sprint Backlog

> **Goal:** ver y consultar la arena. **Estado:** Implementado; cierre T126–T135 en curso.
> Cada fila tiene prueba antes del código (ver `tasks.md`).

| Tarea | Tipo | Entregable | REQ/AC | Prueba | Est. |
|---|---|---|---|---|---:|
| T102 | Test | Repositorios paginados y proyección de victorias | REQ-MKA-029, 033 | `LuchadorRepositoryTest` | 2 |
| T103 | Impl | Migración V2 + campos de entidad | REQ-MKA-028–030, 036 | `mvn verify` + Flyway | 3 |
| T104 | Impl | Consultas de landing | REQ-MKA-028–030 | Repos + `LandingStats` | 2 |
| T105 | Test | Landing 8 secciones, cifras, nav, vacío | AC-026.1/.2, 028.1, 032.1 | `LandingControllerTest` | 3 |
| T106 | Impl | `LandingController` + `inicio.html` | REQ-MKA-026, 028–032 | MockMvc | 5 |
| T107 | Impl | `/arena` + `arena/resumen.html` | REQ-MKA-027 | `ArenaControllerTest` | 2 |
| T108 | Impl | Nav por sesión + footer | REQ-MKA-032 | `LandingControllerTest` | 2 |
| T109 | Test | Paginación, filtros y detalle | AC-033.1, 010.1 | `CatalogoControllerTest` | 3 |
| T110 | Impl | Catálogo paginado + detalle | REQ-MKA-010, 033 | `CatalogoControllerTest` | 5 |
| T111 | Test | Parser CSV | REQ-MKA-034 | `CsvFileTest` | 2 |
| T112 | Impl | Parser + validadores `desdeCsv` | REQ-MKA-034 | `CsvFileTest` | 3 |
| T113 | Test | Importación todo o nada + 403 | AC-034.1/.2/.3 | `CsvImportControllerTest` | 3 |
| T114 | Impl | Rutas `/importar/*` + formularios | REQ-MKA-034 | MockMvc | 5 |
| T115 | Test | Semilla 8/3/2/12/30 e idempotencia | AC-041.1 | `SeedDataTest` | 3 |
| T116 | Impl | `DatosIniciales` ampliado | REQ-MKA-041 | `SeedDataTest` | 5 |
| T117 | Impl | Reglas de seguridad nuevas | REQ-MKA-032, 034 | `SecurityAccessTest` | 2 |
| T118 | Test | Login 5 roles, 403, inactivo, regresión de combate | AC-001.1, 002.1, 006.1 | `SecurityAccessTest`, `CombateWebTest` | 3 |
| T119 | Impl | Estados vacíos | NFR-MKA-013 | Revisión de plantillas | 2 |
| T120 | Impl | Responsive + WCAG AA + CSS propio | NFR-MKA-010, 011 | Lighthouse/axe | 3 |
| T121 | Test | p95 landing < 2 s y consultas < 300 ms | NFR-MKA-012 | `LandingPerformanceTest` | 5 |
| T122 | Doc | ER v2 + trazabilidad + matriz de roles | NFR-MKA-003 | Documentos | 2 |
| T123 | Doc | Review + retro | — | `review.md`, `retro.md` | 1 |
| T124 | Ops | CI verde + Render Live | NFR-MKA-008, 009 | `/salud`, login 5 roles | 2 |
| T125 | Test | Regresión de combates, historial, moderación y balance | REQ-MKA-011…017, 020, 021, 025 | `CombateWebTest`, `ModeracionTest`, `BalanceTest` | 3 |

## Extensión de cierre (aprobada por el PO el 2026-12-03)

| Tarea | Tipo | Entregable | REQ/AC | Prueba | Est. |
|---|---|---|---|---|---:|
| T126–T127 | Test + Impl | Hero con “Ingresar” y “Ver torneos” | AC-026.1, REQ-MKA-032 | `LandingControllerTest#heroOfreceIngresarYVerTorneos` | 3 |
| T128 | Test + Impl | Cupos disponibles por torneo en la landing | AC-030.1 | `LandingControllerTest#proximosTorneosMuestranCuposDisponibles` | 3 |
| T129–T130 | Test + Impl | Detalle de arena con torneos y combates | REQ-MKA-033 | `ArenaDetalleTest` | 5 |
| T131–T132 | Test + Impl | Semilla sin torneos cerrados e idempotente | AC-041.1, BR-MKA-003 | `SeedDataTest` | 4 |
| T133 | Test | p95 de la landing con 1.000 combates | NFR-MKA-012 | `LandingPerformanceTest` | 3 |
| T134 | Doc | Tasks, trazabilidad, README, ER y Scrum | NFR-MKA-003 | Documentos | 2 |
| T135 | Ops | CI, commit, push y Render Live | NFR-MKA-008/009 | CI + `/salud` | 2 |

## Orden de ejecución

1. T102–T104 (datos y consultas base).
2. T105–T108 (landing y `/arena`).
3. T109–T110 (catálogo).
4. T111–T114 (CSV).
5. T115–T116 (semilla).
6. T117–T118 (seguridad y pruebas de rol).
7. T119–T121 (calidad y rendimiento).
8. T122–T124 (documentación y deploy).
