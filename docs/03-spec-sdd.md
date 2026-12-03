# MK Arena — Especificación SDD (fuente de verdad)

> **Documento histórico (MySQL).** Desde 2026-12-02 la fuente de verdad es
> `docs/sdd/specs/001-mkarena/spec.md` (PostgreSQL 16, ADR-001/ADR-003). Este archivo se conserva por
> trazabilidad académica; sus requisitos MySQL quedan superados por la spec vigente.

> Sprint 2 · Motor de Combate. Todo cambio de código debe estar descrito aquí primero (CR-00x) y aprobado por el PO.

## Fase 0 · Constitución (principios)
1. La especificación es la fuente de verdad; se programa solo lo especificado y aprobado.
2. **5 roles** de sistema: ADMINISTRADOR, JUGADOR, DISENADOR, ORGANIZADOR y MODERADOR. El visitante sin sesión no es rol: es acceso público de solo lectura (CR-002).
3. Java 21 + Spring MVC + Thymeleaf + Bootstrap 5, renderizado en servidor.
4. Persistencia **JPA/Hibernate sobre MySQL 8 / MariaDB 10.4+ local**. Prohibidos H2, MongoDB y PostgreSQL en la entrega (CR-004).
5. **Sin capa Service**: reglas en entidades de dominio rico (`Combate`, `Luchador`, `Movimiento`, `Torneo`), consultas en repositorios/`EntityManager` y orquestación en controladores MVC.
6. **Sin API REST**: prohibidos `@RestController`, `@ResponseBody` y respuestas JSON. Sin `HttpServlet` propios ni `web.xml` manuales.
7. El servidor calcula daño, energía, rondas y estados; el navegador solo representa y envía la acción elegida mediante formularios.
8. Patrón **POST-Redirect-GET** en toda mutación. CSRF activo. Contraseñas BCrypt. Datos ficticios conforme a la Ley 1581 de 2012.
9. Quien implementa y quien valida son personas distintas; WIP: En curso ≤ 3, En revisión ≤ 2.

## Fase 1–2 · Contexto, actores y decisiones del PO

### CR-002 (ya aplicado al plan original)
| Plan original | Alcance vigente |
|---|---|
| 8 roles | 5 roles (Auditor → ADMINISTRADOR; Analista de balance → DISENADOR; Espectador → visitante sin sesión) |
| MongoDB + Spring Data MongoDB | JPA/Hibernate + MySQL (XAMPP 3306 o Docker 3307) |
| Controlador → Servicio → Repositorio | Controlador → Repositorio/`EntityManager`; reglas en entidades |
| Recuperación de contraseña | Fuera del alcance del prototipo (no hay correo real: Ley 1581 de 2012) |

### CR-003 (Sprint 2, decisiones de precisión)
- El Fatality se registra **dos veces con fines distintos**: como `fatality=true` + evento `FATALITY` en el historial del combate, y como fila de `Auditoria`.
- Se almacena `energia_final` (energía del jugador al cerrar la ronda decisiva) para que el Fatality no dependa de un estado posterior mutable.
- `Turno` y `EventoCombate` son `@Immutable` y están protegidos además por triggers en MySQL. No hay rutas PUT/PATCH/DELETE para el historial.
- Un combate solo se inicia si **ambos** luchadores tienen los tres golpes (LIGERO, FUERTE, ESPECIAL); evita fallos del oponente del sistema.
- El desempate de ronda es: **más vida → más energía → mayor velocidad** (si todo empata, gana el jugador por criterio de velocidad `>=`).

### CR-004 (cierre del Sprint 2, decisiones de precisión)
- **MySQL es el único motor**: se retira PostgreSQL (`pom.xml`, `application.properties`, `docker-compose.yml` y `mkarena_postgres.sql`). `docker-compose.yml` usa `mysql:8.0` en el puerto 3307 para no colisionar con XAMPP.
- `mkarena_mysql.sql` es la **única fuente de esquema y semilla**: reimportable, con `CHECK`, `UNIQUE KEY`, triggers y 6 usuarios ficticios, 4 luchadores con 12 movimientos y 2 arenas.
- El rival del sistema se elige solo entre luchadores con los tres golpes (`LuchadorRepository.findAllConMovimientos()`), en refuerzo de RF-11.
- **CR-005**: se elimina Lombok. Las entidades exponen getters/setters escritos a mano y constructor sin argumentos; así el compilador JDT de STS no depende de procesamiento de anotaciones y `SecurityConfig` tipa explícitamente la lambda de `map`.

