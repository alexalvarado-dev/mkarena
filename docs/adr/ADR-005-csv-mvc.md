# ADR-005 — Importación y exportación CSV por Spring MVC, sin REST

- **Estado:** Aceptado (sujeto a aprobación del PO en Puerta 2)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers)
- **IDs relacionados:** PRO-MKA-002, REQ-MKA-034, REQ-MKA-040, BR-MKA-015

## Contexto

El curso exige carga local por CSV subida mediante un formulario MVC y descarga de resultados por
Spring MVC, sin API REST. El proyecto no tiene aún ningún `MultipartFile` ni descarga de archivos.

## Decisión

### Importación

1. `POST /importar/luchadores`, `/importar/arenas` y `/importar/torneos` reciben
   `multipart/form-data` con un `MultipartFile`, desde un formulario Thymeleaf.
2. El parser `com.mkarena.csv.CsvFile` es una utilidad pura: lee UTF-8 con BOM, comillas dobles,
   CRLF/LF, límite de 2 MB y 500 filas; lanza `CsvException` con el número de línea.
3. La validación de cada fila usa métodos estáticos de la entidad (`Luchador.desdeCsv`,
   `Arena.desdeCsv`, `Torneo.desdeCsv`); no hay capa Service.
4. El controlador hace dos pasadas: valida todas las filas y, solo si no hay errores, persiste con
   `@Transactional` (todo o nada). El informe muestra errores por línea.
5. Se registra una fila de auditoría con el total importado.

### Exportación

1. `GET /torneos/{id}/resultados.csv` escribe directamente en `HttpServletResponse`:
   `Content-Type: text/csv; charset=UTF-8` y `Content-Disposition: attachment; filename=...`.
2. No se usa `@ResponseBody`, `ResponseEntity` como API ni Spring Data REST.
3. El CSV incluye cabecera y una fila por combate finalizado (jugador, luchador, rival, marcador,
   ganador, fecha).

## Alternativas consideradas

- **Subir CSV por consola/SQL**: no cumple “carga por formulario MVC”; descartado.
- **`@ResponseBody` con `byte[]`**: se acerca a REST y está prohibido; descartado.
- **Librería CSV externa (OpenCSV/Commons CSV)**: añade dependencia no pedida; un parser pequeño y
  probado cubre el formato acordado. [SUPUESTO] El CSV no contiene comas dentro de campos sin comillas.
- **Guardar filas válidas y omitir inválidas**: contradice “todo o nada”; descartado.

## Consecuencias

### Positivas
- Cumple la restricción de interfaz MVC.
- Los errores son accionables (número de línea + motivo).
- La exportación no expone JSON ni endpoints REST.

### Negativas / riesgos
- El parser propio debe cubrir comillas y saltos; se prueba con casos límite.
- Archivos grandes se rechazan por límite, evitando bloquear el hilo de la petición.

## Verificación

- `CsvFileTest` y `CsvImportControllerTest` cubren éxito, error por línea, todo o nada y 403.
- `ExportCsvTest` verifica cabeceras HTTP y contenido.
- `grep -R "@ResponseBody\|@RestController" src/main/java` sin resultados.
