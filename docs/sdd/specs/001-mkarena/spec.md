# Spec 001 — MKArena

> **ID:** SPEC-MKA-001 · **Versión:** v1.0 · **Estado:** Borrador para Puerta 1
> **Fecha:** 2026-12-02 · **PO:** aprueba/decide · **Developers:** equipo SDD
> **Fuente de verdad del qué y el porqué.** El cómo vive en `plan.md`; el trabajo en `tasks.md`.
> Convención: `REQ-MKA-###` funcional, `NFR-MKA-###` no funcional, `BR-MKA-###` regla de negocio,
> `HU-##` historia, `AC-###.#` criterio, `T###` tarea, `PBI-##` ítem de backlog.

## 1. Propósito y alcance

MKArena es una aplicación web académica de torneos de combate 1v1 por turnos. Un visitante puede
explorar la arena sin cuenta; cinco roles autenticados gestionan el ciclo completo: catálogo,
torneos, combates, ranking, moderación y auditoría.

**Dentro del alcance:** landing pública, resumen de la arena, catálogos con búsqueda y paginación,
importación CSV, semilla de demostración, autenticación con 5 roles, CRUD con permisos, inscripciones
con cupo, combates simulados y oficiales, ranking, auditoría UTC, exportación CSV y despliegue en Render.

**Fuera del alcance:** recuperación de contraseña por correo, pagos, notificaciones, multijugador en
tiempo real, aplicación móvil, API REST/JSON, MongoDB, H2, servlets manuales y datos reales de personas.

**CR-007 (alineación documental):** `docs/01`–`docs/04` describen MySQL y contradicen la constitución y
`ADR-001`. Se alinean a PostgreSQL como única fuente de verdad. El código actual (PostgreSQL/Flyway) es
el que se mantiene; no se reescribe lo que ya funciona.

## 2. Actores y roles

| Rol | Descripción | Autoridad Spring |
|---|---|---|
| ADMINISTRADOR | Gobierna usuarios, auditoría e importación global | `ROLE_ADMINISTRADOR` |
| JUGADOR | Compite, se inscribe y consulta su historial | `ROLE_JUGADOR` |
| DISEÑADOR | Diseña luchadores, movimientos, arenas y balance | `ROLE_DISENADOR` |
| ORGANIZADOR | Crea torneos, inscribe, programa y registra resultados (árbitro de torneo) | `ROLE_ORGANIZADOR` |
| MODERADOR | Anula combates con motivo y suspende jugadores | `ROLE_MODERADOR` |
| Visitante | Sin sesión; solo lectura pública | anónimo |

`Árbitro` **no** es un rol persistido: es una capacidad de ORGANIZADOR (resultados de torneo) y
MODERADOR (anulaciones). `Visitante` tampoco es fila en `usuarios` (CR-002).

## 3. Glosario

- **Combate simulado:** el JUGADOR elige acciones y el servidor resuelve turnos (motor actual).
- **Combate oficial:** combate de torneo programado por el ORGANIZADOR; el resultado se registra con ganador y marcador.
- **Luchador destacado:** uno de los 3–4 con más victorias en combates finalizados.
- **Torneo próximo:** torneo `ABIERTO` con `fecha_inicio >= hoy`, ordenado por fecha.
- **Semilla:** datos ficticios idempotentes activados por `APP_SEED=true`.
- **Cupo:** número máximo de inscripciones de un torneo (`cupo_max`).

## 4. Requisitos funcionales

Formato EARS. La prueba y la tarea se detallan en `docs/trazabilidad.md` y `tasks.md`.

### 4.1 Sprint 1 — Ver y consultar

