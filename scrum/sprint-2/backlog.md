# Sprint 2 — Sprint Backlog

> **Goal:** organizar y competir. **Estado:** Planificado.

| Tarea | Tipo | Entregable | REQ/AC | Prueba | Est. |
|---|---|---|---|---|---:|
| T201 | Test | Cupo, duplicado, cerrado, rol, dueño, marcador | BR-MKA-001–006, 010 | `TorneoRulesTest` | 3 |
| T202 | Impl | Migración V3 + `ModoCombate` + resultado | REQ-MKA-037 | Flyway + entidades | 3 |
| T203 | Impl | Métodos de dominio de torneo/combate | REQ-MKA-036, 037 | `TorneoRulesTest` | 5 |
| T204 | Test | Inscripción, cupo, duplicado, cierre | AC-036.1, 018.1 | `TorneoWebTest` | 3 |
| T205 | Impl | Inscripción JUGADOR/ORGANIZADOR | REQ-MKA-036 | MockMvc | 3 |
| T206 | Test | Programar/registrar resultado + ranking | AC-037.1 | `CombateOficialWebTest` | 3 |
| T207 | Impl | Rutas y vistas de combate oficial | REQ-MKA-037 | MockMvc | 5 |
| T208 | Test | Editar/borrar por rol y FINALIZADO protegido | AC-035.1 | `CrudPermisosTest` | 5 |
| T209 | Impl | CRUD de catálogo, torneos y usuarios | REQ-MKA-035 | Formularios + PRG | 8 |
| T210 | Impl | Dueño de torneo y bloqueo de FINALIZADO | BR-MKA-005, 006 | `CrudPermisosTest` | 3 |
| T211 | Impl | Auditoría de cambios de estado | REQ-MKA-023 | `AuditoriaTest` | 2 |
| T212 | Test | Matriz de roles 5 × rutas nuevas | NFR-MKA-004 | `RoleMatrixTest`, `ModeracionTest` | 3 |
| T213 | Doc | Review, retro y trazabilidad | — | `scrum/sprint-2/` | 1 |
| T214 | Ops | Deploy Live + escritura por rol | NFR-MKA-008 | Render | 2 |

## Orden de ejecución

1. T201–T203 (reglas y esquema).
2. T204–T205 (inscripciones).
3. T206–T207 (combate oficial).
4. T208–T210 (CRUD y permisos).
5. T211–T212 (auditoría y matriz).
6. T213–T214 (cierre y deploy).
