# Sprint 2 — Goal

> **Sprint:** 2 · **Fechas:** por confirmar · **Estado:** Planificado (requiere Review 1 aprobada)
> **Goal:** los roles gestionan el ciclo completo de un torneo con reglas verificables y resultados oficiales.

## Valor entregado

- CRUD de catálogo, torneos y usuarios con permisos y validación.
- Inscripción con cupo, sin duplicados y con auto-inscripción del JUGADOR.
- Programación de combates de torneo y registro de resultado por el ORGANIZADOR.
- Reglas `BR-MKA-###` con prueba y mensajes claros.
- Auditoría de cada cambio de estado.
- Matriz de permisos por rol probada.

## Sprint Backlog (resumen)

| PBI | HU | REQ | Tareas | Puntos |
|---|---|---|---|---:|
| PBI-08 | HU-09 | REQ-MKA-035 | T208–T210 | 16 |
| PBI-09 | HU-10 | REQ-MKA-018, 036 | T201, T204, T205 | 11 |
| PBI-10 | HU-11 | REQ-MKA-037 | T202, T203, T206, T207 | 16 |
| PBI-11 (avance) | HU-12 | REQ-MKA-005, 023 | T211–T212 | 5 |
| — | — | — | T213–T214 | 3 |

**Total:** 49 puntos.

## Dependencias

- Review del Sprint 1 aprobada.
- Migración V3 y `ModoCombate` en el mismo commit.
- Seed con torneos abiertos e inscripciones para la demo.

## Decisiones y riesgos

- **ADR-004**: combate oficial separado del simulado.
- Riesgo: confundir “Mis combates” (simulados) con “Combates del torneo” (oficiales) → etiquetas y
  rutas separadas en la UI.
- Riesgo: el dueño del torneo debe validarse en servidor, no solo en la vista.

## Criterio de éxito

Demo de AC-035.1, AC-036.1, AC-018.1, AC-037.1 y pruebas de 403 por rol, con Render Live.