| ID | Requisito (EARS) | AC |
|---|---|---|
| REQ-MKA-001 | Cuando un usuario envíe correo y contraseña válidos, el sistema iniciará sesión y mostrará el menú de su rol. | AC-001.1 |
| REQ-MKA-002 | Si las credenciales son inválidas o la cuenta está inactiva, el sistema rechazará el acceso sin revelar cuál dato falló. | AC-002.1 |
| REQ-MKA-003 | Cuando el ADMINISTRADOR cree un usuario con uno de los 5 roles, el sistema lo guardará con correo único y contraseña BCrypt. | AC-003.1 |
| REQ-MKA-004 | Cuando el ADMINISTRADOR active o desactive una cuenta, el sistema permitirá o impedirá su inicio de sesión. | AC-004.1 |
| REQ-MKA-006 | Si un usuario solicita una ruta fuera de su rol o un combate ajeno, el sistema responderá 403. | AC-006.1 |
| REQ-MKA-007 | Cuando el DISEÑADOR registre un luchador con atributos > 0, el sistema lo guardará. | AC-007.1 |
| REQ-MKA-008 | Cuando el DISEÑADOR registre un movimiento LIGERO/FUERTE/ESPECIAL con daño > 0, el sistema lo asociará al luchador; ESPECIAL costará 30 de energía. | AC-008.1 |
| REQ-MKA-009 | Cuando el DISEÑADOR registre una arena, el sistema la guardará. | AC-009.1 |
| REQ-MKA-010 | El sistema mostrará a cualquier visitante el catálogo de luchadores con movimientos, arenas y torneos. | AC-010.1 |
| REQ-MKA-011 | Cuando el JUGADOR envíe luchador y arena válidos, el sistema creará un combate simulado al mejor de 3 rondas con vida completa y energía 0, si ambos luchadores tienen los tres golpes. | AC-011.1 |
| REQ-MKA-012 | Cuando el JUGADOR elija LIGERO, FUERTE, ESPECIAL o BLOQUEO, el servidor calculará el daño, la energía y guardará un turno inmutable. | AC-012.1 |
| REQ-MKA-013 | Si la acción es inválida, el sistema la rechazará con mensaje sin cambiar el estado ni crear turnos. | AC-013.1 |
| REQ-MKA-014 | Cuando la vida llegue a 0 o se agoten 12 turnos, el sistema cerrará la ronda con desempate vida → energía → velocidad; con 2 victorias cerrará el combate. | AC-014.1 |
| REQ-MKA-015 | Cuando el JUGADOR gane la ronda decisiva con energía 100, el sistema permitirá un Fatality una sola vez y lo registrará. | AC-015.1 |
| REQ-MKA-016 | El sistema guardará turnos y eventos de forma inmutable y ofrecerá solo rutas GET de consulta. | AC-016.1 |
| REQ-MKA-017 | Cuando el ORGANIZADOR cree un torneo e inscriba jugadores, el sistema lo guardará y mostrará el cuadro proyectado y su ranking. | AC-017.1 |
| REQ-MKA-019 | El sistema calculará el ranking general y por torneo con 3 puntos por victoria, excluyendo anulados. | AC-019.1 |
| REQ-MKA-020 | Cuando el MODERADOR anule un combate con motivo, el sistema lo marcará ANULADO y lo excluirá del ranking. | AC-020.1 |
| REQ-MKA-021 | Cuando el DISEÑADOR consulte balance, el sistema mostrará victorias y derrotas por luchador. | AC-021.1 |
| REQ-MKA-022 | Cuando el ADMINISTRADOR consulte la auditoría, el sistema permitirá filtrar por usuario, acción y fechas. | AC-022.1 |
| REQ-MKA-024 | El sistema mostrará a visitantes un resumen público de solo lectura con ranking y últimos combates sin datos personales sensibles. | AC-024.1 |
| REQ-MKA-025 | Cuando ocurra INICIO, cierre de ronda, cierre de combate, Fatality o anulación, el sistema registrará un evento inmutable con ronda, detalle y fecha. | AC-025.1 |
| REQ-MKA-026 | Cuando un visitante abra `/`, el sistema mostrará la landing pública con las 8 secciones en orden: hero, cifras, destacados, próximos torneos, cómo funciona, roles, top 5 + últimos combates, CTA final. | AC-026.1 |
| REQ-MKA-027 | Cuando cualquier usuario abra `/arena`, el sistema mostrará el "Resumen de la arena" (ranking y últimos combates) que antes vivía en `/`. | AC-027.1 |
| REQ-MKA-028 | Al renderizar la landing, el sistema mostrará cifras leídas de la BD: luchadores, arenas, torneos activos y combates jugados. | AC-028.1 |
| REQ-MKA-029 | Al renderizar la landing con datos, el sistema mostrará 3–4 luchadores destacados con nombre, estilo y victorias. | AC-029.1 |
| REQ-MKA-030 | Al renderizar la landing, el sistema listará hasta 5 próximos torneos con fecha, arena, cupos y estado, enlazados a su detalle. | AC-030.1 |
| REQ-MKA-031 | La landing mostrará la sección "Cómo funciona" con 3 pasos y una tarjeta por cada uno de los 5 roles con lo que puede hacer. | AC-031.1 |
| REQ-MKA-032 | La barra de navegación mostrará "Ingresar" sin sesión y "Mi panel" con sesión, apuntando al panel del rol. | AC-032.1 |
| REQ-MKA-033 | Cuando el visitante consulte luchadores, arenas o torneos, el sistema permitirá buscar por nombre, filtrar y paginar de 10 en 10. | AC-033.1 |
| REQ-MKA-034 | Cuando un usuario autorizado suba un CSV por formulario MVC, el sistema validará cada fila y aplicará todo o nada, informando errores por línea. | AC-034.1 |
| REQ-MKA-041 | Con `APP_SEED=true`, el sistema garantizará al menos 8 luchadores, 3 arenas, 2 torneos, 12 jugadores y 30 combates finalizados, de forma idempotente. | AC-041.1 |

