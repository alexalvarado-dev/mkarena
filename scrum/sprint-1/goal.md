# Sprint 1 — Goal

> **Sprint:** 1 · **Fechas:** 2026-12-02 → 2026-12-03 · **Estado:** Implementado; cierre pendiente de CI y deploy
> **Goal:** cualquier visitante entiende MKArena y explora el catálogo; los 5 roles entran y ven su panel.

## Valor entregado

- Landing pública de 8 secciones en `/`, con cifras reales de la BD.
- Resumen de la arena movido a `/arena` y disponible para todos.
- Catálogo de luchadores, arenas y torneos con búsqueda, filtro y paginación.
- Importación CSV por formulario MVC y semilla de demostración suficiente.
- Login por formulario con los 5 roles y navegación por sesión.
- Estados vacíos, responsive, accesibilidad AA y rendimiento medido.

## Sprint Backlog (resumen)

| PBI | HU | REQ | Tareas | Puntos |
|---|---|---|---|---:|
| PBI-01 | HU-01, HU-02 | REQ-MKA-026, 028–032 | T104–T108, T120 | 18 |
| PBI-02 | HU-03 | REQ-MKA-024, 027 | T107 | 3 |
| PBI-03 | HU-04 | REQ-MKA-010, 033 | T102, T109, T110 | 13 |
| PBI-04 | HU-05 | REQ-MKA-001–006 | T117, T118 | 8 |
| PBI-05 | HU-06 | REQ-MKA-034 | T111–T114 | 13 |
| PBI-06 | HU-07 | REQ-MKA-041 | T115, T116 | 8 |
| PBI-07 | HU-08 | NFR-MKA-010–014 | T119–T121 | 8 |

**Total:** 65 puntos (incluye pruebas, documentación y deploy).

## Dependencias

- Aprobación de las Puertas 1–3 (T101).
- Migración V2 y entidades en el mismo commit (T103).
- Datos semilla para que la landing tenga contenido (T116) antes de la demo.

## Riesgos del sprint

| Riesgo | Mitigación |
|---|---|
| La semilla de 30 combates tarda en arrancar | `Random` fijo, 8 luchadores, medir el arranque |
| El contraste del rojo de marca falla AA | Paleta con rojo claro para texto sobre oscuro |
| `validate` bloquea el arranque por V2 | Testcontainers aplica V1+V2 en CI antes del deploy |
| El parser CSV no cubre comillas | `CsvFileTest` con casos límite |

## Criterio de éxito del sprint

Demo contra AC-026.1, AC-027.1, AC-028.1, AC-032.1, AC-033.1, AC-034.1, AC-041.1, AC-001.1,
AC-006.1 y NFR-MKA-012, con Render Live y `mvn verify` verde.
