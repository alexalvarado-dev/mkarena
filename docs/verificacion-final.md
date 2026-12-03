# Verificación final — MKArena

> **Uso:** se actualiza al cierre de cada sprint y en la release. Una fila solo pasa a **Cumple** con
> evidencia verificable (archivo, comando o URL). El PO firma al final.

## 1. Tabla de cumplimiento

| # | Criterio | Cumple | Evidencia (archivo o comando) |
|---|---|---|---|
| 1 | La landing cubre las 8 secciones y es responsive (360/768/1366 px) | Pendiente | `templates/inicio.html`; `LandingControllerTest`; inspección visual |
| 2 | Las cifras de la landing salen de la BD | Pendiente | `LandingController` + `CombateRepository`/`TorneoRepository`; `AC-028.1` |
| 3 | Existen los 5 roles, con permisos probados (un GWT por rol) | Pendiente | `SecurityConfig`; `AC-006.1…006.6`; `RoleMatrixTest` |
| 4 | Se pueden cargar (CSV y semilla) y consultar datos en local y Render | Pendiente | `/importar/*`, `DatosIniciales`; `CsvImportControllerTest`, `SeedDataTest`; URL pública |
| 5 | Cada requisito tiene criterio, prueba y tarea; matriz al día | Pendiente | `spec.md`, `tasks.md`, `docs/trazabilidad.md` |
| 6 | No hay Service, REST, MongoDB, H2 ni servlets manuales | Pendiente | `grep -R "@Service\|@RestController\|@ResponseBody\|HttpServlet\|Mongo\|H2" src/main/java pom.xml` |
| 7 | `mvn verify` en verde y Render en estado Live | Pendiente | CI `.github/workflows/ci.yml`; `/salud` 200 |
| 8 | Estados vacíos, WCAG AA y p95 < 2 s con 1.000 combates | Pendiente | `LandingPerformanceTest`; Lighthouse/axe; revisión de plantillas |

## 2. Comandos de verificación

```powershell
# Prohibiciones
git grep -n "@Service\|@RestController\|@ResponseBody\|HttpServlet" -- "*.java"
git grep -n "mongo\|Mongo\|h2\|H2" -- "pom.xml" "src/main/resources"

# Pruebas y build
mvn -B verify

# Esquema aplicado en Render (con la API/psql del servicio)
# select version, description, success from flyway_schema_history order by installed_rank;

# Salud pública
Invoke-WebRequest https://mkarena.onrender.com/salud -UseBasicParsing | Select-Object StatusCode
```

## 3. Pendientes que solo puede hacer el PO

| ID | Pendiente | Por qué |
|---|---|---|
| PO-01 | Aprobar las Puertas 1, 2 y 3 | Autorización de alcance, plan y tareas |
| PO-02 | Confirmar las contraseñas demo en Render (`SEED_*`) | Secretos; no se versionan |
| PO-03 | Aprobar cada Review de sprint | Puerta de salida del sprint |
| PO-04 | Adjuntar capturas de pantalla para el acta | Evidencia de la Review |
| PO-05 | Rotar la API key de Render usada en el desarrollo | Seguridad |
| PO-06 | Decidir la release final | Cierre del proyecto |
| PO-07 | Renovar o migrar la BD free antes del 2027-01-02 | Evitar pérdida del servicio |

## 4. Limitaciones conocidas

- El plan free de Render duerme tras ~15 min de inactividad; la primera petición puede tardar ~1 min.
- La base free de Render vence el 2027-01-02.
- La medición de rendimiento (p95) se hace en local con PostgreSQL 16 y 1.000 combates; Render free no
  se usa para el umbral.
- `docs/01`–`docs/04` son históricos (MySQL) y quedan superados por `spec.md` y `plan.md`.
