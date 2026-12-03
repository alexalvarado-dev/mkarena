# Sprint 3 — Review

> **Estado:** Pendiente. Se completa al final del Sprint 3.

## Agenda

1. Objetivo y compromiso (5 min).
2. Demo de ranking, auditoría y exportación (20 min).
3. Rendimiento y seguridad (10 min).
4. Tabla cumple / no cumple / evidencia (10 min).
5. Decisión de release del PO (5 min).

## Guion de demo

1. Ranking global y por torneo: 3 puntos, anulados excluidos, desempates visibles.
2. Anular un combate con motivo; auditoría muestra usuario, motivo y fecha UTC.
3. Exportar resultados del torneo: descarga `text/csv` con cabecera.
4. Medición p95 de landing y consultas con 1.000 combates.
5. Matriz de seguridad 5 roles × rutas.
6. `mvn verify` + Render Live + `/salud`.

## Tabla de verificación

| Criterio | Cumple | Evidencia |
|---|---|---|
| Ranking con desempates y filtro | Pendiente | `RankingTest` |
| Auditoría UTC con motivo | Pendiente | `AuditoriaTest` |
| Exportación CSV MVC | Pendiente | `ExportCsvTest` |
| p95 consultas < 300 ms | Pendiente | `QueryPerformanceTest` |
| p95 landing < 2 s | Pendiente | `LandingPerformanceTest` |
| Matriz de roles completa | Pendiente | `RoleMatrixTest` |
| Trazabilidad en Verde | Pendiente | `docs/trazabilidad.md` |
| `mvn verify` verde | Pendiente | CI |
| Render Live | Pendiente | URL pública |

## Decisión de release

| Pregunta | Respuesta del PO |
|---|---|
| ¿Apruebas la release 1.0? | Pendiente |
| ¿Aceptas los pendientes documentados? | Pendiente |
| ¿Autorizas el cierre del proyecto? | Pendiente |