### 4.2 Sprint 2 — Organizar y competir

| ID | Requisito (EARS) | AC |
|---|---|---|
| REQ-MKA-005 | Cuando el MODERADOR suspenda a un JUGADOR, el sistema desactivará su cuenta. | AC-005.1 |
| REQ-MKA-018 | Si un combate se asocia a un torneo, el sistema exigirá torneo ABIERTO e inscripción del jugador. | AC-018.1 |
| REQ-MKA-035 | Cuando un rol autorizado edite o elimine luchadores, movimientos, arenas, torneos o usuarios, el sistema validará permisos y reglas antes de guardar. | AC-035.1 |
| REQ-MKA-036 | Cuando un JUGADOR se inscriba o el ORGANIZADOR inscriba a otro, el sistema exigirá torneo ABIERTO, rol JUGADOR, cupo disponible y ausencia de duplicado. | AC-036.1 |
| REQ-MKA-037 | Cuando el ORGANIZADOR programe un combate oficial y registre su resultado, el sistema guardará ganador y marcador y lo reflejará en el ranking del torneo. | AC-037.1 |

### 4.3 Sprint 3 — Ranking, auditoría y liberación

| ID | Requisito (EARS) | AC |
|---|---|---|
| REQ-MKA-023 | El sistema registrará en auditoría (usuario, fecha-hora UTC, acción, motivo cuando aplique) cada operación que cambie datos. | AC-023.1 |
| REQ-MKA-038 | El sistema calculará el ranking con desempate puntos → victorias → nombre y permitirá filtrar por torneo. | AC-038.1 |
| REQ-MKA-039 | Cuando se anule o cierre un combate, el sistema exigirá y guardará el motivo con fecha-hora UTC. | AC-039.1 |
| REQ-MKA-040 | Cuando el usuario autorizado solicite la exportación, el sistema descargará un CSV de resultados por MVC, sin REST. | AC-040.1 |

## 5. Criterios de aceptación (Given/When/Then)

### 5.1 Landing y navegación

