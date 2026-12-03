# Sprint 2 · Guía de ejecución y verificación en MySQL local

> **Documento histórico (MySQL).** Desde 2026-12-02 la guía vigente usa PostgreSQL 16 local (Docker
> Compose) y Render; ver `README.md`, `docs/sdd/specs/001-mkarena/plan.md` y `ADR-001`. Este archivo se
> conserva por trazabilidad académica.

> Motor único: **MySQL 8 / MariaDB 10.4+**. Prohibidos H2, MongoDB y PostgreSQL. El historial es solo lectura (GET).

## 1. Preparar MySQL

### Opción A — XAMPP / MariaDB local (verificada en este entorno)
```powershell
# 1) Arrancar MySQL desde el panel de XAMPP (o: & C:\xampp\mysql\bin\mysqld.exe)
# 2) Cargar esquema + semilla (reimportable; no borra combates existentes)
# Importante en PowerShell 5.1: sin esto la consola reconvierte a cp850 y los acentos llegan como '?'
$OutputEncoding = New-Object System.Text.UTF8Encoding($false)
Get-Content '.\mkarena_mysql.sql' -Raw -Encoding UTF8 | & 'C:\xampp\mysql\bin\mysql.exe' -u root --default-character-set=utf8mb4
# Si la BD ya tenía filas semilla con '?', el propio script las repara con UPDATE ... LIKE '%?%'.

# 3) Comprobar semilla y triggers
& 'C:\xampp\mysql\bin\mysql.exe' -u root -e "USE mkarena;
SELECT (SELECT COUNT(*) FROM usuarios) usuarios, (SELECT COUNT(*) FROM luchadores) luchadores,
       (SELECT COUNT(*) FROM movimientos) movimientos, (SELECT COUNT(*) FROM arenas) arenas,
       (SELECT COUNT(*) FROM torneos) torneos, (SELECT COUNT(*) FROM inscripciones) inscripciones;
SHOW TRIGGERS;"
# Esperado: 6 usuarios · 4 luchadores · 12 movimientos · 2 arenas · 3 torneos · 6 inscripciones · 4 triggers.
```

### Opción B — Docker local (MySQL 8 en 3307; no choca con XAMPP en 3306)
```powershell
docker compose up -d
$OutputEncoding = New-Object System.Text.UTF8Encoding($false)
Get-Content '.\mkarena_mysql.sql' -Raw -Encoding UTF8 | docker compose exec -T db mysql -uroot -p<DB_PASSWORD> --default-character-set=utf8mb4
$env:DB_URL='jdbc:mysql://localhost:3307/mkarena?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false'
$env:DB_USER='root'
$env:DB_PASS='<DB_PASSWORD>'
```

## 2. Arrancar y probar el motor
```powershell
mvn test                 # 18/18 pruebas JUnit (13 del motor + 5 de torneos)
mvn spring-boot:run      # http://localhost:8080
```
Si el 8080 está ocupado: `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

> El proyecto no usa Lombok: las entidades tienen getters/setters explícitos. En STS importa como **Existing Maven Projects**, usa JDK 21+ y ejecuta **Maven → Update Project** + **Project → Clean**; así JDT ve las mismas clases que javac.
>
> Con MariaDB 10.4 Hibernate puede avisar `HHH000511: version 5.5.5 for MySQLDialect is no longer supported`: MariaDB reporta esa versión falsa al conector. Es solo un aviso; la app arranca y consulta sin problema. Con MySQL 8 (Docker) no aparece.

Cuentas semilla (todas con la clave `Mk2026!`, correos **ficticios** `@mk.test`, Ley 1581 de 2012):
`admin@mk.test`, `jugador@mk.test`, `jugador2@mk.test`, `disenador@mk.test`, `organizador@mk.test`, `moderador@mk.test`.

## 3. Checklist funcional (HU-09…HU-13)
| # | Paso | Resultado esperado | RF |
|---|---|---|---|
| 1 | Entrar como `jugador@mk.test` → Mis combates → Nuevo combate | Catálogo con 4 luchadores (3 golpes cada uno) y 2 arenas | RF-11 |
| 2 | Elegir luchador y arena → Pelear | `redirect:/combates/{id}`; ronda 1, vida llena, energía 0, evento `INICIO` | RF-11 |
| 3 | Golpe ligero / fuerte | Daño calculado en servidor; Turno con vida y energía posteriores | RF-12 |
| 4 | Especial con energía < 30 (botón deshabilitado; enviar POST directo) | Mensaje flash de error; sin turno nuevo; energía sin cambios | RF-13 |
| 5 | Acumular energía y usar Especial | −30 energía al atacar, +15 al cierre del turno, tope 100 | RF-13 |
| 6 | Elegir Bloqueo | Daño recibido = mitad del calculado | RF-12 |
| 7 | Llevar rival a 0 o agotar 12 turnos | Evento `FIN_RONDA`; marcador; ronda nueva con vida llena y energía 0 | RF-14 |
| 8 | Dos victorias de ronda | Estado `FINALIZADO`; `energia_final` guardada; evento `FIN_COMBATE` | RF-14 |
| 9 | Ganar con energía 100 al cierre → Ejecutar Fatality | Redirect a Resultado; badge FATALITY; evento + auditoría; segundo intento rechazado | RF-15 |
| 10 | Abrir Historial | Turnos y eventos turno por turno; sin botones de editar/borrar; solo GET | RF-16/RF-25 |
| 11 | Entrar como `jugador2@mk.test` y abrir el combate del jugador 1 | 403 (propiedad verificada en controlador y `@PreAuthorize`) | RF-06 |
| 12 | JUGADOR abre `/admin/usuarios`, `/auditoria`, `/moderacion`, `/balance` | 403 en filtro y en método | RF-06 |
| 13 | Moderador anula combate con motivo | Estado `ANULADO`; evento `ANULACION`; turnos intactos; ranking lo excluye | RF-20 (límite del Sprint 2) |
| 14 | Entrar como `organizador@mk.test` → Torneos; crear uno de cada formato e inscribir a los dos jugadores | 3 torneos semilla + los nuevos; detalle muestra cuadro, participantes y combates previstos | RF-17 (CR-006) |
| 15 | Como `jugador@mk.test` → Nuevo combate → elegir un torneo ABIERTO en el que esté inscrito | El combate queda asociado al torneo; el ranking del torneo suma 3 puntos por victoria | RF-18/RF-19 |
| 16 | Visitante sin sesión abre `/torneos/{id}` | Ve formato, cuadro y ranking; no ve formularios de inscripción ni cierre | RF-24 |

**Cómo provocar el Fatality de forma fiable:** bloquea/alarga hasta acumular 7 turnos (7×15 = 105 → tope 100) y gana la ronda decisiva con la barra llena; si una ronda termina por KO antes, la energía final será menor y el Fatality no aparecerá (comportamiento correcto).

## 4. Consultas de comprobación en MySQL
```sql
USE mkarena;
-- Historial turno por turno de un combate
SELECT ronda, numero, accion_jugador, accion_oponente, dano_al_oponente, dano_al_jugador,
       vida_jugador, vida_oponente, energia_jugador, energia_oponente
