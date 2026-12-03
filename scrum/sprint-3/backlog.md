# Sprint 3 — Sprint Backlog

> **Goal:** ranking, auditoría y liberación. **Estado:** Planificado.

| Tarea | Tipo | Entregable | REQ/AC | Prueba | Est. |
|---|---|---|---|---|---:|
| T301 | Test | 3 puntos, anulados, desempates, filtro | AC-019.1, 038.1 | `RankingTest` | 3 |
| T302 | Impl | Ranking con desempates y filtro | REQ-MKA-019, 038 | `RankingTest` | 3 |
| T303 | Test | UTC, motivo, filtros de auditoría | AC-022.1, 023.1, 039.1 | `AuditoriaTest` | 3 |
| T304 | Impl | Migración V4 + `Auditoria` con `Instant` y motivo | REQ-MKA-023, 039 | Flyway | 3 |
| T305 | Impl | Motivo en anulaciones/cierres + vista ISO-8601 | REQ-MKA-039 | `AuditoriaTest` | 3 |
| T306 | Test | Cabeceras y contenido CSV + 403 | AC-040.1 | `ExportCsvTest` | 2 |
| T307 | Impl | Descarga CSV con `HttpServletResponse` | REQ-MKA-040 | `ExportCsvTest` | 3 |
| T308 | Test | p95 de consultas < 300 ms | NFR-MKA-012 | `QueryPerformanceTest` | 3 |
| T309 | Impl | Índices/ajustes si hace falta | NFR-MKA-012 | `EXPLAIN` | 2 |
| T310 | Doc | Trazabilidad y matriz de roles final | NFR-MKA-003 | `docs/trazabilidad.md` | 2 |
| T311 | Doc | Notas de versión | NFR-MKA-008 | `docs/release-notes.md` | 1 |
| T312 | Ops | Deploy Live + verificación final | NFR-MKA-008, 009 | Render | 2 |
| T313 | Doc | Review/retro y decisión de release | — | `scrum/sprint-3/` | 1 |

## Orden de ejecución

1. T301–T302 (ranking).
2. T303–T305 (auditoría).
3. T306–T307 (exportación).
4. T308–T309 (rendimiento).
5. T310–T313 (cierre y release).
