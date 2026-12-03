# Matriz de trazabilidad — MKArena 001

> **Versión:** v1.0 (Puerta 3) · **Fecha:** 2026-12-02
> **Fuente:** `docs/sdd/specs/001-mkarena/spec.md` v1.0
> **Regla:** ningún requisito se considera entregado sin criterio de aceptación, prueba y tarea.
> Las pruebas se ejecutan con PostgreSQL 16 (Testcontainers o servicio CI); nunca H2.
> **Estado:** `Diseñado` = prueba planificada; `Existente` = prueba ya presente que se conserva;
> `Verde` = prueba ejecutada y aprobada en la Review.

## 1. Requisitos funcionales

| REQ | AC | Sprint | Prueba prevista | Tarea | Estado |
|---|---|---|---|---|---|
| REQ-MKA-001 | AC-001.1 | 1 | `SecurityAccessTest#loginPorRol` | T118 | Diseñado |
| REQ-MKA-002 | AC-002.1 | 1 | `SecurityAccessTest#credencialesInvalidas` | T118 | Diseñado |
| REQ-MKA-003 | AC-003.1 | 1 | `UsuarioAdminTest#crearUsuario` | T118 | Diseñado |
| REQ-MKA-004 | AC-004.1 | 1 | `UsuarioAdminTest#activarDesactivar` | T118 | Diseñado |
| REQ-MKA-005 | AC-005.1 | 2 | `ModeracionTest#suspenderJugador` | T212 | Diseñado |
| REQ-MKA-006 | AC-006.1…006.6 | 1 | `SecurityAccessTest#rutaAjena403` + `RoleMatrixTest#escenarioPorRol` | T118/T212 | Diseñado |
| REQ-MKA-007 | AC-007.1 | 1 | `CatalogoControllerTest#crearLuchador` | T110 | Diseñado |
| REQ-MKA-008 | AC-008.1 | 1 | `CatalogoControllerTest#crearMovimiento` | T110 | Diseñado |
| REQ-MKA-009 | AC-009.1 | 1 | `CatalogoControllerTest#crearArena` | T110 | Diseñado |
| REQ-MKA-010 | AC-010.1 | 1 | `CatalogoControllerTest#listadosPublicos` | T109 | Diseñado |
| REQ-MKA-011 | AC-011.1 | 1 | `CombateTest#iniciaCombate` + `CombateWebTest#iniciar` | Existente/T118 | Existente |
| REQ-MKA-012 | AC-012.1 | 1 | `CombateTest#danioYEnergia` | Existente | Existente |
| REQ-MKA-013 | AC-013.1 | 1 | `CombateTest#accionInvalida` | Existente | Existente |
| REQ-MKA-014 | AC-014.1 | 1 | `CombateTest#cierreRondaYCombate` | Existente | Existente |
| REQ-MKA-015 | AC-015.1 | 1 | `CombateTest#fatality` | Existente | Existente |
| REQ-MKA-016 | AC-016.1 | 1 | `CombateTest#historialInmutable` | Existente | Existente |
| REQ-MKA-017 | AC-017.1 | 1 | `TorneoTest#cuadroYRanking` + `TorneoWebTest#detalle` | Existente/T204 | Existente |
| REQ-MKA-018 | AC-018.1 | 2 | `TorneoRulesTest#torneoAbiertoEInscrito` | T201 | Diseñado |
| REQ-MKA-019 | AC-019.1 | 1 | `RankingTest#tresPuntosYAnulados` | T103/T301 | Diseñado |
| REQ-MKA-020 | AC-020.1 | 1 | `ModeracionTest#anularCombate` | T212 | Diseñado |
| REQ-MKA-021 | AC-021.1 | 1 | `BalanceTest#victoriasDerrotas` | T212 | Diseñado |
| REQ-MKA-022 | AC-022.1 | 1 | `AuditoriaTest#filtros` | T303 | Diseñado |
| REQ-MKA-023 | AC-023.1 | 3 | `AuditoriaTest#registraCambios` | T303 | Diseñado |
| REQ-MKA-024 | AC-024.1 | 1 | `ArenaControllerTest#resumenPublico` | T107 | Diseñado |
| REQ-MKA-025 | AC-025.1 | 1 | `CombateTest#eventos` | Existente | Existente |
| REQ-MKA-026 | AC-026.1…026.4 | 1 | `LandingControllerTest#seccionesYOrden` + `LandingPerformanceTest#p95` | T105/T121 | Diseñado |
| REQ-MKA-027 | AC-027.1 | 1 | `ArenaControllerTest#resumenEnArena` | T107 | Diseñado |
| REQ-MKA-028 | AC-028.1 | 1 | `LandingControllerTest#cifrasDesdeBd` | T105 | Diseñado |
| REQ-MKA-029 | AC-029.1 | 1 | `LandingControllerTest#destacados` | T105 | Diseñado |
| REQ-MKA-030 | AC-030.1 | 1 | `LandingControllerTest#proximosTorneosMuestranCuposDisponibles` | T105/T128 | En curso (CI) |
| REQ-MKA-031 | AC-031.1 | 1 | `LandingControllerTest#pasosYCincoRoles` | T105 | Diseñado |
| REQ-MKA-032 | AC-032.1/.2 | 1 | `LandingControllerTest#navSegunSesion` | T105/T108 | Diseñado |
| REQ-MKA-033 | AC-033.1 | 1 | `CatalogoControllerTest#paginacionUnoBasedConTresPaginasYFiltroConservado` + `ArenaDetalleTest#detalleMuestraArenaTorneosYCombates` | T109/T129/T130 | En curso (CI) |
| REQ-MKA-034 | AC-034.1/.2/.3 | 1 | `CsvImportControllerTest#todoONada` | T113 | Diseñado |
| REQ-MKA-035 | AC-035.1 | 2 | `CrudPermisosTest#editarBorrar` | T208 | Diseñado |
| REQ-MKA-036 | AC-036.1 | 2 | `TorneoWebTest#cupoYDuplicado` | T204 | Diseñado |
| REQ-MKA-037 | AC-037.1 | 2 | `CombateOficialWebTest#resultado` | T206 | Diseñado |
| REQ-MKA-038 | AC-038.1 | 3 | `RankingTest#desempatesYFiltro` | T301 | Diseñado |
| REQ-MKA-039 | AC-039.1 | 3 | `AuditoriaTest#motivoYUtc` | T303 | Diseñado |
| REQ-MKA-040 | AC-040.1 | 3 | `ExportCsvTest#descarga` | T306 | Diseñado |
| REQ-MKA-041 | AC-041.1 | 1 | `SeedDataTest#semillaCumpleLasCifrasDelCriterio` + `#semillaEsIdempotenteEnSegundoArranque` + `#semillaNoInscribeNiCombateEnTorneosCerrados` | T115/T131/T132 | En curso (CI) |

