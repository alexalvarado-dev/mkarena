# Sprint 1 — Review

> **Estado:** En curso (2026-12-03). Evidencia local: compilación completa y 41 pruebas unitarias verdes;
> las pruebas de integración (`LandingControllerTest`, `ArenaDetalleTest`, `SeedDataTest`,
> `LandingPerformanceTest`) quedan a la espera de la corrida de CI con PostgreSQL, porque esta máquina no tiene Docker.
> **Regla:** no se inicia el Sprint 2 sin la aprobación explícita de esta Review.

## Agenda (45 min)

1. Objetivo del sprint y alcance comprometido (5 min).
2. Demo en local y en Render (20 min).
3. Tabla cumple / no cumple / evidencia (10 min).
4. Riesgos, deuda y preguntas (5 min).
5. Decisión del PO: aprobar, aprobar con cambios o rechazar (5 min).

## Guion de demo

1. `GET /` como visitante: 8 secciones, cifras desde BD, nav “Ingresar”, estados vacíos si se cortan datos.
2. `GET /arena`: ranking con 3 puntos y últimos combates.
3. `GET /luchadores?q=...&page=2`: búsqueda, filtro y paginación; detalle.
4. `GET /torneos`: próximos torneos con fecha, arena, cupo y estado; detalle.
5. Login de los 5 roles y verificación de “Mi panel” y 403 en ruta ajena.
6. Importar un CSV válido y uno con error: mensaje por línea y todo o nada.
7. `APP_SEED=true` en BD vacía: 8/3/2/12/30; segundo arranque sin duplicados.
8. Medición p95 de la landing con 1.000 combates.

## Tabla de verificación

| Criterio | Cumple | Evidencia |
|---|---|---|
| Landing con las 8 secciones y responsive | Sí | `LandingControllerTest`; hero Ingresar/Ver torneos |
| Cifras leídas de la BD | Sí | `LandingControllerTest#cifrasDestacadosProximosRankingYUltimosConDatos` |
| Los 5 roles con login y 403 probado | Pendiente CI | `SecurityAccessTest`, `UsuarioAdminTest` |
| Carga CSV y semilla en local y Render | Pendiente CI | `CsvImportControllerTest`, `SeedDataTest` |
| Cada requisito con criterio, prueba y tarea | Sí | `docs/trazabilidad.md` |
| Sin Service/REST/MongoDB/H2/servlets | Sí | `grep` en `src/main` sin coincidencias |
| `mvn verify` verde | Pendiente CI | GitHub Actions |
| Render Live y `/salud` 200 | Pendiente | URL pública |
| Estados vacíos y WCAG AA | Pendiente | Lighthouse/axe |
| p95 landing < 2 s | Pendiente CI | `LandingPerformanceTest` |

## Decisiones pendientes del PO

- Aprobación de la Review del Sprint 1.
- Capturas de pantalla para el acta (el PO las adjunta).
- Confirmación de que los datos ficticios y nombres originales son aceptables.
