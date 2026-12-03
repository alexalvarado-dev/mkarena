package com.mkarena.csv;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Parser CSV puro (REQ-MKA-034, BR-MKA-015): sin Spring, sin base de datos. */
class CsvFileTest {

    private static InputStream is(String texto) {
        return new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void leeFilasSimplesConSaltoLf() {
        List<List<String>> filas = CsvFile.leer(is("nombre,vida\nKael,100\nNyra,95\n"));

        assertEquals(3, filas.size());
        assertEquals(List.of("nombre", "vida"), filas.get(0));
        assertEquals(List.of("Kael", "100"), filas.get(1));
        assertEquals(List.of("Nyra", "95"), filas.get(2));
    }

    @Test
    void soportaCrlfYBomUtf8() {
        byte[] texto = "nombre,estilo\r\nKael,Bruiser\r\n".getBytes(StandardCharsets.UTF_8);
        byte[] conBom = new byte[texto.length + 3];
        conBom[0] = (byte) 0xEF;
        conBom[1] = (byte) 0xBB;
        conBom[2] = (byte) 0xBF;
        System.arraycopy(texto, 0, conBom, 3, texto.length);

        List<List<String>> filas = CsvFile.leer(new ByteArrayInputStream(conBom));

        assertEquals(2, filas.size());
        assertEquals("nombre", filas.get(0).get(0));
        assertEquals("Bruiser", filas.get(1).get(1));
    }

    @Test
    void respetaComasEntreComillasYComillasEscapadas() {
        List<List<String>> filas = CsvFile.leer(is("\"Vandor, Kael\",\"dice \"\"hola\"\"\",ok\n"));

        assertEquals(1, filas.size());
        assertEquals("Vandor, Kael", filas.get(0).get(0));
        assertEquals("dice \"hola\"", filas.get(0).get(1));
        assertEquals("ok", filas.get(0).get(2));
    }

    @Test
    void admiteSaltosDeLineaDentroDeComillas() {
        List<List<String>> filas = CsvFile.leer(is("\"linea uno\nlinea dos\",fin\n"));

        assertEquals(1, filas.size());
        assertEquals("linea uno\nlinea dos", filas.get(0).get(0));
        assertEquals("fin", filas.get(0).get(1));
    }

    @Test
    void ignoraLineasVaciasYMantieneNumeracionFisicaParaErrores() {
        List<List<String>> filas = CsvFile.leer(is("a,b\n\nc,d\n"));

        assertEquals(2, filas.size());
        assertEquals(List.of("c", "d"), filas.get(1));
    }

    @Test
    void quitaCabeceraSoloCuandoLaPrimeraCeldaEsNombre() {
        assertEquals(List.of(List.of("1", "2")),
                CsvFile.sinCabecera(List.of(List.of("NOMBRE", "x"), List.of("1", "2"))));
        assertEquals(List.of(List.of("id", "x")),
                CsvFile.sinCabecera(List.of(List.of("id", "x"))));
        assertTrue(CsvFile.sinCabecera(List.of()).isEmpty());
        assertTrue(CsvFile.sinCabecera(null).isEmpty());
    }

    @Test
    void rechazaArchivoVacio() {
        CsvException e = assertThrows(CsvException.class, () -> CsvFile.leer(is("")));
        assertEquals(0, e.getLinea());
        assertTrue(e.getMessage().toLowerCase().contains("vacío"));
    }

    @Test
    void rechazaComillaSinCerrarConNumeroDeLinea() {
        CsvException e = assertThrows(CsvException.class, () -> CsvFile.leer(is("a,b\n\"sin cerrar\n")));
        assertEquals(2, e.getLinea());
        assertTrue(e.getMessage().toLowerCase().contains("comillas"));
    }

    @Test
    void rechazaComillaInesperadaEnMedioDeUnCampo() {
        CsvException e = assertThrows(CsvException.class, () -> CsvFile.leer(is("a\"b,c\n")));
        assertEquals(1, e.getLinea());
    }

    @Test
    void aplicaLimiteDeFilas() {
        CsvException e = assertThrows(CsvException.class,
                () -> CsvFile.leer(is("1\n2\n3\n"), 2));
        assertEquals(3, e.getLinea());
        assertTrue(e.getMessage().contains("2 filas"));
    }

    @Test
    void rechazaArchivoMayorA2Mb() {
        byte[] grande = new byte[CsvFile.MAX_BYTES + 1];
        java.util.Arrays.fill(grande, (byte) 'a');
        CsvException e = assertThrows(CsvException.class,
                () -> CsvFile.leer(new ByteArrayInputStream(grande)));
        assertTrue(e.getMessage().contains("2 MB"));
    }

    @Test
    void rechazaEntradaNula() {
        assertThrows(CsvException.class, () -> CsvFile.leer(null));
    }
}
