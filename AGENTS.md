# AGENTS.md — MKArena

## Contexto para agentes
Este repositorio contiene **MKArena**, un proyecto académico de Programación Java desarrollado con **Spec-Driven Development (SDD)** y **Scrum**. Los agentes actúan como **Developers**: redactan spec, plan, tareas y código. El **Product Owner** es el usuario y aprueba cada puerta. No cambiar la especificación por iniciativa propia; registrar mejoras como “Sugerencias para el PO”.

## Fuentes de verdad
1. `docs/sdd/constitution.md` — principios y restricciones innegociables.
2. `docs/sdd/specs/001-mkarena/spec.md` — qué y porqué (cuando exista).
3. `docs/sdd/specs/001-mkarena/plan.md` — cómo técnico (cuando exista).
4. `docs/sdd/specs/001-mkarena/tasks.md` — tareas verificables (cuando exista).
5. `scrum/` — artefactos Scrum.
6. `docs/adr/` — decisiones arquitectónicas.

## Restricciones innegociables (no violar)
- **Stack permitido**: Java + Spring Boot + Spring MVC (servlet interno), Thymeleaf, Bootstrap, JPA/Hibernate, Spring Data JPA/DAO/EntityManager, PostgreSQL local (Docker Compose) y PostgreSQL administrado en Render. Carga local por CSV vía MVC y/o semilla Flyway/data.sql sobre PostgreSQL.
- **NO capa Service**: ninguna clase `*Service`, ninguna anotación `@Service`. Lógica en entidades (dominio rico), validadores, DAO/repositorios y controladores MVC. Transacciones declaradas en ADR.
- **NO REST**: ningún `@RestController`, ningún `@ResponseBody` como API, ni Spring Data REST.
- **NO MongoDB, NO H2**: ni en pruebas; usar Testcontainers o BD local PostgreSQL.
- **NO servlets manuales**: no `HttpServlet`, no `web.xml`, no `@WebServlet`.
- **Interfaz aceptada**: `@Controller` + Thymeleaf, POST-Redirect-GET, formularios HTML, subida/descarga MVC, Spring Security login por formulario. SOAP solo si el PO lo pide.

## Forma de trabajo
- Trabajar por fases SDD y detenerse en cada puerta para pedir aprobación del PO.
- No inventar requisitos. Marcar dudas como `[NECESITA ACLARACIÓN]` y supuestos como `[SUPUESTO]`.
- Usar IDs trazables: `REQ-MKA-###`, `NFR-MKA-###`, `BR-MKA-###`, `HU-##`, `AC-###.#`, `ADR-###`, `T###`, `PBI-##`.
- Pruebas antes del código. Cada requisito debe tener criterio, prueba y tarea.
- Mantener cambios pequeños, verificables y consistentes con la estructura existente.
- No incluir datos reales de personas ni secretos.

## Convenciones rápidas
- Paquetes base: `com.mkarena`.
- Código/identificadores consistentes (inglés preferido en código Java nuevo; el código legado existente se mantiene coherente). Documentación en español.
- Rutas MVC kebab-case; vistas Thymeleaf kebab-case; tablas/columnas snake_case.

## Antes de cerrar cualquier entrega
Verificar: 5 roles con permisos probados, sin Service, sin REST, sin MongoDB/H2, sin servlets manuales, Thymeleaf+Bootstrap+JPA sobre PostgreSQL local, carga/consulta local documentada en README, trazabilidad completa, y sin aclaraciones pendientes sin registrar.
