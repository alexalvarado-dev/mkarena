package com.mkarena.csv;

/** Error de lectura CSV con el número de línea física para informar al usuario. */
public class CsvException extends RuntimeException {
    private final int linea;

    public CsvException(String mensaje, int linea) {
        super(mensaje);
        this.linea = linea;
    }

    public int getLinea() { return linea; }
}
