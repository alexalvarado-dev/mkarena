# Definition of Ready (DoR)

Una historia o tarea entra al Sprint solo si cumple **todo** lo siguiente:

1. Está en `scrum/product-backlog.md` con `PBI-##` y `HU-##`.
2. Tiene requisito `REQ-MKA-###`/`NFR-MKA-###`/`BR-MKA-###` en `spec.md` (nada de código sin requisito).
3. Tiene al menos un criterio `AC-###.#` en formato Given/When/Then.
4. Tiene una tarea `T###` y una prueba prevista en `docs/trazabilidad.md`.
5. Está estimada y cabe en un sprint.
6. No depende de una aclaración abierta del PO (o la aclaración está resuelta).
7. No introduce Service, REST, MongoDB, H2 ni servlets manuales.
8. Si toca el esquema, existe la migración Flyway planificada y el impacto en `validate` está claro.

# Definition of Done (DoD)

Una tarea está `Hecha` solo si:

1. La prueba se escribió **antes** del código y pasa con PostgreSQL 16.
2. `mvn -B verify` está en verde en local y en CI.
3. El criterio de aceptación se demuestra (test, captura o comando).
4. La matriz `docs/trazabilidad.md` pasa de `Diseñado` a `Verde` para el requisito.
5. No hay `@Service`/`*Service`, `@RestController`/`@ResponseBody`, MongoDB, H2 ni `HttpServlet`.
6. El esquema está en una migración versionada y `ddl-auto=validate` pasa.
7. La documentación afectada está actualizada (`spec`, `plan`, `tasks`, ER, ADR, Scrum).
8. Si toca `main`, el deploy de Render queda **Live** y `/salud` responde 200.
9. No se versionan secretos ni datos reales.
10. La Review del sprint la aprueba el PO.

# Definition of Ready / Done — puertas

- **Puerta 0:** Fase 0 aprobada (roles y sprints).
- **Puerta 1:** `spec.md` aprobado.
- **Puerta 2:** `plan.md` aprobado.
- **Puerta 3:** `tasks.md` aprobado.
- **Review de sprint:** demo + tabla cumple/no cumple + aprobación explícita del PO.
- **Release:** decisión del PO al cierre del Sprint 3.