- **AC-026.1** Given un visitante sin sesión, When `GET /`, Then 200 con hero, cifras, destacados, próximos torneos, cómo funciona, 5 tarjetas de rol, top 5 + últimos combates y CTA final, en ese orden.
- **AC-026.2** Given una BD sin combates, When `GET /`, Then las secciones dinámicas muestran estados vacíos y la página responde 200.
- **AC-026.3** Given un viewport de 360 px, When se renderiza `/`, Then no hay scroll horizontal y los objetivos táctiles miden al menos 44 px.
- **AC-026.4** Given 1.000 combates, When se ejecuta `GET /` 20 veces en local, Then el p95 es menor que 2 s.
- **AC-027.1** Given cualquier usuario, When `GET /arena`, Then ve el resumen con ranking (3 pts) y últimos combates finalizados.
- **AC-028.1** Given 8 luchadores, 3 arenas, 2 torneos abiertos y 30 combates finalizados, When `GET /`, Then las cifras muestran exactamente 8, 3, 2 y 30.
- **AC-029.1** Given combates finalizados, When `GET /`, Then se muestran 3–4 luchadores ordenados por victorias con nombre, estilo y victorias.
- **AC-030.1** Given torneos abiertos con fecha futura, When `GET /`, Then se listan hasta 5 por fecha ascendente con fecha, arena, cupos y estado, con enlace a `/torneos/{id}`.
- **AC-031.1** Given la landing, When se inspecciona, Then hay 3 pasos y 5 tarjetas de rol (una por valor de `Rol`).
- **AC-032.1** Given visitante, When `GET /`, Then el nav dice "Ingresar" → `/login`. Given sesión, Then dice "Mi panel" y apunta al panel del rol.
- **AC-033.1** Given 25 luchadores, When `GET /luchadores?page=2&size=10`, Then 10 filas de la página 2, total 3 páginas y el filtro `q` se conserva.
- **AC-034.1** Given un CSV con una fila inválida, When se sube, Then no se guarda ninguna fila y se listan los errores con número de línea.
- **AC-041.1** Given una BD vacía y `APP_SEED=true`, When arranca la app, Then existen ≥8 luchadores, 3 arenas, 2 torneos, 12 jugadores y 30 combates finalizados. Given un segundo arranque, Then no se duplican.

### 5.2 Autenticación y permisos

- **AC-001.1** Given credenciales válidas, When `POST /login`, Then redirect a `/` y nav con el nombre y panel del rol.
- **AC-002.1** Given contraseña inválida o cuenta inactiva, When `POST /login`, Then redirect a `/login?error` sin iniciar sesión.
- **AC-006.1** Given JUGADOR autenticado, When `GET /admin/usuarios`, Then 403.
- **AC-006.2** Given ADMINISTRADOR autenticado, When `GET /admin/usuarios` y `GET /auditoria`, Then 200; When `GET /balance`, Then 403 salvo que también sea DISEÑADOR (un usuario tiene un solo rol).
- **AC-006.3** Given DISEÑADOR autenticado, When `POST /luchadores` con datos válidos, Then 302 y el luchador queda guardado; When `GET /admin/usuarios`, Then 403.
- **AC-006.4** Given ORGANIZADOR autenticado, When `POST /torneos` con datos válidos, Then 302 y el torneo queda guardado; When `POST /luchadores`, Then 403.
- **AC-006.5** Given MODERADOR autenticado, When `POST /moderacion/combates/{id}/anular` con motivo, Then 302 y el combate queda ANULADO; When `GET /balance`, Then 403.
- **AC-006.6** Given JUGADOR autenticado, When `GET /combates` y `GET /combates/nuevo`, Then 200; When `GET /admin/usuarios` y `GET /moderacion`, Then 403.
- **AC-032.2** Given JUGADOR, When `GET /`, Then "Mi panel" → `/combates`; Given ADMIN → `/admin/usuarios`; DISEÑADOR → `/balance`; ORGANIZADOR → `/torneos`; MODERADOR → `/moderacion`.

### 5.3 Catálogo y CSV

- **AC-010.1** Given datos, When `GET /luchadores`, `/arenas` y `/torneos`, Then 200 y listados con enlaces a detalle.
- **AC-034.2** Given un CSV válido de luchadores, When lo sube el DISEÑADOR, Then se crean los luchadores y se registra auditoría.
- **AC-034.3** Given un CSV subido por un rol no autorizado, When `POST /importar/...`, Then 403.

### 5.4 Combates (regresión)

