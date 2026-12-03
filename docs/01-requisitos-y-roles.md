# MK Arena — Requisitos (EARS), roles y Scrum
Proyecto académico UTS · Docente/PO: Julián Barney Jaimes Rincón · Equipo: Alexander Alvarado H., Jose Camilo Torra N.

> **Documento histórico (MySQL).** Desde 2026-12-02 la fuente de verdad es `docs/sdd/specs/001-mkarena/spec.md`
> y la constitución `docs/sdd/constitution.md`: PostgreSQL 16 es el único motor (ADR-001/ADR-003).
> Este archivo se conserva por trazabilidad académica; no introduce requisitos vigentes.

## 1. Cambios respecto al Plan de Trabajo original
| Antes (Word) | Alcance vigente (CR-002 + CR-004) | Motivo |
|---|---|---|
| 8 roles | **5 roles** (ver §2) | Restricción del docente |
| MongoDB + Spring Data MongoDB | **MySQL 8 / MariaDB 10.4+ local + JPA/Hibernate** | Prohibidos MongoDB y H2; MySQL es el único motor del Sprint 2 |
| PostgreSQL (opción del Sprint 1) | **Retirado**: `docker-compose.yml`, `application.properties` y carpeta de dependencias son solo MySQL | Una sola fuente de verdad (`mkarena_mysql.sql`) |
| Capa controlador→servicio→repositorio | **Controlador→Repositorio / EntityManager**; reglas en las **entidades** (dominio rico) | Sin capa Service |
| Sin REST | Solo `@Controller` + Thymeleaf + formularios POST-Redirect-GET | No se acepta REST |
| Sin servlets propios | DispatcherServlet interno de Spring MVC | Restricción |
| Getters/setters explícitos (sin Lombok) | Métodos escritos en las 10 entidades + constructor sin argumentos para JPA | Compila igual en javac 21+, Maven y el compilador JDT de Eclipse/STS |

## 2. Los 5 roles
| Rol | Absorbe | Puede hacer |
|---|---|---|
| ADMINISTRADOR | Auditor | Crear usuarios, activar/desactivar cuentas, consultar y filtrar auditoría |
| JUGADOR | — | Elegir luchador/arena, jugar combates, ver su historial, Fatality |
| DISENADOR | Analista de balance | CRUD de luchadores, movimientos y arenas; estadísticas de balance (lectura) |
| ORGANIZADOR | — | Crear torneos, inscribir jugadores, cerrar torneo |
| MODERADOR | — | Anular combates con motivo, suspender cuentas de jugadores |

El **Espectador** deja de ser rol: es el **visitante sin sesión** (solo lectura: ranking, catálogo, combates finalizados).