## 2. Requisitos no funcionales

| NFR | Umbral / evidencia | Prueba o comando | Tarea | Estado |
|---|---|---|---|---|
| NFR-MKA-001 | Stack Java 21/Spring MVC/Thymeleaf/Bootstrap/JPA/PostgreSQL | `pom.xml`, `Dockerfile`, `render.yaml`, `mvn verify` | — | Existente |
| NFR-MKA-002 | 0 Service, 0 REST, 0 Mongo, 0 H2, 0 servlets | `grep -R "@Service\|@RestController\|@ResponseBody\|HttpServlet" src/main/java` | T122 | Diseñado |
| NFR-MKA-003 | Flyway versionado + `ddl-auto=validate` | `mvn verify` con Testcontainers + `flyway_schema_history` | T103/T122 | Diseñado |
| NFR-MKA-004 | CSRF, BCrypt, 403 por rol | `RoleMatrixTest` + `SecurityAccessTest` | T118/T212 | Diseñado |
| NFR-MKA-005 | Sin CDN | `grep -R "cdn\|unpkg\|jsdelivr" templates static` | T120 | Diseñado |
| NFR-MKA-006 | Datos ficticios `@mk.test`, sin secretos | Revisión de `DatosIniciales` y `.gitignore` | T116 | Diseñado |
| NFR-MKA-007 | `APP_SEED` + `SEED_*` por entorno | `render.yaml` con `sync: false`; `application.properties` | T116/T124 | Diseñado |
| NFR-MKA-008 | Push a main → Render Live, `/salud` 200, login 5 roles | CI + verificación manual en URL pública | T124/T214/T312 | Diseñado |
| NFR-MKA-009 | `mvn verify` verde con PostgreSQL 16 | `.github/workflows/ci.yml` | T124/T312 | Existente |
| NFR-MKA-010 | 360/768/1366 px sin scroll horizontal; targets ≥44 px | Inspección + `LandingControllerTest#responsive` (marcado HTML) | T120 | Diseñado |
| NFR-MKA-011 | WCAG AA, contraste ≥4.5:1, labels, teclado, Lighthouse ≥95 | Lighthouse/axe + revisión de plantillas | T120 | Diseñado |
| NFR-MKA-012 | Landing p95 < 2 s con 1.000 combates; consultas p95 < 300 ms | `LandingPerformanceTest#p95DeLaLandingConMilCombatesEsMenorADosSegundos`, `QueryPerformanceTest` | T121/T133/T308 | En curso (CI) |
| NFR-MKA-013 | Estado vacío en toda sección dinámica | `LandingControllerTest#vacio` + revisión de 18 plantillas | T119 | Diseñado |
| NFR-MKA-014 | Nav “Ingresar”/“Mi panel” según sesión | `LandingControllerTest#navSegunSesion` | T105 | Diseñado |
| NFR-MKA-015 | Auditoría en UTC ISO-8601 | `AuditoriaTest#motivoYUtc` | T303 | Diseñado |
| NFR-MKA-016 | Sin material con derechos de autor | Revisión de nombres/imágenes/iconos | T116/T120 | Diseñado |

## 3. Reglas de negocio