### CR-006 (torneos con formatos y codificación UTF-8)
- `Torneo` añade `formato` (`ELIMINACION_SIMPLE`, `DOBLE_ELIMINACION`, `ROUND_ROBIN`) y `descripcion`. El script SQL y `DatosIniciales` siembran 3 torneos y 6 inscripciones ficticias.
- `FormatoTorneo` (dominio, sin capa Service) genera el cuadro: eliminación simple con seeding 1 contra N y BYE si sobra uno; doble eliminación con llaves de ganadores y perdedores más gran final (y regla de `bracket reset`); round-robin con el método del círculo. El cuadro es una **proyección**; el resultado y el ranking se calculan con los combates reales del torneo.
- Fuentes: Wikipedia · *Single-elimination tournament*, *Double-elimination tournament*, *Round-robin tournament*.
- `application.properties` declara `spring.thymeleaf.encoding=UTF-8` y `server.servlet.encoding.charset=UTF-8` con `force=true`, además del `characterEncoding=UTF-8` de JDBC: evita que ñ y tildes se muestren como `?` o caracteres corruptos.
- El script SQL incluye `SET NAMES utf8mb4` y `UPDATE ... WHERE ... LIKE '%?%'` para reparar filas semilla importadas antes con la consola en cp850 (`INSERT IGNORE` no las sobrescribía).

## Fase 3 · Requisitos EARS y criterios Given/When/Then (Sprint 2)

| ID | Requisito EARS | Criterio Given/When/Then | Prueba | Tarea |
|---|---|---|---|---|
| RF-11 | Cuando un JUGADOR envíe luchador y arena válidos, el sistema creará un combate al mejor de 3 rondas contra un oponente del sistema, con vida completa y energía 0. | Given un JUGADOR autenticado con 2+ luchadores.catálogo, When envía `POST /combates`, Then existe un `Combate` EN_CURSO, ronda 1, `vida=max`, `energía=0`, evento `INICIO` y redirect a `/combates/{id}`. | `RF11_iniciaMejorDeTresConVidaLlenaYEnergiaCero`, `RF11_rechazaInicioConLuchadorSinMovimientos` + prueba manual HU-09 | T4a, T4b |
| RF-12 | Cuando el JUGADOR elija LIGERO, FUERTE, ESPECIAL o BLOQUEO, el servidor calculará el daño de ambos lados y guardará un Turno inmutable con el estado al cierre del turno. | Given un combate EN_CURSO, When elige FUERTE, Then `daño=max(1, movimiento + (ataque−defensa)/2)`, el bloqueo divide entre 2, cada luchador gana 15 energía (máx. 100) y se inserta 1 Turno. | `RF12_danioSeCalculaEnServidorYTurnoGuardaSnapshot`, `RF12_bloqueoReduceALaMitadElDanioRecibido` + HU-10 | T4c |
| RF-13 | Si la acción es inválida (energía < 30 para ESPECIAL, movimiento inexistente, turnos agotados o combate cerrado), el sistema la rechazará sin modificar el estado ni crear turnos. | Given energía 0, When elige ESPECIAL, Then `AccionInvalidaException`, mensaje flash, 0 turnos y energía 0. Given FINALIZADO, When envía turno, Then se rechaza. | `RF13_especialRechazadoConEnergiaInsuficienteSinCrearTurno`, `RF13_especialConsume30YSuma15AlCerrarTurno`, `RF14_combateFinalizadoRechazaNuevosTurnos` + HU-11 | T4c, T4d |
| RF-14 | Cuando la vida llegue a 0 o se agoten 12 turnos, el sistema cerrará la ronda (gana más vida; empate: más energía; empate: mayor velocidad); con 2 victorias cierra el combate y guarda la energía decisiva. | Given vida del rival en 1, When el turno termina, Then evento `FIN_RONDA`, marcador 1-0 y ronda siguiente con vida llena y energía 0. Given 2 victorias, When cierra, Then estado FINALIZADO y `energia_final` = energía al cierre. | `RF14_vidaCeroCierraRondaYLaSiguienteEmpiezaLlena`, `RF14_agotarTurnosCierraLaRonda`, `RF14_empateDeVidaSeDefinePorEnergiaLuegoVelocidad`, `RF14_dosVictoriasCierranElCombateYGuardanEnergiaDecisiva` + HU-12 | T4d, T4e |
| RF-15 | Cuando el jugador gane la última ronda con energía 100, el sistema permitirá un Fatality y lo anotará en el historial una sola vez. | Given FINALIZADO, ganador jugador y `energia_final=100`, When pulsa Fatality, Then `fatality=true`, evento `FATALITY`, fila de auditoría y no puede repetirse. Con 99, Then se rechaza. | `RF15_fatalitySoloConEnergiaLlenaAlCerrarUltimaRonda` + HU-12 | T4e |
| RF-16 | El sistema guardará cada turno y evento de forma inmutable y ofrecerá solo rutas GET de consulta al historial. | Given un turno persistido, When se intenta UPDATE/DELETE, Then trigger de BD y `@Immutable` lo impiden; no existe controlador para editarlo. | `RF20_anulacionRequiereMotivoYSeRegistraEnHistorial` (evento) + revisión de rutas y triggers + HU-13 | T4f |
| RF-17 (CR-006) | Cuando el ORGANIZADOR cree un torneo con un formato e inscriba jugadores, el sistema guardará el torneo y mostrará su cuadro proyectado y su ranking. | Given 4 inscritos, When consulta el detalle, Then el cuadro respeta el formato elegido; con eliminación simple hay 3 combates, con doble eliminación 6 y con round-robin 6 pares distintos. | `TorneoTest` (5 pruebas) + revisión manual HU-14 | T5 |
| RF-20 (Sprint 3, límite del Sprint 2) | Cuando el MODERADOR anule un combate con motivo, el sistema lo marcará ANULADO, dejará el turno intacto y registrará el evento `ANULACION`. | Given combate FINALIZADO, When anula con motivo no vacío, Then estado ANULADO, motivo recortado, evento y exclusión del ranking. | `RF20_anulacionRequiereMotivoYSeRegistraEnHistorial` + HU-16 | T4f |

