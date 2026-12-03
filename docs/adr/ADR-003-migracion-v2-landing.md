# ADR-003 — Migración V2: fecha, arena, cupo y estilo para la landing

- **Estado:** Aceptado (sujeto a aprobación del PO en Puerta 2)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers)
- **IDs relacionados:** NFR-MKA-003, REQ-MKA-028…030, REQ-MKA-036, BR-MKA-001

## Contexto

La landing debe mostrar próximos torneos con fecha, arena y cupos, y los luchadores destacados
necesitan un estilo. El esquema actual (`V1__init.sql`) no tiene esos campos y `ddl-auto=validate`
impide añadirlos solo en las entidades. La base ya contiene datos de demostración en Render.

## Decisión

Crear la migración aditiva `V2__landing_cupo_estilo.sql`:

| Tabla | Cambio | Justificación |
|---|---|---|
| `luchadores` | `estilo VARCHAR(40) NOT NULL DEFAULT 'Equilibrado'` | Tarjetas de destacados |
| `torneos` | `fecha_inicio DATE` (nullable) | Próximos torneos y filtro por fecha |
| `torneos` | `arena_id BIGINT` FK a `arenas` (nullable) | Arena del torneo |
| `torneos` | `cupo_max INT NOT NULL DEFAULT 16` | Regla de cupo (BR-MKA-001) |
| `torneos` | índice `(estado, fecha_inicio)` | Consulta de próximos torneos |

- `fecha_inicio` y `arena_id` quedan **nullable** para no romper filas existentes; la UI muestra
  “Por confirmar” y la landing solo lista torneos con fecha.
- Se hace backfill idempotente de los torneos existentes: fecha a `CURRENT_DATE + 14` y arena a la
  primera arena disponible.
- La entidad `Torneo` gana `fechaInicio (LocalDate)`, `arena (@ManyToOne)`, `cupoMax (int)` con
  `@Column(nullable = false)` en `cupoMax`; `Luchador` gana `estilo`.
- Migración y entidades se despliegan en el mismo commit.

## Alternativas consideradas

- **`ddl-auto=update`**: prohibido por NFR-MKA-003 y riesgoso en producción; descartado.
- **Tabla nueva de torneos**: duplicaría el dominio; descartado.
- **Campos obligatorios con backfill y `SET NOT NULL`**: fallaría si la base no tuviera arenas;
  se optó por nullable + validación de aplicación.

## Consecuencias

### Positivas
- Evolución segura y reversible con Flyway.
- La landing y la regla de cupo se apoyan en datos reales.
- `validate` sigue detectando divergencias.

### Negativas / riesgos
- Datos antiguos con fecha/arena nula muestran “Por confirmar”.
- El backfill usa una fecha relativa; no representa un evento real (datos ficticios).

## Verificación

- `mvn verify` con Testcontainers aplica V1 + V2 desde cero.
- `flyway_schema_history` muestra V2 en Render tras el deploy.
- `POST /torneos` guarda fecha, arena y cupo; el detalle los muestra.
