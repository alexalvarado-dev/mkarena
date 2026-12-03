package com.mkarena.csv;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser CSV puro (sin Spring): UTF-8 con BOM opcional, comas, comillas dobles escapadas
 * con {@code ""}, finales CRLF/LF y comillas que pueden contener saltos de línea.
 *
 * <p>Límites de seguridad: 2 MB y 500 filas. No depende de librerías externas ni de la base de datos.</p>
 */
public final class CsvFile {
    public static final int MAX_BYTES = 2 * 1024 * 1024;
    public static final int MAX_FILAS = 500;

    private CsvFile() { }

    public static List<List<String>> leer(InputStream entrada) {
        return leer(entrada, MAX_FILAS);
    }

    public static List<List<String>> leer(InputStream entrada, int maxFilas) {
        if (entrada == null) throw new CsvException("El archivo está vacío.", 0);
        if (maxFilas < 1) throw new IllegalArgumentException("maxFilas debe ser mayor que 0.");

        byte[] bytes;
        try {
            bytes = entrada.readAllBytes();
        } catch (IOException e) {
            throw new CsvException("No se pudo leer el archivo.", 0);
        }
        if (bytes.length == 0) throw new CsvException("El archivo está vacío.", 0);
        if (bytes.length > MAX_BYTES) throw new CsvException("El archivo supera el máximo de 2 MB.", 0);

        int inicio = 0;
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF) {
            inicio = 3;
        }
        String texto = new String(bytes, inicio, bytes.length - inicio, StandardCharsets.UTF_8);
        return parsear(texto, maxFilas);
    }

    /** Quita la cabecera cuando la primera celda es "nombre" (sin distinguir mayúsculas). */
    public static List<List<String>> sinCabecera(List<List<String>> filas) {
        if (filas == null || filas.isEmpty()) return new ArrayList<>();
        List<String> primera = filas.get(0);
        if (!primera.isEmpty() && "nombre".equalsIgnoreCase(primera.get(0).trim())) {
            return new ArrayList<>(filas.subList(1, filas.size()));
        }
        return new ArrayList<>(filas);
    }

    private static List<List<String>> parsear(String texto, int maxFilas) {
        List<List<String>> filas = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean enComillas = false;
        int linea = 1;
        int lineaComilla = 1;

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (enComillas) {
                if (c == '"') {
                    if (i + 1 < texto.length() && texto.charAt(i + 1) == '"') {
                        campo.append('"');
                        i++;
                    } else {
                        enComillas = false;
                    }
                } else {
                    campo.append(c);
                    if (c == '\n') linea++;
                }
            } else if (c == '"') {
                if (campo.length() > 0) {
                    throw new CsvException("Comilla inesperada en la línea " + linea + ".", linea);
                }
                enComillas = true;
                lineaComilla = linea;
            } else if (c == ',') {
                fila.add(campo.toString());
                campo.setLength(0);
            } else if (c == '\r' || c == '\n') {
                if (c == '\r' && i + 1 < texto.length() && texto.charAt(i + 1) == '\n') i++;
                fila.add(campo.toString());
                campo.setLength(0);
                if (!(fila.size() == 1 && fila.get(0).isBlank())) {
                    if (filas.size() >= maxFilas) {
                        throw new CsvException("El archivo supera el máximo de " + maxFilas + " filas.", linea);
                    }
                    filas.add(new ArrayList<>(fila));
                }
                fila.clear();
                linea++;
            } else {
                campo.append(c);
            }
        }

        if (enComillas) throw new CsvException("Comillas sin cerrar en la línea " + lineaComilla + ".", lineaComilla);
        if (campo.length() > 0 || !fila.isEmpty()) {
            fila.add(campo.toString());
            if (!(fila.size() == 1 && fila.get(0).isBlank())) {
                if (filas.size() >= maxFilas) {
                    throw new CsvException("El archivo supera el máximo de " + maxFilas + " filas.", linea);
                }
                filas.add(new ArrayList<>(fila));
            }
        }
        if (filas.isEmpty()) throw new CsvException("El archivo no contiene filas.", 1);
        return filas;
    }
}