### Reglas numéricas exactas (server-side)
- `COSTO_ESPECIAL = 30`, `ENERGIA_MAX = 100`, `GANANCIA_ENERGIA = 15` por turno y luchador, `MAX_TURNOS = 12`, `RONDAS_PARA_GANAR = 2`.
- `daño = max(1, daño_movimiento + (ataque_atacante − defensa_defensor) / 2)` (división entera de Java); `bloqueo = daño / 2` (redondeo hacia abajo).
- Orden de golpes: ataca primero quien tiene mayor velocidad; si el primer golpe lleva al rival a 0, no hay contraataque en ese turno, aunque la acción rival quede registrada con daño 0.
- El oponente del sistema elige entre BLOQUEO / LIGERO / FUERTE y solo incluye ESPECIAL si tiene energía ≥ 30 y posee el movimiento.
- `fatalityDisponible()` exige FINALIZADO + ganador jugador + `energia_final ≥ 100` + `fatality == false`.

## Aclaración definitiva: APIs funcionales NO REST aceptables

| API / mecanismo | ¿Se usa en Sprint 2? | Uso concreto |
|---|---|---|
| Endpoints MVC internos con `@Controller` | **Sí** | Todas las pantallas: `GET` → vista Thymeleaf, `POST` de formulario → `redirect:` (PRG). Es la "API funcional" del prototipo: devuelve HTML, no JSON. |
| Spring Security (filtros `/login`, `/logout`, CSRF, `@PreAuthorize`) | **Sí** | Autenticación, 403 por rol y por propiedad del combate. No es una API REST de datos. |
| Spring Data JPA (`JpaRepository`, `@EntityGraph`, JPQL) y `EntityManager` | **Sí** | Persistencia y consultas (ranking, auditoría, balance). Es la API de persistencia del framework, no una API HTTP. |
| API de transacciones `@Transactional` | **Sí** | Atomicidad de turno + auditoría y de inicio + auditoría. |
| SOAP / RPC | No | Permitidos por el enunciado, pero innecesarios: no hay integración externa. |
| `@RestController`, `@ResponseBody`, endpoints JSON, clases `HttpServlet` propias, `web.xml` | **Prohibidos** | Ninguno aparece en el código. |

> En el plan original se menciona "API REST" de forma genérica. La entrega no expone ningún endpoint JSON; el contrato funcional son formularios HTML + vistas en servidor.

## Fase 4 · Plan técnico y mapa de rutas

Spring Boot 3.5.16 (arranque) · Spring MVC · Spring Security · Spring Data JPA/Hibernate 6 · Thymeleaf + Bootstrap 5.3 (WebJar) · **MySQL 8 / MariaDB 10.4+** · getters/setters explícitos (sin Lombok) · JUnit 5.

**ADR-01** Dominio rico en lugar de Service. **ADR-02** `EntityManager` + JPQL dinámico para auditoría y consultas de balance. **ADR-03** Ranking calculado por consulta (3 pts por victoria), nunca almacenado: la anulación se refleja al instante. **ADR-04** Grafo cargado explícitamente con `@EntityGraph` y `open-in-view=false`. **ADR-05** Historial inmutable en dos niveles: `@Immutable` + triggers. **ADR-06** Los formatos de torneo viven en `FormatoTorneo` (dominio): la estructura del cuadro se calcula en servidor y nunca se inventa un resultado (CR-006).

