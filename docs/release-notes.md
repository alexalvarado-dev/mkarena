# Notas de versión — MKArena

> **Estado:** Pendiente del Sprint 3. Se completa con la decisión de release del PO.

## 1.0.0 — (fecha por confirmar)

### Añadido

- Landing pública de 8 secciones en `/` y resumen de la arena en `/arena`.
- Catálogo paginado con búsqueda y filtros.
- Importación CSV por formulario MVC y semilla de demostración.
- CRUD con permisos, inscripciones con cupo y combate oficial.
- Ranking con desempates, auditoría UTC y exportación CSV.

### Cambiado

- `/` deja de ser el resumen y pasa a ser la landing; `/ranking` queda como alias de `/arena`.
- Esquema evoluciona con Flyway V2–V4 (PostgreSQL).

### Seguridad

- Login por formulario con 5 roles, BCrypt, CSRF y 403 por ruta.
- Secretos solo por variables de entorno (`sync: false`).

### Verificación

- `mvn -B verify` verde.
- Render Live y `/salud` 200.
- Matriz de trazabilidad en `Verde`.

## Pendientes conocidos

- El plan free de Render duerme por inactividad (~15 min).
- La base free de Render vence el 2027-01-02.
- Rotar la API key de Render usada durante el desarrollo.
