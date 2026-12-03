# Plan técnico 001 — MKArena

> **ID:** PLAN-MKA-001 · **Versión:** v1.0 · **Estado:** Borrador para Puerta 2
> **Deriva de:** `spec.md` v1.0 · **Fecha:** 2026-12-02 · **Aprobador:** PO
> **Regla:** no se implementa nada que no esté especificado. Todo cambio de la spec exige aprobación del PO.

## 1. Principios de diseño

1. **Se reutiliza lo que ya funciona**: motor de combate (`Combate`, `Turno`, `EventoCombate`), formatos de torneo (`FormatoTorneo`), ranking por consulta, auditoría, seguridad por rol, Flyway, Docker, CI y `DatosIniciales`.
2. **Sin capa Service**: la orquestación vive en los `@Controller` MVC; las reglas de negocio viven en entidades y validadores; las consultas en repositorios Spring Data y `EntityManager` puntual. No se crea ninguna clase `*Service` ni `@Service`.
3. **Sin REST**: solo `@Controller` + Thymeleaf, POST-Redirect-GET, formularios HTML y descarga MVC con `HttpServletResponse`. Sin `@RestController`, `@ResponseBody` como API ni Spring Data REST.
4. **PostgreSQL único**: local con Docker Compose y Render administrado. Sin H2, sin MongoDB.
5. **Esquema solo por Flyway** versionado, con `ddl-auto=validate` en local y producción.
6. **Pruebas antes del código**: cada tarea de implementación tiene una tarea de prueba previa en `tasks.md`.

## 2. Arquitectura y paquetes

```
com.mkarena
├── MkArenaApplication.java
├── config/            SecurityConfig, DatosIniciales, WebConfig (si hace falta)
├── domain/            entidades ricas + enums + excepciones
├── repo/              Spring Data JPA + proyecciones de consulta
├── web/               @Controller MVC (orquestación y transacciones)
│   ├── form/          objetos de formulario (validación de entrada, sin anotaciones REST)
│   └── view/          registros de vista (LandingStats, FilaRanking, etc.)
├── csv/               parser CSV puro (sin repositorios, sin estado)
└── web/               plantillas en src/main/resources/templates
```

- **Idioma**: se mantiene el dominio y las rutas existentes en español; las clases técnicas nuevas usan nombres en inglés (`CsvFile`, `LandingStats`, `ImportReport`) para no inventar un segundo dominio.
- **Vistas**: `templates/fragments.html` gana `footer` y un `nav` con estado de sesión; `templates/inicio.html` pasa a ser la landing y el resumen actual se mueve a `templates/arena/resumen.html`.
- **Recursos**: `static/css/mkarena.css` y SVG propios. Bootstrap 5.3.3 sigue por WebJar; **sin CDN** ni iconos de franquicias.

## 3. Transacciones y orquestación (ADR-002)

- Los métodos `POST` de los controladores se anotan `@Transactional` (igual que el código actual); los `GET` son de solo lectura y no abren transacción explícita.
- Las entidades exponen métodos que validan y mutan su propio estado (`Torneo.inscribir`, `Combate.registrarResultado`, `Luchador.actualizar`). Los controladores solo coordinan repositorios, auditoría y flash messages.
- Las violaciones de regla lanzan `AccionInvalidaException`; el controlador la captura y responde con `redirect:` + `RedirectAttributes` (PRG).
- No se usan transacciones anidadas ni `EntityManager` fuera de los controladores/repositorios existentes.

## 4. Evolución del esquema (Flyway)

Las migraciones son **aditivas** y se despliegan en el mismo commit que las entidades, porque `ddl-auto=validate` bloquea el arranque si divergen.

### V2 — Sprint 1 (landing, cupo y estilo)

```sql
ALTER TABLE luchadores ADD COLUMN estilo VARCHAR(40) NOT NULL DEFAULT 'Equilibrado';

ALTER TABLE torneos ADD COLUMN fecha_inicio DATE;
ALTER TABLE torneos ADD COLUMN arena_id BIGINT;
ALTER TABLE torneos ADD COLUMN cupo_max INT NOT NULL DEFAULT 16;
ALTER TABLE torneos ADD CONSTRAINT fk_torneo_arena FOREIGN KEY (arena_id) REFERENCES arenas(id);
ALTER TABLE torneos ADD CONSTRAINT ck_torneo_cupo CHECK (cupo_max BETWEEN 2 AND 128);
CREATE INDEX ix_torneo_estado_fecha ON torneos (estado, fecha_inicio);

-- Backfill de torneos existentes (idempotente)
UPDATE torneos SET fecha_inicio = CURRENT_DATE + 14 WHERE fecha_inicio IS NULL;
UPDATE torneos SET arena_id = (SELECT MIN(id) FROM arenas) WHERE arena_id IS NULL
  AND EXISTS (SELECT 1 FROM arenas);
```

