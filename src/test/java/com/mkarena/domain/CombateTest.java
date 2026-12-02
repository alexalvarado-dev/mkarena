package com.mkarena.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Pruebas de reglas de negocio del Sprint 2 (RF-11 a RF-16), sin base de datos ni capa Service. */
class CombateTest {

    @Test
    void RF11_iniciaMejorDeTresConVidaLlenaYEnergiaCero() {
        Combate c = nuevoCombate();
        assertAll(
                () -> assertEquals(1, c.getRonda()),
                () -> assertEquals(0, c.getTurnoRonda()),
                () -> assertEquals(100, c.getVidaJugador()),
                () -> assertEquals(100, c.getVidaOponente()),
                () -> assertEquals(0, c.getEnergiaJugador()),
                () -> assertEquals(0, c.getEnergiaOponente()),
                () -> assertEquals(0, c.getVictoriasJugador() + c.getVictoriasOponente()),
                () -> assertEquals(EstadoCombate.EN_CURSO, c.getEstado()),
                () -> assertEquals(TipoEvento.INICIO, c.getEventos().get(0).getTipo()));
    }

    @Test
    void RF11_rechazaInicioConLuchadorSinMovimientos() {
        Luchador incompleto = new Luchador("Incompleto", 100, 10, 10, 8, "prueba");
        incompleto.getMovimientos().add(new Movimiento(incompleto, "Ligero", Accion.LIGERO, 8));
        assertThrows(AccionInvalidaException.class,
                () -> Combate.iniciar(usuario(), incompleto, luchadorB(), new Arena("Arena", "x"), null));
    }

    @Test
    void RF12_danioSeCalculaEnServidorYTurnoGuardaSnapshot() {
        Combate c = nuevoCombate();
        Turno t = c.jugarTurno(Accion.LIGERO, fijo(1)); // oponente elige LIGERO
        assertAll(
                () -> assertEquals(9, t.getDanoAlOponente()),   // 8 + (12-10)/2
                () -> assertEquals(9, t.getDanoAlJugador()),    // 8 + (10-8)/2
                () -> assertEquals(91, t.getVidaOponente()),
                () -> assertEquals(91, t.getVidaJugador()),
                () -> assertEquals(15, t.getEnergiaJugador()),
                () -> assertEquals(Accion.LIGERO, t.getAccionOponente()),
                () -> assertEquals(1, c.getTurnos().size()));
    }

    @Test
    void RF12_bloqueoReduceALaMitadElDanioRecibido() {
        Combate c = nuevoCombate();
        Turno t = c.jugarTurno(Accion.BLOQUEO, fijo(2)); // oponente elige FUERTE
        assertAll(
                () -> assertEquals(0, t.getDanoAlOponente()),
                () -> assertEquals(8, t.getDanoAlJugador()),   // (15 + (10-8)/2) / 2 = 8
                () -> assertEquals(92, t.getVidaJugador()));
    }

    @Test
    void RF13_especialRechazadoConEnergiaInsuficienteSinCrearTurno() {
        Combate c = nuevoCombate();
        assertThrows(AccionInvalidaException.class, () -> c.jugarTurno(Accion.ESPECIAL, fijo(0)));
        assertAll(
                () -> assertTrue(c.getTurnos().isEmpty()),
                () -> assertEquals(0, c.getEnergiaJugador()),
                () -> assertEquals(EstadoCombate.EN_CURSO, c.getEstado()));
    }

    @Test
    void RF13_especialConsume30YSuma15AlCerrarTurno() {
        Combate c = nuevoCombate();
        campo(c, "energiaJugador", 50);
        Turno t = c.jugarTurno(Accion.ESPECIAL, fijo(0)); // oponente bloquea
        assertAll(
                () -> assertEquals(35, t.getEnergiaJugador()), // 50 - 30 + 15
                () -> assertEquals(13, t.getDanoAlOponente()), // (25 + 1) / 2 por bloqueo
                () -> assertEquals(1, c.getTurnos().size()));
    }

    @Test
    void RF14_vidaCeroCierraRondaYLaSiguienteEmpiezaLlena() {
        Combate c = nuevoCombate();
        campo(c, "vidaOponente", 1);
        c.jugarTurno(Accion.LIGERO, fijo(0)); // oponente bloquea, recibe 4 -> 0
        assertAll(
                () -> assertEquals(1, c.getVictoriasJugador()),
                () -> assertEquals(0, c.getVictoriasOponente()),
                () -> assertEquals(1, c.getEventos().stream()
                        .filter(e -> e.getTipo() == TipoEvento.FIN_RONDA).count()),
                () -> assertEquals(2, c.getRonda()),
                () -> assertEquals(0, c.getTurnoRonda()),
                () -> assertEquals(100, c.getVidaJugador()),
                () -> assertEquals(100, c.getVidaOponente()),
                () -> assertEquals(0, c.getEnergiaJugador()),
                () -> assertEquals(0, c.getEnergiaOponente()));
    }

    @Test
    void RF14_agotarTurnosCierraLaRonda() {
        Combate c = nuevoCombate();
        campo(c, "turnoRonda", Combate.MAX_TURNOS - 1);
        c.jugarTurno(Accion.LIGERO, fijo(0));
        assertAll(
                () -> assertEquals(2, c.getRonda()),
                () -> assertEquals(0, c.getTurnoRonda()));
    }

