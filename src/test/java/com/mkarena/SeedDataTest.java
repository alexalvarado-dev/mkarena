package com.mkarena;

import static org.junit.jupiter.api.Assertions.*;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * REQ-MKA-041; AC-041.1: la semilla de demostración deja 8 luchadores, 3 arenas,
 * 2 torneos abiertos, 12 jugadores y 30 combates finalizados, sin tocar torneos cerrados
 * y sin duplicar datos en un segundo arranque.
 */
@Transactional
@SpringBootTest(properties = "app.seed=true")
class SeedDataTest extends PostgresIntegrationTest {

    @Autowired LuchadorRepository luchadores;
    @Autowired ArenaRepository arenas;
    @Autowired TorneoRepository torneos;
    @Autowired UsuarioRepository usuarios;
    @Autowired CombateRepository combates;
    @Autowired InscripcionRepository inscripciones;

    @Autowired @Qualifier("cargar") CommandLineRunner cargar;

    @Test
    void semillaCumpleLasCifrasDelCriterio() {
        assertEquals(8L, luchadores.count(), "luchadores");
        assertEquals(3L, arenas.count(), "arenas");
        assertEquals(2L, torneos.countByEstado(EstadoTorneo.ABIERTO), "torneos abiertos");
        assertEquals(12, usuarios.findByRolOrderByNombre(Rol.JUGADOR).size(), "jugadores");
        assertEquals(30L, combates.countByEstado(EstadoCombate.FINALIZADO), "combates finalizados");
    }

    @Test
    void semillaNoInscribeNiCombateEnTorneosCerrados() {
        for (Inscripcion i : inscripciones.findAll()) {
            assertEquals(EstadoTorneo.ABIERTO, i.getTorneo().getEstado(),
                    "inscripción en torneo cerrado: " + i.getTorneo().getNombre());
        }
        for (Combate c : combates.findAll()) {
            if (c.getTorneo() != null) {
                assertEquals(EstadoTorneo.ABIERTO, c.getTorneo().getEstado(),
                        "combate asociado a torneo cerrado: " + c.getTorneo().getNombre());
            }
        }
    }

    @Test
    void semillaEsIdempotenteEnSegundoArranque() throws Exception {
        long usuariosAntes = usuarios.count();
        long inscripcionesAntes = inscripciones.count();
        long combatesAntes = combates.count();

        cargar.run();

        assertEquals(usuariosAntes, usuarios.count(), "usuarios duplicados");
        assertEquals(8L, luchadores.count(), "luchadores duplicados");
        assertEquals(3L, arenas.count(), "arenas duplicadas");
        assertEquals(3L, torneos.count(), "torneos duplicados");
        assertEquals(inscripcionesAntes, inscripciones.count(), "inscripciones duplicadas");
        assertEquals(combatesAntes, combates.count(), "combates duplicados");
        assertEquals(2L, torneos.countByEstado(EstadoTorneo.ABIERTO));
        assertTrue(torneos.findAll().stream().anyMatch(t -> t.getFechaInicio() != null
                && t.getFechaInicio().isAfter(LocalDate.now().minusDays(1))));
    }
}
