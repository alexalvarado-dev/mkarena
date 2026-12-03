package com.mkarena.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Validadores de entidad usados por la importación CSV (REQ-MKA-034, ADR-005). */
class CsvEntidadesTest {

    private static final Usuario ORG = new Usuario("Organizador", "organizador@mk.test", "hash", Rol.ORGANIZADOR);
    private static final Arena ARENA = new Arena("Coliseo Umbra", "Piedra negra");

    @Test
    void luchadorDesdeCsvCreaTresMovimientos() {
        Luchador l = Luchador.desdeCsv(List.of(
                "Kael Vandor", "Bruiser", "110", "13", "8", "7", "9", "17", "28", "Forjado entre ceniza"));

        assertAll(
                () -> assertEquals("Kael Vandor", l.getNombre()),
                () -> assertEquals("Bruiser", l.getEstilo()),
                () -> assertEquals(110, l.getVida()),
                () -> assertEquals(13, l.getAtaque()),
                () -> assertEquals(8, l.getDefensa()),
                () -> assertEquals(7, l.getVelocidad()),
                () -> assertEquals(3, l.getMovimientos().size()),
                () -> assertEquals(9, l.movimiento(Accion.LIGERO).orElseThrow().getDano()),
                () -> assertEquals(17, l.movimiento(Accion.FUERTE).orElseThrow().getDano()),
                () -> assertEquals(28, l.movimiento(Accion.ESPECIAL).orElseThrow().getDano()));
    }

    @Test
    void luchadorDesdeCsvUsaEquilibradoSiElEstiloVieneVacio() {
        Luchador l = Luchador.desdeCsv(List.of("Sin Estilo", "", "100", "10", "10", "10", "8", "15", "25"));

        assertEquals("Equilibrado", l.getEstilo());
        assertEquals("", l.getDescripcion());
    }

    @Test
    void luchadorDesdeCsvRechazaColumnasFaltantes() {
        assertThrows(AccionInvalidaException.class, () -> Luchador.desdeCsv(List.of("A", "B", "1", "2")));
        assertThrows(AccionInvalidaException.class, () -> Luchador.desdeCsv(null));
    }

    @Test
    void luchadorDesdeCsvRechazaNombreVacioYNumerosInvalidos() {
        assertThrows(AccionInvalidaException.class,
                () -> Luchador.desdeCsv(List.of(" ", "Bruiser", "100", "10", "10", "10", "8", "15", "25")));
        assertThrows(AccionInvalidaException.class,
                () -> Luchador.desdeCsv(List.of("Kael", "Bruiser", "mucho", "10", "10", "10", "8", "15", "25")));
    }

    @Test
    void luchadorDesdeCsvRechazaDanosNoPositivos() {
        assertThrows(AccionInvalidaException.class,
                () -> Luchador.desdeCsv(List.of("Kael", "Bruiser", "100", "10", "10", "10", "0", "15", "25")));
    }

    @Test
    void estiloNoPuedeSuperar40Caracteres() {
        String largo = "x".repeat(41);
        assertThrows(AccionInvalidaException.class,
                () -> new Luchador("Kael", largo, 100, 10, 10, 10, "desc"));
    }

    @Test
    void arenaDesdeCsvValidaNombreYRecortaDescripcion() {
        Arena a = Arena.desdeCsv(List.of("  Foso de Cristal  ", "  Plataforma  "));

        assertEquals("Foso de Cristal", a.getNombre());
        assertEquals("Plataforma", a.getDescripcion());
        assertThrows(AccionInvalidaException.class, () -> Arena.desdeCsv(List.of("  ")));
        assertThrows(AccionInvalidaException.class, () -> Arena.desdeCsv(List.of()));
    }

    @Test
    void torneoDesdeCsvComponeFechaArenaYFormato() {
        Torneo t = Torneo.desdeCsv(List.of(
                "Copa Ascenso", "Round-robin", "round_robin", "2027-01-15", "Coliseo Umbra", "16"), ARENA, ORG);

        assertAll(
                () -> assertEquals("Copa Ascenso", t.getNombre()),
                () -> assertEquals(FormatoTorneo.ROUND_ROBIN, t.getFormato()),
                () -> assertEquals(LocalDate.of(2027, 1, 15), t.getFechaInicio()),
                () -> assertEquals(ARENA, t.getArena()),
                () -> assertEquals(16, t.getCupoMax()),
                () -> assertEquals(ORG, t.getOrganizador()),
                () -> assertEquals(EstadoTorneo.ABIERTO, t.getEstado()));
    }

    @Test
    void torneoDesdeCsvAdmiteFechaVacia() {
        Torneo t = Torneo.desdeCsv(List.of(
                "Copa Otoño", "", "ELIMINACION_SIMPLE", "", "Coliseo Umbra", "8"), ARENA, ORG);

        assertNull(t.getFechaInicio());
        assertEquals(8, t.getCupoMax());
    }

    @Test
    void torneoDesdeCsvRechazaFormatoFechaCupoYArenaInvalidos() {
        assertThrows(AccionInvalidaException.class, () -> Torneo.desdeCsv(
                List.of("Copa", "", "FORMATO_RARO", "", "Coliseo Umbra", "8"), ARENA, ORG));
        assertThrows(AccionInvalidaException.class, () -> Torneo.desdeCsv(
                List.of("Copa", "", "ELIMINACION_SIMPLE", "15/01/2027", "Coliseo Umbra", "8"), ARENA, ORG));
        assertThrows(AccionInvalidaException.class, () -> Torneo.desdeCsv(
                List.of("Copa", "", "ELIMINACION_SIMPLE", "", "Coliseo Umbra", "1"), ARENA, ORG));
        assertThrows(AccionInvalidaException.class, () -> Torneo.desdeCsv(
                List.of("Copa", "", "ELIMINACION_SIMPLE", "", "Coliseo Umbra", "8"), null, ORG));
        assertThrows(AccionInvalidaException.class, () -> Torneo.desdeCsv(
                List.of("Copa", "", "ELIMINACION_SIMPLE", "", "Coliseo Umbra"), ARENA, ORG));
    }

    @Test
    void cupoDeTorneoEstaEntre2Y128() {
        Torneo t = new Torneo("Copa de prueba", null);
        assertEquals(16, t.getCupoMax());
        assertThrows(AccionInvalidaException.class, () -> t.setCupoMax(1));
        assertThrows(AccionInvalidaException.class, () -> t.setCupoMax(129));
        t.setCupoMax(2);
        assertEquals(2, t.getCupoMax());
        t.setCupoMax(128);
        assertEquals(128, t.getCupoMax());
    }
}