    @Test
    void RF14_empateDeVidaSeDefinePorEnergiaLuegoVelocidad() throws Exception {
        Combate c = nuevoCombate();
        campo(c, "vidaJugador", 50);
        campo(c, "vidaOponente", 50);
        campo(c, "energiaJugador", 20);
        campo(c, "energiaOponente", 10);
        metodoPrivado(c, "cerrarRonda");
        assertEquals(1, c.getVictoriasJugador());

        Combate d = nuevoCombate();
        campo(d, "vidaJugador", 50);
        campo(d, "vidaOponente", 50);
        campo(d, "energiaJugador", 30);
        campo(d, "energiaOponente", 30);
        metodoPrivado(d, "cerrarRonda");
        assertEquals(1, d.getVictoriasJugador()); // Scorpion (9) > Sub-Zero (8) en velocidad
    }

    @Test
    void RF14_dosVictoriasCierranElCombateYGuardanEnergiaDecisiva() {
        Combate c = nuevoCombate();
        campo(c, "victoriasJugador", 1);
        campo(c, "vidaOponente", 1);
        campo(c, "energiaJugador", 100);
        c.jugarTurno(Accion.LIGERO, fijo(0));
        assertAll(
                () -> assertEquals(EstadoCombate.FINALIZADO, c.getEstado()),
                () -> assertEquals(Boolean.TRUE, c.getGanadorJugador()),
                () -> assertEquals(100, c.getEnergiaFinal()),
                () -> assertTrue(c.getEventos().stream()
                        .anyMatch(e -> e.getTipo() == TipoEvento.FIN_COMBATE)));
    }

    @Test
    void RF14_combateFinalizadoRechazaNuevosTurnos() {
        Combate c = nuevoCombate();
        campo(c, "estado", EstadoCombate.FINALIZADO);
        assertThrows(AccionInvalidaException.class, () -> c.jugarTurno(Accion.LIGERO, fijo(0)));
        assertTrue(c.getTurnos().isEmpty());
    }

    @Test
    void RF15_fatalitySoloConEnergiaLlenaAlCerrarUltimaRonda() {
        Combate c = nuevoCombate();
        campo(c, "estado", EstadoCombate.FINALIZADO);
        campo(c, "ganadorJugador", Boolean.TRUE);
        campo(c, "energiaFinal", 99);
        assertFalse(c.fatalityDisponible());

        campo(c, "energiaFinal", 100);
        assertTrue(c.fatalityDisponible());
        c.ejecutarFatality();
        assertTrue(c.isFatality());
        assertTrue(c.getEventos().stream().anyMatch(e -> e.getTipo() == TipoEvento.FATALITY));
        assertThrows(AccionInvalidaException.class, c::ejecutarFatality); // no se repite
    }

    @Test
    void RF20_anulacionRequiereMotivoYSeRegistraEnHistorial() {
        Combate c = nuevoCombate();
        assertThrows(AccionInvalidaException.class, () -> c.anular("   "));
        c.anular("  revisión del moderador  ");
        assertAll(
                () -> assertEquals(EstadoCombate.ANULADO, c.getEstado()),
                () -> assertEquals("revisión del moderador", c.getMotivoAnulacion()),
                () -> assertTrue(c.getEventos().stream()
                        .anyMatch(e -> e.getTipo() == TipoEvento.ANULACION)));
    }

    // -- helpers -----------------------------------------------------------

    private Combate nuevoCombate() {
        return Combate.iniciar(usuario(), luchadorA(), luchadorB(), new Arena("Templo", "x"), null);
    }

    private Usuario usuario() {
        return new Usuario("Jugador", "jugador@mk.test", "hash", Rol.JUGADOR);
    }

    private Luchador luchadorA() {
        Luchador l = new Luchador("Scorpion", 100, 12, 8, 9, "fuego");
        l.getMovimientos().add(new Movimiento(l, "Ligero", Accion.LIGERO, 8));
        l.getMovimientos().add(new Movimiento(l, "Fuerte", Accion.FUERTE, 15));
        l.getMovimientos().add(new Movimiento(l, "Especial", Accion.ESPECIAL, 25));
        return l;
    }

    private Luchador luchadorB() {
        Luchador l = new Luchador("Sub-Zero", 100, 10, 10, 8, "hielo");
        l.getMovimientos().add(new Movimiento(l, "Ligero", Accion.LIGERO, 8));
        l.getMovimientos().add(new Movimiento(l, "Fuerte", Accion.FUERTE, 15));
        l.getMovimientos().add(new Movimiento(l, "Especial", Accion.ESPECIAL, 25));
        return l;
    }

    /** Random que siempre elige la opción indicada del oponente (0=BLOQUEO, 1=LIGERO, 2=FUERTE). */
    private Random fijo(int indice) {
        return new Random() {
            @Override public int nextInt(int bound) { return indice % bound; }
        };
    }

    private void campo(Combate c, String nombre, Object valor) {
        try {
            Field f = Combate.class.getDeclaredField(nombre);
            f.setAccessible(true);
            f.set(c, valor);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private void metodoPrivado(Combate c, String nombre) throws Exception {
        Method m = Combate.class.getDeclaredMethod(nombre);
        m.setAccessible(true);
        m.invoke(c);
    }
}
