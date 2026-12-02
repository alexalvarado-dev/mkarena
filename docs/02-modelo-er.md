# MK Arena — Modelo Entidad-Relación (Sprint 2, MySQL)

```mermaid
erDiagram
  USUARIO ||--o{ COMBATE : "juega (jugador_id)"
  USUARIO ||--o{ INSCRIPCION : "se inscribe"
  USUARIO ||--o{ TORNEO : "organiza"
  LUCHADOR ||--o{ MOVIMIENTO : "tiene (UK luchador_id,tipo)"
  LUCHADOR ||--o{ COMBATE : "luchador elegido"
  LUCHADOR ||--o{ COMBATE : "oponente del sistema"
  ARENA ||--o{ COMBATE : "se usa en"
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
    boolean activo "BIT"
    timestamp creado_en "DATETIME(6)"
  }
  LUCHADOR {
    bigint id PK
    string nombre UK
    int vida " > 0"
    int ataque " > 0"
    int defensa " > 0"
    int velocidad " > 0"
    string descripcion
  }
  MOVIMIENTO {
    bigint id PK
    bigint luchador_id FK
    string nombre
    string tipo "LIGERO|FUERTE|ESPECIAL"
    int dano " > 0"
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
    string estado "EN_CURSO|FINALIZADO|ANULADO"
    int ronda "1..3"
    int turno_ronda "0..12"
    int victorias_jugador "0..2"
    int victorias_oponente "0..2"
    int vida_jugador ">= 0"
    int vida_oponente ">= 0"
    int energia_jugador "0..100"
    int energia_oponente "0..100"
    int energia_final "snapshot del jugador al cerrar ronda decisiva"
    boolean ganador_jugador "BIT nullable"
    boolean fatality "BIT"
    string motivo_anulacion "nullable"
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
    int vida_jugador "snapshot tras el turno"
    int vida_oponente "snapshot tras el turno"
    int energia_jugador "snapshot tras el turno"
    int energia_oponente "snapshot tras el turno"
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
    string detalle
    timestamp fecha
  }
```

## Reglas de integridad y persistencia (MySQL)
- Motor único: **MySQL 8 / MariaDB 10.4+**; `ENGINE=InnoDB`, `utf8mb4`, `DATETIME(6)`, `BIT` para booleanos y `CHECK` para dominios (`CREATE DATABASE IF NOT EXISTS` y `INSERT IGNORE` hacen el script reimportable).
- `INSCRIPCION (torneo_id, jugador_id)` y `MOVIMIENTO (luchador_id, tipo)` son únicas; el Organizador inscribe al jugador antes de un combate de torneo (RF-18).
- `TORNEO.formato` elige la estructura del cuadro: eliminación simple (N-1 combates), doble eliminación (2N-2 o 2N-1 con repetición de la gran final) o round-robin (N*(N-1)/2). `FormatoTorneo.cuadro()` proyecta los emparejamientos por cabecera de serie; el resultado real sigue siendo el de los combates del torneo (RF-19, CR-006).
- `MOVIMIENTO.costo_energia = 30` cuando `tipo = ESPECIAL`; `BLOQUEO` no es un movimiento, es una acción del turno.
- Un combate se inicia solo si **luchador** y **oponente** son distintos y ambos tienen LIGERO, FUERTE y ESPECIAL (`Combate.validarInicio` + filtro `findAllConMovimientos()` en el controlador).
- `TURNO` y `EVENTO_COMBATE` son `@Immutable` en JPA **y** están protegidos por cuatro triggers `BEFORE UPDATE/DELETE` en MySQL. La aplicación no expone rutas de edición ni borrado del historial (RF-16).
- Los campos `vida_*` y `energia_*` de `TURNO` son el estado **al finalizar** ese turno (antes de reiniciar la ronda siguiente).
- `COMBATE.energia_final` se escribe al cerrar la ronda decisiva y es la única base para el Fatality.
- `COMBATE.estado = ANULADO` solo se alcanza desde la moderación con `motivo_anulacion` no vacío; los turnos y eventos previos se conservan.
- `AUDITORIA` no tiene FK: guarda el correo como texto para conservar la traza aunque la cuenta cambie (Ley 1581 de 2012: datos ficticios en el prototipo).
- Única fuente de esquema y semilla: `mkarena_mysql.sql`. `spring.jpa.hibernate.ddl-auto=update` solo completa lo que falte; `DatosIniciales` repara catálogos incompletos en local.

## Cardinalidades clave
Usuario 1—N Combate · Luchador 1—N Movimiento · Luchador 1—N Combate como elegido y 1—N como rival · Arena 1—N Combate · Torneo 1—N Inscripción N—1 Usuario · Torneo 0..1—N Combate · Combate 1—N Turno · Combate 1—N EventoCombate.

## Roles (5, CR-002)
ADMINISTRADOR (usuarios, activar/desactivar, auditoría) · JUGADOR (combates, historial propio) · DISENADOR (catálogo y balance) · ORGANIZADOR (torneos e inscripciones) · MODERADOR (anulaciones y suspensiones). El visitante sin sesión solo consulta catálogo, ranking y resumen.