`fecha_inicio` y `arena_id` quedan **nullable** para no romper datos existentes; la UI muestra “Por confirmar” cuando faltan y la landing solo lista torneos con fecha. `estilo` y `cupo_max` son obligatorios.

### V3 — Sprint 2 (combate oficial)

```sql
ALTER TABLE combates ADD COLUMN modo VARCHAR(20) NOT NULL DEFAULT 'SIMULADO';
ALTER TABLE combates ADD CONSTRAINT ck_comb_modo CHECK (modo IN ('SIMULADO','OFICIAL'));
ALTER TABLE combates ADD COLUMN resultado_registrado_por_id BIGINT;
ALTER TABLE combates ADD COLUMN resultado_registrado_en TIMESTAMP(6);
ALTER TABLE combates ADD CONSTRAINT fk_comb_resultado_usuario
  FOREIGN KEY (resultado_registrado_por_id) REFERENCES usuarios(id);
CREATE INDEX ix_comb_modo ON combates (modo);
```

### V4 — Sprint 3 (auditoría UTC y motivo)

```sql
ALTER TABLE auditoria ADD COLUMN motivo VARCHAR(255);
ALTER TABLE auditoria ALTER COLUMN fecha TYPE TIMESTAMPTZ USING fecha AT TIME ZONE 'UTC';
```

La entidad `Auditoria` pasa a `Instant fecha` y añade `motivo`. Las fechas se muestran en ISO-8601 (UTC).

## 5. Landing pública y `/arena` (Sprint 1)

### 5.1 Consultas

| Sección | Consulta | Repositorio |
|---|---|---|
| Cifras | `count()` de luchadores y arenas; `countByEstado(ABIERTO)`; `countByEstado(FINALIZADO)` | `LuchadorRepository`, `ArenaRepository`, `TorneoRepository`, `CombateRepository` |
| Destacados | victorias por luchador con `LEFT JOIN` y condición `(luchador elegido y ganó) OR (oponente y perdió el jugador)`; `LIMIT 4`, orden victorias ↓, nombre ↑ | `LuchadorRepository.destacados(...)` (proyección `LuchadorVictorias`) |
| Próximos torneos | `estado = ABIERTO AND fecha_inicio >= hoy`, orden fecha ↑, `LIMIT 5` | `TorneoRepository.findProximos(...)` con `@EntityGraph("arena")` |
| Top 5 | ranking general con `Pageable` de 5, orden puntos ↓ (3 por victoria), victorias ↓, nombre ↑ | `CombateRepository.rankingGeneral(e, Pageable)` |
| Últimos combates | `findTop10ByEstadoOrderByIdDesc(FINALIZADO)` (ya existe) | `CombateRepository` |

La proyección de destacados usa consulta nativa justificada por el `OR` entre dos FKs; se mide junto con el resto (NFR-MKA-012). No se carga la lista completa de combates en memoria.

### 5.2 Controlador y plantilla

- `LandingController` (`GET /`): arma `LandingStats` + listas y devuelve `inicio`.
- `ArenaController` (`GET /arena`): mueve el contenido actual de `RankingController` (ranking general + últimos 10) y devuelve `arena/resumen`.
- `RankingController` conserva `GET /ranking` como alias de `/arena` para no romper enlaces existentes.
- La landing tiene las 8 secciones en orden: hero, cifras, destacados, próximos torneos, cómo funciona, 5 tarjetas de rol, top 5 + últimos combates, CTA final + footer.
- `fragments.html`: `nav` muestra **Ingresar** (`/login`) sin sesión y **Mi panel** con sesión. Mapa: ADMINISTRADOR → `/admin/usuarios`, JUGADOR → `/combates`, DISEÑADOR → `/balance`, ORGANIZADOR → `/torneos`, MODERADOR → `/moderacion`. Se añade `footer` con enlaces a la spec y al repositorio.

## 6. Catálogo con búsqueda, filtro y paginación (Sprint 1)

- Repositorios con `Pageable`:
  - `LuchadorRepository.findByNombreContainingIgnoreCase(...)`, `findByEstiloIgnoreCaseAndNombreContainingIgnoreCase(...)`, `findEstilos()`.
  - `ArenaRepository.findByNombreContainingIgnoreCase(...)`.
  - `TorneoRepository.findByNombreContainingIgnoreCase(...)`, `findByEstadoAndNombreContainingIgnoreCase(...)`.
- Controladores `GET /luchadores`, `/arenas`, `/torneos` aceptan `q`, `estado`/`estilo`, `page` (0-based) y `size` fijo 10. La paginación conserva los filtros en los enlaces.
- Vistas: barra de búsqueda con `label` accesible, selector de filtro, tabla/tarjetas, paginación Bootstrap y estado vacío con texto amable.
- Detalle: `/luchadores/{id}`, `/torneos/{id}`; el detalle de torneo muestra fecha, arena, cupo, inscritos, cuadro y ranking.

