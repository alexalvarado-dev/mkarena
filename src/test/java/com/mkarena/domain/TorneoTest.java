package com.mkarena.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** RF-17/RF-19: formatos de torneo y generación del cuadro sin base de datos ni capa Service. */
class TorneoTest {

    @Test
    void eliminacionSimpleSiembraUnoContraNYSaltaBye() {
        List<FormatoTorneo.Ronda> rondas = FormatoTorneo.ELIMINACION_SIMPLE.cuadro(
                List.of("1", "2", "3", "4", "5", "6", "7", "8"));

        assertEquals(3, rondas.size());
        assertEquals("1", rondas.get(0).partidos().get(0).a());
        assertEquals("8", rondas.get(0).partidos().get(0).b());
        assertEquals("4", rondas.get(0).partidos().get(3).a());
        assertEquals("5", rondas.get(0).partidos().get(3).b());
        assertTrue(rondas.get(2).nombre().endsWith("Final"));
        assertEquals(1, rondas.get(2).partidos().size());
        assertEquals(7, FormatoTorneo.ELIMINACION_SIMPLE.totalPartidos(8));

        List<FormatoTorneo.Ronda> conBye = FormatoTorneo.ELIMINACION_SIMPLE.cuadro(List.of("1", "2", "3"));
        assertEquals(2, conBye.size());
        assertTrue(conBye.get(0).partidos().stream().anyMatch(FormatoTorneo.Enfrentamiento::isBye));
        assertEquals("1", conBye.get(1).partidos().get(0).a());
        assertEquals("2", conBye.get(1).partidos().get(0).b());
    }

    @Test
    void dobleEliminacionIncluyeGanadoresPerdedoresYGranFinal() {
        List<FormatoTorneo.Ronda> rondas = FormatoTorneo.DOBLE_ELIMINACION.cuadro(
                List.of("1", "2", "3", "4"));

        assertEquals(5, rondas.size());
        assertEquals("Ganadores · Semifinal", rondas.get(0).nombre());
        assertEquals("Ganadores · Final", rondas.get(1).nombre());
        assertTrue(rondas.get(2).nombre().startsWith("Perdedores"));
        assertTrue(rondas.get(3).nombre().startsWith("Perdedores"));
        assertEquals("Gran final", rondas.get(4).nombre());
        assertEquals(6, rondas.stream().mapToInt(r -> r.partidos().size()).sum());
        assertEquals(6, FormatoTorneo.DOBLE_ELIMINACION.totalPartidos(4));
    }

    @Test
    void roundRobinUsaMetodoDelCirculoYEmparejaCadaParUnaSolaVez() {
        List<FormatoTorneo.Ronda> rondas = FormatoTorneo.ROUND_ROBIN.cuadro(List.of("1", "2", "3", "4"));

        assertEquals(3, rondas.size());
        assertEquals(6, rondas.stream().mapToInt(r -> r.partidos().size()).sum());
        Set<String> pares = new HashSet<>();
        for (FormatoTorneo.Ronda ronda : rondas) {
            for (FormatoTorneo.Enfrentamiento p : ronda.partidos()) {
                assertFalse(p.isBye());
                pares.add(List.of(p.a(), p.b()).stream().sorted().toList().toString());
            }
        }
        assertEquals(6, pares.size());
        assertEquals(6, FormatoTorneo.ROUND_ROBIN.totalPartidos(4));
    }

    @Test
    void cuadroVacioConMenosDeDosInscritos() {
        assertTrue(FormatoTorneo.ELIMINACION_SIMPLE.cuadro(List.of()).isEmpty());
        assertTrue(FormatoTorneo.DOBLE_ELIMINACION.cuadro(List.of("Único")).isEmpty());
        assertTrue(FormatoTorneo.ROUND_ROBIN.cuadro(null).isEmpty());
        assertEquals(0, FormatoTorneo.ROUND_ROBIN.totalPartidos(1));
    }

    @Test
    void torneoPorDefectoEsAbiertoYDeEliminacionSimple() {
        Torneo t = new Torneo("Copa de prueba", null);
        assertAll(
                () -> assertEquals(FormatoTorneo.ELIMINACION_SIMPLE, t.getFormato()),
                () -> assertEquals(EstadoTorneo.ABIERTO, t.getEstado()),
                () -> assertEquals(3, FormatoTorneo.values().length));
    }
}