## 3. Requisitos funcionales (EARS)
| ID | Requisito | HU |
|---|---|---|
| RF-01 | Cuando un usuario envíe correo y contraseña válidos, el sistema iniciará sesión y mostrará el menú de su rol. | HU-01 |
| RF-02 | Si las credenciales son inválidas o la cuenta está inactiva, el sistema rechazará el acceso. | HU-01 |
| RF-03 | Cuando el ADMINISTRADOR cree un usuario con uno de los 5 roles, el sistema lo guardará con correo único y contraseña cifrada (BCrypt). | HU-03 |
| RF-04 | Cuando el ADMINISTRADOR active/desactive una cuenta, el sistema impedirá o permitirá su inicio de sesión. | HU-03 |
| RF-05 | Cuando el MODERADOR suspenda a un JUGADOR, el sistema desactivará su cuenta. | HU-16 |
| RF-06 | Si un usuario solicita una ruta fuera de su rol o un combate ajeno, el sistema responderá 403. | HU-04 |
| RF-07 | Cuando el DISENADOR registre un luchador (nombre, vida, ataque, defensa, velocidad > 0), el sistema lo guardará. | HU-05 |
| RF-08 | Cuando el DISENADOR registre un movimiento (LIGERO/FUERTE/ESPECIAL, daño > 0), el sistema lo asociará al luchador; el ESPECIAL costará siempre 30 de energía. | HU-06 |
| RF-09 | Cuando el DISENADOR registre una arena, el sistema la guardará. | HU-07 |
| RF-10 | El sistema mostrará a cualquier visitante el catálogo de luchadores (con movimientos) y arenas. | HU-08 |
| RF-11 | Cuando el JUGADOR envíe un luchador y una arena válidos, el sistema creará un combate al mejor de 3 rondas contra un oponente del sistema, con vida completa y energía 0, siempre que ambos luchadores tengan los tres golpes. | HU-09 |
| RF-12 | Cuando el JUGADOR elija LIGERO, FUERTE, ESPECIAL o BLOQUEO, el servidor calculará el daño de ambos lados (`max(1, movimiento + (ataque−defensa)/2)`; bloqueo = mitad), sumará 15 de energía por luchador (máx. 100) y registrará un turno con el estado al cierre del turno. | HU-10 |
| RF-13 | Si la acción es inválida (energía < 30 para ESPECIAL, movimiento inexistente, turnos agotados o combate cerrado), el sistema la rechazará con mensaje y sin cambiar el estado ni crear turnos. | HU-11 |
| RF-14 | Cuando la vida de un luchador llegue a 0 o se agoten 12 turnos, el sistema cerrará la ronda (gana más vida; empate: más energía; empate: mayor velocidad); la siguiente ronda inicia con vida completa y energía 0; con 2 victorias el combate queda FINALIZADO y guarda la energía de la ronda decisiva. | HU-12 |
| RF-15 | Cuando el JUGADOR gane la última ronda con energía 100, el sistema permitirá un Fatality una sola vez y lo anotará en el historial del combate y en la auditoría. | HU-12 |
| RF-16 | El sistema guardará cada turno y cada evento de forma inmutable y ofrecerá solo rutas GET de consulta al historial, sin editar ni borrar. | HU-13 |
| RF-25 | Cuando ocurra INICIO, cierre de ronda, cierre de combate, Fatality o anulación, el sistema registrará un evento inmutable en el historial del combate con ronda, detalle y fecha. | HU-12/HU-13 |
| RF-17 | Cuando el ORGANIZADOR cree un torneo (con formato de eliminación simple, doble eliminación o todos contra todos) e inscriba jugadores, el sistema lo guardará (inscripción única por jugador) y mostrará el cuadro proyectado y el ranking. | HU-14 |
| RF-18 | Si un combate se asocia a un torneo, el sistema exigirá torneo ABIERTO e inscripción del jugador (CR-001). | HU-14 |
| RF-19 | El sistema calculará el ranking general y por torneo: 3 puntos por victoria, excluyendo anulados. | HU-15 |
| RF-20 | Cuando el MODERADOR anule un combate con motivo, el sistema lo marcará ANULADO y el ranking lo excluirá. | HU-16 |
| RF-21 | Cuando el DISENADOR consulte balance, el sistema mostrará victorias y derrotas por luchador (solo lectura). | HU-17 |
| RF-22 | Cuando el ADMINISTRADOR consulte la auditoría, el sistema permitirá filtrar por usuario, acción y fechas. | HU-18 |
| RF-23 | El sistema registrará en auditoría (usuario, fecha, acción) cada operación que cambie datos. | HU-18 |
| RF-24 | El sistema mostrará a visitantes sin sesión un resumen de solo lectura (ranking y combates finalizados sin datos personales). | HU-19 |