FROM turnos WHERE combate_id = 1 ORDER BY id;

-- Eventos (INICIO, FIN_RONDA, FIN_COMBATE, FATALITY, ANULACION)
SELECT tipo, ronda, detalle, fecha FROM eventos_combate WHERE combate_id = 1 ORDER BY id;

-- Estado de cierre, energía decisiva y Fatality
SELECT estado, ronda, victorias_jugador, victorias_oponente, energia_final, fatality, motivo_anulacion
FROM combates WHERE id = 1;

-- Fatality también queda en auditoría
SELECT usuario, accion, detalle, fecha FROM auditoria WHERE accion = 'FATALITY' ORDER BY id DESC;

-- La inmutabilidad debe fallar con SQLSTATE 45000
UPDATE turnos SET dano_al_oponente = 999 WHERE id = 1;
DELETE FROM turnos WHERE id = 1;
UPDATE eventos_combate SET detalle = 'editado' WHERE id = 1;
```

## 4.1 Evidencia HTTP ya ejecutada en este entorno
Con la app arrancada contra MariaDB 10.4 local y sesiones simuladas:

| Comprobación | Resultado |
|---|---|
| `POST /login` como `jugador@mk.test` | 200 → `/` (menú del rol) |
| `GET /combates/nuevo` | 200, 4 luchadores con movimientos y 2 arenas |
| `POST /combates` | 200 → `redirect:/combates/1` (PRG), ronda 1, energía 0 |
| `POST /combates/1/turnos` (`LIGERO`) | 200 → `redirect:/combates/1`; 1 turno persistido con snapshot |
| `POST /combates/1/turnos` (`ESPECIAL` con energía 15) | 200 → mensaje *«Energía insuficiente: el especial cuesta 30»*; sigue habiendo 1 turno |
| `GET /combates/1/historial` | 200 con tabla de turnos y eventos |
| `POST /combates/1/historial` | **405** (no existe ruta de mutación del historial) |
| `GET /admin/usuarios` como JUGADOR | **403** |
| `GET /combates/1` como `jugador2@mk.test` | **403** (propiedad del combate) |
| Fatality con `energia_final=100` | 200 → resultado con badge; evento `FATALITY` + fila de auditoría; segundo intento rechazado |
| `UPDATE`/`DELETE` sobre `turnos` desde mysql | `ERROR 1644 (45000)`: los triggers bloquean la mutación |

## 5. Definition of Done — evidencia del Sprint 2
- [x] Spec/ER/EARS actualizados **antes** del código (CR-002, CR-003, CR-004, CR-005 y CR-006 registrados).
- [x] 18 pruebas JUnit en verde (`mvn test` → `Tests run: 18, Failures: 0, Errors: 0`): 13 del motor y 5 de torneos.
- [x] Sin `Service`, sin `@RestController`/`@ResponseBody`, sin `HttpServlet`, sin `web.xml`, sin H2/MongoDB/PostgreSQL.
- [x] 5 roles aplicados en `SecurityConfig` y en `@PreAuthorize` de los controladores; visitante = solo lectura.
- [x] Persistencia real: script importado en MariaDB 10.4 local; 6/4/12/2/3/6 filas de semilla (usuarios/luchadores/movimientos/arenas/torneos/inscripciones) y 4 triggers verificados.
- [x] UTF-8 forzado en JDBC, Thymeleaf y respuestas HTTP: ñ y tildes se muestran correctamente (CR-006).
- [x] Torneos con los tres formatos documentados y cuadro calculado en servidor, sin inventar resultados (CR-006).
- [x] PRG en toda mutación (`redirect:/...`), CSRF activo en los formularios Thymeleaf.
- [x] Fatality en historial + auditoría, condicionado a `energia_final=100`, no repetible.
- [x] Historial inmutable por `@Immutable` y triggers; solo rutas GET.
- [x] Cada tarjeta T4a…T4g validada por persona distinta; WIP En curso ≤ 3 / En revisión ≤ 2.
- [ ] T4h: Sprint Review con el PO (demo preparada; decisión de entrega pendiente).