- **AC-011.1** Given JUGADOR y 2 luchadores completos, When `POST /combates`, Then combate EN_CURSO con ronda 1, vida máxima, energía 0, evento INICIO y redirect.
- **AC-012.1** Given combate EN_CURSO, When elige FUERTE, Then daño `max(1, mov + (atk−def)/2)`, bloqueo a la mitad, +15 energía y 1 turno.
- **AC-013.1** Given energía 0, When elige ESPECIAL, Then mensaje de error, 0 turnos y estado intacto.
- **AC-014.1** Given vida rival 1, When termina el turno, Then FIN_RONDA, marcador 1-0 y ronda siguiente completa.
- **AC-015.1** Given FINALIZADO con energía 100 y ganador jugador, When Fatality, Then se registra una vez; con 99 se rechaza.
- **AC-016.1** Given un turno persistido, When se intenta editar/borrar, Then no existe ruta y la BD lo impide.
- **AC-025.1** Given cierre de combate, When se consulta el historial, Then hay eventos inmutables con ronda, detalle y fecha.

### 5.5 Torneos y ranking

- **AC-017.1** Given 4 inscritos, When se consulta el detalle, Then el cuadro respeta el formato (3/6/6 partidos según formato) y hay ranking del torneo.
- **AC-019.1** Given 2 victorias y 1 anulación, When se consulta el ranking, Then 6 puntos y el anulado no suma.
- **AC-020.1** Given combate finalizado, When el MODERADOR lo anula con motivo, Then estado ANULADO, evento ANULACION y exclusión del ranking.
- **AC-022.1** Given registros de auditoría, When se filtra por usuario/fecha, Then solo se muestran los que cumplen.

### 5.6 Sprint 2 y 3 (se detallan en su Puerta)

- **AC-036.1** Given torneo con cupo 8 y 8 inscritos, When se intenta el noveno, Then se rechaza con mensaje y sin inscripción.
- **AC-037.1** Given combate oficial programado, When el ORGANIZADOR registra 2–1, Then el combate queda FINALIZADO y suma al ranking del torneo.
- **AC-038.1** Given empate a puntos, When se ordena, Then gana quien tenga más victorias y, si persiste, orden alfabético.
- **AC-039.1** Given una anulación, When se consulta auditoría, Then la fecha está en UTC y el motivo no está vacío.
- **AC-040.1** Given resultados, When se descarga el CSV, Then `Content-Type: text/csv` y `Content-Disposition: attachment`.

## 6. Reglas de negocio

| ID | Regla |
|---|---|
| BR-MKA-001 | Un torneo no admite más inscripciones que `cupo_max`. |
| BR-MKA-002 | Un jugador no se inscribe dos veces en el mismo torneo (UNIQUE en BD + validación). |
| BR-MKA-003 | Solo se inscribe o combate en torneos `ABIERTO`. |
| BR-MKA-004 | Solo usuarios con rol JUGADOR pueden inscribirse. |
| BR-MKA-005 | Un combate FINALIZADO no se edita salvo ADMINISTRADOR, y todo cambio queda auditado. |
| BR-MKA-006 | Un ORGANIZADOR solo gestiona torneos de los que es dueño. |
| BR-MKA-007 | La anulación exige motivo no vacío y no es repetible. |
| BR-MKA-008 | Ranking: 3 puntos por victoria; se excluyen combates ANULADOS. |
| BR-MKA-009 | Desempate de ranking: puntos ↓, victorias ↓, nombre ↑. |
| BR-MKA-010 | Un combate exige dos luchadores distintos con LIGERO, FUERTE y ESPECIAL. |
| BR-MKA-011 | ESPECIAL cuesta 30; energía entre 0 y 100; 12 turnos por ronda; 2 rondas para ganar. |
| BR-MKA-012 | Turnos y eventos son inmutables (aplicación + triggers). |
| BR-MKA-013 | La semilla es idempotente por clave natural (email, nombre) y no duplica datos. |
| BR-MKA-014 | Ninguna contraseña ni secreto se versiona; solo variables de entorno. |
| BR-MKA-015 | La importación CSV es todo o nada y reporta errores por línea. |

## 7. Requisitos no funcionales

