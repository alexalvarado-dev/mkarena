# ADR-007 — Auditoría en UTC con motivo explícito

- **Estado:** Aceptado (sujeto a aprobación del PO en Puerta 3)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers)
- **IDs relacionados:** REQ-MKA-023, REQ-MKA-039, NFR-MKA-015, BR-MKA-007

## Contexto

`Auditoria` guarda `LocalDateTime.now()` y un `detalle` libre. Eso no garantiza UTC ni separa el
motivo exigido en anulaciones y cambios de estado. La vista de auditoría filtra por fecha y el PO
pide trazabilidad confiable.

## Decisión

1. Migración `V4__auditoria_utc_motivo.sql`:
   - `ALTER TABLE auditoria ADD COLUMN motivo VARCHAR(255);`
   - `ALTER TABLE auditoria ALTER COLUMN fecha TYPE TIMESTAMPTZ USING fecha AT TIME ZONE 'UTC';`
2. La entidad `Auditoria` usa `Instant fecha = Instant.now()` y añade `motivo`.
3. Constructores:
   - `Auditoria(usuario, accion, detalle)` para operaciones sin motivo.
   - `Auditoria(usuario, accion, motivo, detalle)` para anulaciones, cierres y cambios de estado.
4. La anulación de combate y el cierre de torneo exigen motivo no vacío (BR-MKA-007); si falta, se
   rechaza con `AccionInvalidaException` y no se escribe nada.
5. La vista `/auditoria` muestra la fecha en ISO-8601 UTC (`DateTimeFormatter.ISO_INSTANT`) y permite
   filtrar por usuario, acción y rango de fechas.
6. `spring.jpa.properties.hibernate.jdbc.time_zone=UTC` ya está configurado y se mantiene.

## Alternativas consideradas

- **Mantener `LocalDateTime` y asumir UTC**: no es verificable ni portable; descartado.
- **Guardar epoch millis**: pierde legibilidad en SQL; descartado.
- **Usar `detalle` para el motivo**: mezcla datos y complica filtros; se añade columna propia.

## Consecuencias

### Positivas
- Fechas comparables y auditables entre local y Render.
- El motivo es obligatorio y consultable.
- La migración conserva los valores existentes interpretándolos como UTC.

### Negativas / riesgos
- Cambia el tipo de columna; se prueba con datos existentes en Testcontainers antes del deploy.
- `Instant` en Thymeleaf requiere formateo explícito; se centraliza en la plantilla.

## Verificación

- `AuditoriaTest` comprueba UTC, motivo obligatorio y filtros.
- `flyway_schema_history` muestra V4 en Render.
- La vista muestra `2026-12-02T15:04:05Z` y no fechas locales ambiguas.
