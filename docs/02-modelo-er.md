# MKArena — Modelo Entidad-Relación (PostgreSQL, SDD 001)

> **Versión:** v2.0 · **Fecha:** 2026-12-02 · **Fuente de verdad:** `docs/sdd/specs/001-mkarena/spec.md`.
> **Motor:** PostgreSQL 16 (local con Docker Compose y Render administrado). Sin MySQL, MongoDB ni H2.
> **Esquema:** solo migraciones Flyway versionadas; `spring.jpa.hibernate.ddl-auto=validate`.
> Los documentos históricos `docs/01`, `docs/03` y `docs/04` describen MySQL y quedan superados por
> este archivo, por `spec.md` y por `ADR-001`/`ADR-003`; la versión MySQL anterior de este documento
> también queda reemplazada.

## 1. Diagrama ER

```mermaid
erDiagram
  USUARIO ||--o{ COMBATE : "juega (jugador_id)"
  USUARIO ||--o{ INSCRIPCION : "se inscribe"
  USUARIO ||--o{ TORNEO : "organiza"
  USUARIO ||--o{ COMBATE : "registra resultado (resultado_registrado_por_id)"
  LUCHADOR ||--o{ MOVIMIENTO : "tiene (UK luchador_id,tipo)"
  LUCHADOR ||--o{ COMBATE : "luchador elegido"
  LUCHADOR ||--o{ COMBATE : "oponente del sistema"
  ARENA ||--o{ COMBATE : "se usa en"
  ARENA ||--o{ TORNEO : "aloja (arena_id, V2)"
  TORNEO |o--o{ COMBATE : "agrupa (opcional)"
  TORNEO ||--o{ INSCRIPCION : "tiene"
  COMBATE ||--|{ TURNO : "registra (inmutable)"
  COMBATE ||--o{ EVENTO_COMBATE : "registra (inmutable)"

  USUARIO {
    bigint id PK
    string nombre
    string email UK
    string password_hash "BCrypt"
    string rol "5 valores"
    boolean activo
    timestamp creado_en
  }
  LUCHADOR {
    bigint id PK
    string nombre UK
    string estilo "V2, NOT NULL"
    int vida "> 0"
    int ataque "> 0"
    int defensa "> 0"
    int velocidad "> 0"
    string descripcion
  }
  MOVIMIENTO {
    bigint id PK
    bigint luchador_id FK
    string nombre
    string tipo "LIGERO|FUERTE|ESPECIAL"
    int dano "> 0"
    int costo_energia "30 si ESPECIAL"
  }
  ARENA {
    bigint id PK
    string nombre UK
    string descripcion
  }
  TORNEO {
    bigint id PK
    string nombre
    string descripcion "nullable"
    string formato "ELIMINACION_SIMPLE|DOBLE_ELIMINACION|ROUND_ROBIN"
    string estado "ABIERTO|CERRADO"
    bigint organizador_id FK
    date fecha_inicio "V2, nullable"
    bigint arena_id FK "V2, nullable"
    int cupo_max "V2, 2..128"
    timestamp creado_en
  }
  INSCRIPCION {
    bigint id PK
    bigint torneo_id FK
    bigint jugador_id FK "UK(torneo_id,jugador_id)"
  }
  COMBATE {
    bigint id PK
    bigint jugador_id FK
    bigint luchador_id FK
    bigint oponente_id FK
    bigint arena_id FK
    bigint torneo_id FK "nullable"
    string modo "V3: SIMULADO|OFICIAL"
    string estado "EN_CURSO|FINALIZADO|ANULADO"
    int ronda "1..3"
    int turno_ronda "0..12"
    int victorias_jugador "0..2"
    int victorias_oponente "0..2"
    int vida_jugador ">= 0"
    int vida_oponente ">= 0"
    int energia_jugador "0..100"
    int energia_oponente "0..100"
    int energia_final "0..100"
    boolean ganador_jugador "nullable"
    boolean fatality
    string motivo_anulacion "nullable"
    bigint resultado_registrado_por_id FK "V3, nullable"
    timestamp resultado_registrado_en "V3, nullable"
    timestamp creado_en
  }
  TURNO {
    bigint id PK
    bigint combate_id FK
    int ronda
    int numero "1..12"
    string accion_jugador "LIGERO|FUERTE|ESPECIAL|BLOQUEO"
    string accion_oponente "LIGERO|FUERTE|ESPECIAL|BLOQUEO"
    int dano_al_oponente
    int dano_al_jugador
    int vida_jugador
    int vida_oponente
    int energia_jugador
    int energia_oponente
  }
  EVENTO_COMBATE {
    bigint id PK
    bigint combate_id FK
    int ronda
    string tipo "INICIO|FIN_RONDA|FIN_COMBATE|FATALITY|ANULACION"
    string detalle
    timestamp fecha
  }
  AUDITORIA {
    bigint id PK
    string usuario "correo ficticio en texto, sin FK"
    string accion
    string motivo "V4, nullable"
    string detalle
    timestamptz fecha "V4, UTC"
  }
```