## 7. Importación CSV por MVC (Sprint 1)

- **Parser** `com.mkarena.csv.CsvFile`: lee `InputStream` UTF-8 (tolera BOM), separador coma, comillas dobles, CRLF/LF; límite 2 MB y 500 filas; devuelve `List<List<String>>` y lanza `CsvException` con número de línea.
- **Validación**: métodos estáticos en las entidades (`Luchador.desdeCsv`, `Arena.desdeCsv`, `Torneo.desdeCsv`) devuelven el objeto o lanzan `AccionInvalidaException` con el motivo. El controlador acumula errores por línea.
- **Todo o nada**: el `POST` del controlador es `@Transactional`; si hay cualquier error, no se guarda ninguna fila y se muestra el informe.
- **Formatos**:
  - Luchadores: `nombre,estilo,vida,ataque,defensa,velocidad,ligero,fuerte,especial,descripcion` (los tres golpes con daño > 0; ESPECIAL con costo 30).
  - Arenas: `nombre,descripcion`.
  - Torneos: `nombre,descripcion,formato,fecha_inicio,arena,cupo_max`; `arena` se resuelve por nombre; formato y fecha validados.
- **Rutas**: `POST /importar/luchadores`, `/importar/arenas` (DISEÑADOR/ADMIN) y `/importar/torneos` (ORGANIZADOR/ADMIN). Formulario `multipart/form-data` con `input type="file"` y `label`.
- **Auditoría**: una fila por importación exitosa con el número de registros.
- **Plantilla** de carga integrada en cada listado (colapsable), con enlace a un CSV de ejemplo embebido como texto (sin archivos con copyright).

## 8. Semilla de demostración (Sprint 1)

`DatosIniciales` se amplía y sigue siendo idempotente por catálogo:

| Catálogo | Cantidad | Idempotencia |
|---|---|---|
| Usuarios | 16 (12 JUGADOR + 4 staff: ADMIN, DISEÑADOR, ORGANIZADOR, MODERADOR) | `existsByEmail` |
| Luchadores | 8, con `estilo` y 3 movimientos cada uno | `findByNombre` |
| Arenas | 3 | `findByNombre` |
| Torneos | 2 abiertos + 1 cerrado, con fecha, arena y cupo | `findByNombre` |
| Inscripciones | 8–12 por torneo abierto, sin duplicados | `existsByTorneoIdAndJugadorId` |
| Combates | 30 FINALIZADOS generados con el motor real y `Random(20261202)` | `combates.count() == 0` |

- Nombres, arenas, torneos y descripciones **originales** (sin franquicias). Contraseñas solo por variables `SEED_*`; por defecto `Mk2026!` únicamente en local. En Render se inyectan como `sync: false`.
- Los combates se simulan con `Combate.iniciar(...)` y `jugarTurno(Accion, rnd)` hasta `FINALIZADO`; se guardan con turnos y eventos. Se evita el Fatality automático para no inflar el historial.
- Si `APP_SEED=false` o los catálogos ya existen, no se toca la BD.

## 9. Seguridad (Sprint 1 y 2)

- Se mantiene login por formulario, BCrypt, CSRF y `@PreAuthorize`.
- Nuevas reglas en `SecurityConfig` (en este orden, antes de las reglas generales):
  - `permitAll`: `/`, `/arena`, `/ranking`, `/salud`, `/login`, `/webjars/**`, `GET /luchadores/**`, `GET /arenas`, `GET /torneos/**`.
  - `POST /importar/luchadores`, `POST /importar/arenas`: `DISENADOR` o `ADMINISTRADOR`.
  - `POST /importar/torneos`: `ORGANIZADOR` o `ADMINISTRADOR`.
  - `POST /combates/{id}/oficial`, `POST /combates/{id}/resultado-oficial`: `ORGANIZADOR`.
  - `GET /torneos/{id}/resultados.csv`: `ORGANIZADOR` o `ADMINISTRADOR`.
- Toda ruta nueva tiene prueba MockMvc de 200/403 por rol (matriz de `docs/trazabilidad.md`).
- El nav nunca muestra enlaces de paneles ajenos; se prueba con `sec:authorize`.

## 10. Combate oficial (Sprint 2, ADR-004)

