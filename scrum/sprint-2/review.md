# Sprint 2 — Review

> **Estado:** Pendiente. Se completa al final del Sprint 2.

## Agenda

1. Objetivo y compromiso (5 min).
2. Demo de CRUD, inscripción con cupo y resultado oficial (20 min).
3. Tabla cumple / no cumple / evidencia (10 min).
4. Riesgos y deuda (5 min).
5. Decisión del PO (5 min).

## Guion de demo

1. DISEÑADOR edita un luchador y borra una arena sin torneos; error claro si está en uso.
2. ORGANIZADOR crea un torneo con cupo 8; intenta el noveno inscrito → rechazo.
3. JUGADOR se auto-inscribe; segundo intento → duplicado rechazado.
4. ORGANIZADOR programa un combate oficial y registra 2–1; el ranking del torneo se actualiza.
5. JUGADOR intenta registrar el resultado → 403.
6. MODERADOR anula un combate con motivo; ADMIN edita un finalizado; JUGADOR recibe 403.
7. Matriz de roles: 5 usuarios × rutas nuevas.

## Tabla de verificación

| Criterio | Cumple | Evidencia |
|---|---|---|
| CRUD con permisos y validación | Pendiente | `CrudPermisosTest` |
| Inscripción con cupo y duplicado | Pendiente | `TorneoWebTest` |
| Combate oficial con resultado | Pendiente | `CombateOficialWebTest` |
| Reglas BR con prueba | Pendiente | `TorneoRulesTest` |
| Auditoría de cambios | Pendiente | `AuditoriaTest` |
| 403 por rol en todas las rutas | Pendiente | `RoleMatrixTest` |
| `mvn verify` verde | Pendiente | CI |
| Render Live | Pendiente | URL pública |

## Decisiones pendientes del PO

- Aprobación de la Review del Sprint 2.
- Confirmación del flujo de combate oficial frente al simulado.