| BR | Regla | Prueba | Tarea | Estado |
|---|---|---|---|---|
| BR-MKA-001 | Cupo máximo | `TorneoRulesTest#cupo` | T201 | Diseñado |
| BR-MKA-002 | Sin inscripción duplicada | `TorneoWebTest#duplicado` | T204 | Diseñado |
| BR-MKA-003 | Solo torneos ABIERTO | `TorneoRulesTest#cerrado` | T201 | Diseñado |
| BR-MKA-004 | Solo JUGADOR se inscribe | `TorneoRulesTest#rolJugador` | T201 | Diseñado |
| BR-MKA-005 | FINALIZADO no se edita salvo ADMIN | `CrudPermisosTest#finalizadoProtegido` | T208 | Diseñado |
| BR-MKA-006 | ORGANIZADOR solo su torneo | `CrudPermisosTest#duenioTorneo` | T208 | Diseñado |
| BR-MKA-007 | Anulación con motivo no vacío | `ModeracionTest#motivoObligatorio` | T212 | Diseñado |
| BR-MKA-008 | 3 puntos por victoria, sin anulados | `RankingTest#tresPuntosYAnulados` | T301 | Diseñado |
| BR-MKA-009 | Desempate puntos→victorias→nombre | `RankingTest#desempates` | T301 | Diseñado |
| BR-MKA-010 | Dos luchadores distintos y completos | `CombateTest#inicioInvalido` | Existente | Existente |
| BR-MKA-011 | ESPECIAL 30, energía 0–100, 12 turnos, 2 rondas | `CombateTest#reglas` | Existente | Existente |
| BR-MKA-012 | Turnos y eventos inmutables | `CombateTest#historialInmutable` + triggers | Existente | Existente |
| BR-MKA-013 | Semilla idempotente | `SeedDataTest#semillaEsIdempotenteEnSegundoArranque` | T115/T131 | En curso (CI) |
| BR-MKA-014 | Sin secretos versionados | `git grep "Mk2026"` (solo default local documentado) + `.gitignore` | T116 | Diseñado |
| BR-MKA-015 | CSV todo o nada con errores por línea | `CsvImportControllerTest#todoONada` | T113 | Diseñado |

## 4. Matriz rol × caso de uso

| Caso de uso | Visitante | JUGADOR | DISEÑADOR | ORGANIZADOR | MODERADOR | ADMIN | Prueba |
|---|:--:|:--:|:--:|:--:|:--:|:--:|---|
| Landing `/`, `/arena`, catálogo, ranking | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | `LandingControllerTest`, `ArenaControllerTest` |
| Buscar/filtrar/paginar | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | `CatalogoControllerTest` |
| Combatir (simulado) | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | `CombateWebTest` |
| Inscribirse a torneo | ❌ | ✅ | ❌ | ✅* | ❌ | ❌ | `TorneoWebTest` |
| CRUD luchadores/movimientos/arenas | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ | `CrudPermisosTest` |
| CRUD torneos | ❌ | ❌ | ❌ | ✅ (dueño) | ❌ | ✅ | `CrudPermisosTest` |
| Programar/registrar resultado | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ | `CombateOficialWebTest` |
| Anular combate / suspender jugador | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ | `ModeracionTest` |
| Balance | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ | `BalanceTest` |
| Usuarios y auditoría | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | `SecurityAccessTest`, `AuditoriaTest` |
| Importar CSV | ❌ | ❌ | ✅ catálogo | ✅ torneos | ❌ | ✅ todo | `CsvImportControllerTest` |
| Exportar resultados CSV | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ | `ExportCsvTest` |

\* El ORGANIZADOR inscribe a un JUGADOR; no se inscribe a sí mismo.

## 5. Cobertura por sprint

| Sprint | REQ cubiertos | NFR | BR | Total pruebas previstas |
|---|---:|---:|---:|---:|
| 1 | 001–004, 006–017, 019–022, 024–034, 041 | 001–016 (base) | 007, 010–015 | 17 clases / 60+ métodos |
| 2 | 005, 018, 035–037 | 004, 008 | 001–006 | 6 clases / 25+ métodos |
| 3 | 023, 038–040 | 012, 015 | 008, 009 | 4 clases / 15+ métodos |

## 6. Evidencia de cierre de cada sprint

| Evidencia | Comando / archivo |
|---|---|
| Pruebas | `mvn -B verify` (CI y local) |
| Sin capas prohibidas | `grep` de `@Service`, `@RestController`, `@ResponseBody`, `HttpServlet` |
| Esquema | `flyway_schema_history` + `V*.sql` |
| Despliegue | URL pública `/salud`, `/`, `/login`, login de 5 roles |
| SDD/Scrum | `spec.md`, `plan.md`, `tasks.md`, `scrum/sprint-N/` |
| Modelo | `docs/02-modelo-er.md` (Mermaid + diccionario + migraciones) |

La matriz se actualiza al final de cada sprint: `Diseñado` → `Verde` solo con la prueba ejecutada y
la Review aprobada por el PO.