## 2. Diccionario de datos (campos nuevos o modificados)

| Tabla | Columna | Tipo | Nulo | Regla | Migración |
|---|---|---|---|---|---|
| `luchadores` | `estilo` | `VARCHAR(40)` | No | `DEFAULT 'Equilibrado'`; texto original | V2 |
| `torneos` | `fecha_inicio` | `DATE` | Sí | Se muestra “Por confirmar” si falta | V2 |
| `torneos` | `arena_id` | `BIGINT` FK | Sí | `REFERENCES arenas(id)` | V2 |
| `torneos` | `cupo_max` | `INT` | No | `CHECK (cupo_max BETWEEN 2 AND 128)`; default 16 | V2 |
| `combates` | `modo` | `VARCHAR(20)` | No | `SIMULADO`/`OFICIAL`; default `SIMULADO` | V3 |
| `combates` | `resultado_registrado_por_id` | `BIGINT` FK | Sí | Usuario que registró el resultado oficial | V3 |
| `combates` | `resultado_registrado_en` | `TIMESTAMP(6)` | Sí | Se escribe al registrar el resultado | V3 |
| `auditoria` | `motivo` | `VARCHAR(255)` | Sí | Obligatorio en anulaciones y cierres | V4 |
| `auditoria` | `fecha` | `TIMESTAMPTZ` | No | UTC; se muestra ISO-8601 | V4 |

## 3. Migraciones Flyway

| Versión | Sprint | Contenido | Estado |
|---|---|---|---|
| `V1__init.sql` | existente | 10 tablas, checks, FKs, índices y 4 triggers de inmutabilidad | Aplicada |
| `V2__landing_cupo_estilo.sql` | 1 | `estilo`, `fecha_inicio`, `arena_id`, `cupo_max`, índice `(estado, fecha_inicio)` y backfill | Aplicada |
| `V3__combate_oficial.sql` | 2 | `modo`, resultado registrado por/en, check e índice | Planificada |
| `V4__auditoria_utc_motivo.sql` | 3 | `motivo` y `fecha` a `TIMESTAMPTZ` | Planificada |

Toda migración es aditiva y se despliega en el mismo commit que las entidades; si `validate` falla, el
arranque se bloquea (deseable).

## 4. Reglas de integridad y persistencia

- `INSCRIPCION (torneo_id, jugador_id)` y `MOVIMIENTO (luchador_id, tipo)` son únicas; el organizador
  inscribe al jugador antes de un combate de torneo (REQ-018).
- `TORNEO.formato` elige la estructura del cuadro: eliminación simple (N-1 combates), doble eliminación
  (2N-2 o 2N-1) o round-robin (N*(N-1)/2). `FormatoTorneo.cuadro()` proyecta los emparejamientos.
- `MOVIMIENTO.costo_energia = 30` cuando `tipo = ESPECIAL`; `BLOQUEO` es una acción del turno, no un
  movimiento persistido.
- Un combate se inicia solo si luchador y oponente son distintos y ambos tienen LIGERO, FUERTE y
  ESPECIAL (`Combate.validarInicio` + `findAllConMovimientos()`).
- `TURNO` y `EVENTO_COMBATE` son `@Immutable` en JPA y están protegidos por triggers `BEFORE UPDATE/DELETE`
  en PostgreSQL (`impedir_modificacion_historial`). La aplicación no expone rutas de edición ni borrado.
- `COMBATE.energia_final` se escribe al cerrar la ronda decisiva y es la única base para el Fatality.
- `COMBATE.estado = ANULADO` solo se alcanza desde la moderación con `motivo_anulacion` no vacío; los
  turnos y eventos previos se conservan.
- `AUDITORIA` no tiene FK: guarda el correo como texto para conservar la traza aunque la cuenta cambie.
- `COMBATE.modo = OFICIAL` exige torneo ABIERTO y jugador inscrito; el resultado lo registra el
  ORGANIZADOR dueño o ADMIN (ADR-004).
- La semilla (`APP_SEED=true`) es idempotente y solo usa datos ficticios.

## 5. Cardinalidades clave

Usuario 1—N Combate (como jugador) · Usuario 1—N Inscripción · Usuario 1—N Torneo (organizador) ·
Usuario 1—N Combate (resultado registrado) · Luchador 1—N Movimiento · Luchador 1—N Combate como
elegido y 1—N como rival · Arena 1—N Combate · Arena 1—N Torneo · Torneo 1—N Inscripción N—1 Usuario ·
Torneo 0..1—N Combate · Combate 1—N Turno · Combate 1—N EventoCombate.

## 6. Roles (5, CR-002)

ADMINISTRADOR (usuarios, activar/desactivar, auditoría, importación global) · JUGADOR (combates,
inscripción, historial propio) · DISEÑADOR (catálogo, movimientos, arenas, balance, CSV de catálogo) ·
ORGANIZADOR (torneos propios, inscripciones, combates oficiales y resultados, CSV de torneos) ·
MODERADOR (anulaciones con motivo, suspensiones). El visitante sin sesión solo consulta landing,
catálogo, torneos y ranking.