| Ruta | Método / vista | Rol (filtro + `@PreAuthorize`) |
|---|---|---|
| `GET /combates` | `CombateController.mis` → `combates/lista` | JUGADOR |
| `GET /combates/nuevo` | `CombateController.nuevo` → `combates/nuevo` | JUGADOR |
| `POST /combates` | `CombateController.iniciar` → `redirect:/combates/{id}` | JUGADOR |
| `GET /combates/{id}` | `ver` → `combates/pantalla` (pelea + historial resumido) | JUGADOR dueño, MODERADOR, ADMIN |
| `GET /combates/{id}/resultado` | `resultado` → `combates/resultado` | JUGADOR dueño, MODERADOR, ADMIN |
| `GET /combates/{id}/historial` | `historial` → `combates/historial` (solo GET) | JUGADOR dueño, MODERADOR, ADMIN |
| `POST /combates/{id}/turnos` | `turno` → `redirect:/combates/{id}` | JUGADOR dueño |
| `POST /combates/{id}/fatality` | `fatality` → `redirect:/combates/{id}/resultado` | JUGADOR dueño |
| `GET /torneos` | `TorneoController.listar` → `torneos/lista` | Público (solo lectura) |
| `POST /torneos` | `crear` → `redirect:/torneos/{id}` | ORGANIZADOR |
| `GET /torneos/{id}` | `detalle` → `torneos/detalle` (cuadro + ranking) | Público (solo lectura) |
| `POST /torneos/{id}/inscripciones` | `inscribir` → `redirect:/torneos/{id}` | ORGANIZADOR |
| `POST /torneos/{id}/cerrar` | `cerrar` → `redirect:/torneos/{id}` | ORGANIZADOR |

El controlador comprueba además la propiedad del combate en **todos** los métodos: `accesible()` para consulta (un JUGADOR no ve combates ajenos → 403) y `propio()` para mutaciones (ni MOD ni ADMIN pueden jugar turnos ajenos).

## Fase 5 · Tareas del Sprint 2 (Scrum)

| ID | Tarea | Hace | Valida | Depende de | WIP |
|---|---|---|---|---|---|
| T4a | Actualizar SSD, ER y requisitos EARS (RF-11…RF-16) | Alexander | Jose Camilo | Puerta 1 | Hecho |
| T4b | Inicio de combate con validación de catálogo y carga local | Jose Camilo | Alexander | T4a | Hecho |
| T4c | Turnos, daño/energía/bloqueo y rechazo de inválidas | Jose Camilo | Alexander | T4b | Hecho |
| T4d | Cierre de ronda/combate y desempates | Jose Camilo | Alexander | T4c | Hecho |
| T4e | Fatality + evento en historial + auditoría | Jose Camilo | Alexander | T4d | Hecho |
| T4f | Historial inmutable, vistas y permisos por rol/método | Alexander | Jose Camilo | T4e | Hecho |
| T4g | Script MySQL, Docker, semilla y pruebas unitarias | Jose Camilo | Alexander | T4f | Hecho |
| T4h | Sprint Review con PO y decisión de entrega | Equipo | PO | T4g | Por hacer |

Estado real al cierre del Sprint: **T4a…T4g = Hecho** (cada una validada por la persona contraria a quien la implementó, según la tabla); **T4h = lista para la demo con el PO**. WIP máximo observado: En curso 3 / En revisión 2.

## Fase 6–7 · Implementación y validación

Código: `domain/Combate.java`, `domain/Turno.java`, `domain/EventoCombate.java`, `domain/TipoEvento.java`, `repo/*Repository.java`, `web/CombateController.java`, `config/SecurityConfig.java`, `config/DatosIniciales.java`, `templates/combates/*`, `mkarena_mysql.sql`, `docker-compose.yml` (MySQL), `application.properties` (MySQL).

Pruebas automáticas: `src/test/java/com/mkarena/domain/CombateTest.java` (13 pruebas del motor) y `src/test/java/com/mkarena/domain/TorneoTest.java` (5 pruebas de formato y cuadro): **18 en verde** con `mvn test`. Verificación real de BD: importación de `mkarena_mysql.sql` en MariaDB 10.4 local (6/4/12/2 filas de semilla y 4 triggers activos; tras CR-006, 3 torneos y 6 inscripciones).
Pruebas manuales: §5 de este documento y la lista de verificación de la entrega.

## Fase 8 · Evolución
CR-003 queda registrado arriba. Los torneos ya están incluidos en el alcance desde CR-006 (junto con CR-004 y CR-005); cualquier evolución posterior se registra aquí como un CR nuevo antes de programarse.