- `ModoCombate { SIMULADO, OFICIAL }`; las filas existentes quedan `SIMULADO` por el `DEFAULT`.
- `Combate.programarOficial(jugador, luchador, oponente, arena, torneo, organizador)` valida torneo ABIERTO, inscripción y luchadores completos.
- `Combate.registrarResultado(int victoriasJugador, int victoriasOponente, Usuario organizador)` valida 2–1/2–0, guarda `ganadorJugador`, `modo`, `resultadoRegistradoPor`, `resultadoRegistradoEn`, evento FIN_COMBATE y auditoría. Un combate FINALIZADO no se re-registra.
- El combate simulado actual no cambia: el JUGADOR sigue eligiendo acciones; el oficial solo lo registra el ORGANIZADOR dueño del torneo (o ADMIN).
- El ranking del torneo se alimenta de `ganadorJugador` y `torneo`, sin cambios en la consulta.

## 11. Ranking, auditoría y exportación (Sprint 3)

- **Ranking** (ADR-002 implícito): 3 puntos por victoria, excluye `ANULADO`; desempate puntos ↓ → victorias ↓ → nombre ↑; filtro `torneoId` opcional. Consulta con `ORDER BY` explícito y `Pageable` para top 5.
- **Auditoría** (ADR-007): `Auditoria(usuario, accion, motivo, detalle)` con `Instant.now()`; se registra en cada cambio de estado (crear/editar/borrar, inscribir, cerrar, programar, registrar resultado, anular, suspender, importar). Vista `/auditoria` con filtros y fecha ISO-8601 UTC.
- **Exportación** (ADR-005): `GET /torneos/{id}/resultados.csv` escribe con `HttpServletResponse` (`text/csv; charset=UTF-8`, `Content-Disposition: attachment; filename="resultados-torneo-{id}.csv"`), cabecera y una fila por combate finalizado. Sin REST, sin `@ResponseBody`.
- **Rendimiento**: prueba `LandingPerformanceTest` con 1.000 combates y 20 ejecuciones; p95 < 2 s en local. Prueba de consultas p95 < 300 ms con `EntityManager`/cronómetro en el mismo test. Se documenta en `docs/04-*`/review.

## 12. Estrategia de pruebas

- **Testcontainers PostgreSQL 16** para todo lo que toque BD; nunca H2. `PostgresSmokeTest` se mantiene.
- **Dominio**: pruebas existentes de `Combate`/`Torneo` + nuevas por regla `BR-MKA-###` (cupo, duplicado, cerrado, resultado oficial, anulación, ranking).
- **Web**: `@SpringBootTest` + `MockMvc`; login real con `formLogin()` para los 5 roles y `@WithMockUser` para matrices de 403.
- **CSV**: unitarias del parser (comillas, BOM, línea inválida) + integración con `MockMultipartFile` y verificación de “todo o nada”.
- **Semilla**: test que arranca con `APP_SEED=true` dos veces y comprueba cantidades e idempotencia.
- **Rendimiento**: `@Tag("perf")` incluido en `mvn verify`; presupuesto p95 < 2 s.
- **CI**: `mvn -B verify` con servicio PostgreSQL 16; se mantiene el workflow actual.

## 13. Despliegue en Render

- Cada sprint termina en `main` con commits Conventional Commits; Render autoDeploy construye la imagen Docker.
- Verificación obligatoria por sprint: `/salud` 200, `/`, `/arena`, `/login`, login de los 5 roles y una operación de escritura del rol.
- La migración Flyway se aplica al arrancar; si falla, el deploy queda rojo y no se avanza.
- Secretos: `SEED_*` y `DB_PASSWORD` por entorno (`sync: false`); la API key de Render no se versiona.
- Riesgo operativo: el plan free duerme por inactividad (~15 min); la primera petición tarda ~1 min. No se usa para medir NFR-MKA-012.

## 14. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| `ddl-auto=validate` bloquea el arranque si la migración y la entidad divergen | Migración y entidades en el mismo commit; test de contexto con Testcontainers en CI |
| Los triggers de inmutabilidad impiden actualizar turnos/eventos | El seed solo inserta; no se editan históricos |
| Semilla de 30 combates puede tardar | `Random` fijo, 8 luchadores y 3 arenas; se mide el arranque y se registra el tiempo |
| Consulta de destacados con `OR` puede degradarse | Índices existentes + consulta nativa + medición p95 |
| Bootstrap por WebJar y CSS propio puede romper contraste | Paleta con rojo claro para texto sobre oscuro; verificación WCAG AA |
| El plan free de Render duerme | Documentado en README y en la review; health check `/salud` |

## 15. Orden de implementación y puertas

1. **Puerta 1**: `spec.md` aprobado.
2. **Puerta 2**: este `plan.md` aprobado.
3. **Puerta 3**: `tasks.md` aprobado.
4. **Sprint 1**: T101–T116; Review con el PO; no se inicia el Sprint 2 sin aprobación.
5. **Sprint 2**: T201–T210; Review.
6. **Sprint 3**: T301–T308; decisión de release del PO.

Cada puerta y cada Review se detienen a esperar aprobación explícita del PO.
