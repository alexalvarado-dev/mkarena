# Sprint 3 — Goal

> **Sprint:** 3 · **Fechas:** por confirmar · **Estado:** Planificado (requiere Review 2 aprobada)
> **Goal:** resultados confiables, auditables y exportables; release aprobada por el PO.

## Valor entregado

- Ranking con 3 puntos, desempates definidos y filtro por torneo.
- Auditoría con fecha UTC y motivo obligatorio.
- Exportación CSV de resultados por MVC.
- Rendimiento p95 medido y seguridad por rol verificada en todas las rutas.
- Trazabilidad completa, notas de versión y decisión de release.

## Sprint Backlog (resumen)

| PBI | HU | REQ | Tareas | Puntos |
|---|---|---|---|---:|
| PBI-11 | HU-14 | REQ-MKA-023, 039 | T303–T305 | 9 |
| PBI-12 | HU-13 | REQ-MKA-019, 038 | T301–T302 | 6 |
| PBI-13 | HU-15 | REQ-MKA-040 | T306–T307 | 5 |
| PBI-14 | HU-16 | NFR-MKA-003, 008, 009, 012 | T308–T313 | 11 |

**Total:** 31 puntos.

## Dependencias

- Review del Sprint 2 aprobada.
- Migración V4 compatible con datos existentes.
- Datos de 1.000 combates para la medición de rendimiento.

## Riesgos

| Riesgo | Mitigación |
|---|---|
| V4 cambia el tipo de `auditoria.fecha` | Testcontainers con datos previos + `USING ... AT TIME ZONE 'UTC'` |
| p95 supera 2 s en Landing | Índices, `LIMIT` y consultas agregadas; medir antes de optimizar |
| Exportación interpretada como REST | `HttpServletResponse`, sin `@ResponseBody` |

## Criterio de éxito

Demo de AC-038.1, AC-039.1, AC-040.1, AC-019.1, con p95 documentado, matriz de trazabilidad en
`Verde`, `mvn verify` verde y Render Live. El PO firma la decisión de release.