## 4. Requisitos no funcionales
- **RNF-01** Java 21 (compilación verificada también con JDK 24/27), Spring MVC, Thymeleaf, Bootstrap 5 (WebJar), JPA/Hibernate, **MySQL 8 / MariaDB 10.4+**. Prohibidos H2, MongoDB y PostgreSQL en la entrega.
- **RNF-02** Sin capa Service; sin REST (`@RestController`/`@ResponseBody` prohibidos); sin `HttpServlet` propios; sin `web.xml` manual.
- **RNF-03** Ejecución local con `docker compose up -d` (MySQL en 3307) o XAMPP (3306) y `mvn spring-boot:run`; semilla cargada por `mkarena_mysql.sql` y reforzada por `DatosIniciales`.
- **RNF-04** CSRF activo en todo POST; contraseñas con BCrypt; datos personales ficticios según la Ley 1581 de 2012 (dominio `@mk.test`).

## 5. Scrum
Product Owner: docente · Scrum Master + Dev: Alexander · Dev: Jose Camilo. Sprint de ajuste (prototipo funcional):
| Tarea | Hace | Valida |
|---|---|---|
| T1 Migrar modelo a JPA + MySQL | Jose Camilo | Alexander |
| T2 Seguridad con 5 roles | Jose Camilo | Alexander |
| T3 Catálogo (luchadores, movimientos, arenas) | Alexander | Jose Camilo |
| T4 Motor de combate en entidad `Combate` | Jose Camilo | Alexander |
| T5 Torneos, ranking, moderación | Alexander | Jose Camilo |
| T6 Balance, auditoría, resumen público | Alexander | Jose Camilo |
| T7 Revisión con PO y decisión de release | Equipo | PO |

### Sprint 2 · Motor de Combate (detalle, ver SSD §Fase 5)
| Tarea | Hace | Valida | Criterio verificable |
|---|---|---|---|
| T4a Spec/ER/EARS del motor | Alexander | Jose Camilo | RF-11…RF-16 + RF-25 con Given/When/Then aprobados |
| T4b Inicio validado de combate | Jose Camilo | Alexander | Sin movimientos completos o sin 2 luchadores se rechaza; PRG funciona |
| T4c Turnos y reglas en entidad | Jose Camilo | Alexander | Daño, bloqueo, energía y rechazos sin capa Service |
| T4d Cierre de ronda y combate | Jose Camilo | Alexander | Vida 0 / 12 turnos / desempates / mejor de 3 |
| T4e Fatality con evento | Jose Camilo | Alexander | Solo con `energia_final=100`, no repetible, queda en historial |
| T4f Historial inmutable y permisos | Alexander | Jose Camilo | Solo GET; 403 a dueño incorrecto; triggers y `@Immutable` |
| T4g SQL local, semilla y pruebas | Jose Camilo | Alexander | `mkarena_mysql.sql`, Docker MySQL, 13 pruebas JUnit |
| T4h Review del Sprint 2 | Equipo | PO | Demostración HU-09…HU-13 y decisión de continuar |

Límites WIP: En curso ≤ 3 tarjetas, En revisión ≤ 2. Ninguna tarjeta es validada por quien la implementa.

## 6. Decisiones de cambio registradas
- **CR-002**: 8 → 5 roles; MongoDB → JPA; se elimina recuperación de contraseña (sin correos reales).
- **CR-003** (Sprint 2): Fatality se registra en historial **y** auditoría; `energia_final` es snapshot; historial inmutable en dos niveles; desempate vida → energía → velocidad; rival requiere 3 golpes.
- **CR-004** (cierre del Sprint 2): **MySQL único** (se retira PostgreSQL y su script), `docker-compose.yml` pasa a `mysql:8.0` en 3307, semilla incluida en `mkarena_mysql.sql`.
- **CR-005** (corrección de compilación en STS): se retira Lombok; getters/setters y constructores JPA son explícitos, `SecurityConfig` tipa la lambda `map((Usuario u) → …)` y el parent pasa a Spring Boot 3.5.16.
- **CR-006** (torneos y codificación): `Torneo` incorpora `formato` y `descripción`; se generan cuadros de eliminación simple, doble eliminación y round-robin en el dominio, con semilla de 3 torneos y 6 inscripciones. UTF-8 se fuerza en MySQL/Thymeleaf/HTTP para ñ y tildes.