| ID | Requisito y umbral medible |
|---|---|
| NFR-MKA-001 | Java 21 + Spring Boot MVC + Thymeleaf + Bootstrap 5 (WebJar) + JPA/Hibernate + PostgreSQL 16 local (Docker) y Render. |
| NFR-MKA-002 | 0 clases `*Service`/`@Service`, 0 REST (`@RestController`/`@ResponseBody` como API), 0 MongoDB, 0 H2, 0 servlets manuales. Verificado por búsqueda y revisión. |
| NFR-MKA-003 | Esquema solo por Flyway versionado; `ddl-auto=validate` en local y prod; migración y entidades se despliegan juntas. |
| NFR-MKA-004 | CSRF activo en todo POST, BCrypt para contraseñas, sesión por formulario y 403 por rol en todas las rutas. |
| NFR-MKA-005 | Sin CDN: todo recurso (Bootstrap, CSS, iconos) servido localmente o por WebJar. |
| NFR-MKA-006 | Datos ficticios con dominio `@mk.test`; sin datos reales ni secretos en el repositorio. |
| NFR-MKA-007 | `APP_SEED` activa la semilla; `SEED_*` llegan por entorno y `render.yaml` usa `sync: false`. |
| NFR-MKA-008 | Cada push a `main` despliega en Render; `/salud` responde 200 y el login de los 5 roles funciona en la URL pública. |
| NFR-MKA-009 | `mvn verify` en verde en CI con PostgreSQL 16; sin H2. |
| NFR-MKA-010 | Responsive en 360, 768 y 1366 px sin scroll horizontal; objetivos táctiles ≥ 44 px. |
| NFR-MKA-011 | WCAG 2.1 AA: contraste ≥ 4.5:1 en texto, `label` en todo campo, navegación por teclado y Lighthouse Accessibility ≥ 95. |
| NFR-MKA-012 | Landing p95 < 2 s en local con 1.000 combates, medido en 20 ejecuciones; consultas de datos p95 < 300 ms. |
| NFR-MKA-013 | Toda sección dinámica muestra un estado vacío con texto amable cuando no hay datos. |
| NFR-MKA-014 | Navegación con "Ingresar" o "Mi panel" según sesión, sin enlaces a paneles ajenos. |
| NFR-MKA-015 | Fechas de auditoría en UTC (`Instant`/`OffsetDateTime`), mostradas en ISO-8601. |
| NFR-MKA-016 | Sin material con derechos de autor: nombres, textos, iconos e imágenes originales o genéricos. |

## 8. Matriz rol × caso de uso (resumen)

| Caso de uso | Visitante | JUGADOR | DISEÑADOR | ORGANIZADOR | MODERADOR | ADMIN |
|---|:--:|:--:|:--:|:--:|:--:|:--:|
| Landing `/`, `/arena`, catálogo, ranking | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Buscar/filtrar/paginar catálogo | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Combatir (simulado) | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ |
| Inscribirse a torneo | ❌ | ✅ | ❌ | ✅* | ❌ | ❌ |
| CRUD luchadores/movimientos/arenas | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| CRUD torneos | ❌ | ❌ | ❌ | ✅ (dueño) | ❌ | ✅ |
| Programar/registrar resultado | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| Anular combate / suspender jugador | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| Balance | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| Usuarios y auditoría | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| Importar CSV | ❌ | ❌ | ✅ catálogo | ✅ torneos | ❌ | ✅ todo |
| Exportar resultados CSV | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

\* El ORGANIZADOR inscribe jugadores; no se inscribe a sí mismo.

## 9. Supuestos y aclaraciones

- `[SUPUESTO]` "12 jugadores" = 12 cuentas con rol JUGADOR además del staff.
- `[SUPUESTO]` "30 combates" = combates FINALIZADOS generados con el motor real y `Random` fijo.
- `[SUPUESTO]` "estilo" del luchador = campo `estilo` nuevo (p. ej. "Ágil", "Fuerte", "Técnico").
- `[SUPUESTO]` Los torneos existentes se backfillean con fecha, arena y cupo en la migración V2.
- `[ACLARACIÓN]` Si el PO pide un rol ÁRBITRO separado, se evalúa reemplazar DISEÑADOR; no se implementa sin aprobación.
- `[ACLARACIÓN]` La medición p95 se hace en local con Docker PostgreSQL y datos de 1.000 combates; Render free no se usa para el umbral.

## 10. Trazabilidad

Cada `REQ-MKA-###` tiene criterio (`AC-###.#`), prueba y tarea en `docs/trazabilidad.md`.
Los artefactos Scrum viven en `scrum/`; el plan técnico en `plan.md` y el trabajo en `tasks.md`.
