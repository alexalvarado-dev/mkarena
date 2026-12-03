package com.mkarena;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

/**
 * NFR-MKA-012; AC-026.4: con 1.000 combates finalizados, la landing responde
 * 20 veces con p95 menor que 2 s en PostgreSQL real.
 */
@Transactional
class LandingPerformanceTest extends PostgresIntegrationTest {

    private static final int COMBATES = 1000;
    private static final int EJECUCIONES = 20;
    private static final long P95_MS = 2000;

    @Autowired UsuarioRepository usuarios;
    @Autowired LuchadorRepository luchadores;
    @Autowired ArenaRepository arenas;
    @Autowired CombateRepository combates;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;

    @Test
    void p95DeLaLandingConMilCombatesEsMenorADosSegundos() throws Exception {
        Usuario jugador = usuarios.save(new Usuario("Jugador Uno", "jug-perf@mk.test", encoder.encode("Mk2026!x"), Rol.JUGADOR));
        Luchador a = luchadores.save(luchador("Kael Vandor", "Bruiser"));
        Luchador b = luchadores.save(luchador("Nyra Voss", "Ágil"));
        Arena arena = arenas.save(new Arena("Coliseo Umbra", "Piedra negra"));
        sembrarCombates(jugador, a, b, arena);
        assertEquals(COMBATES, combates.countByEstado(EstadoCombate.FINALIZADO));

        for (int i = 0; i < 5; i++) {
            mvc.perform(get("/")).andExpect(status().isOk());
        }

        List<Long> tiempos = new ArrayList<>();
        for (int i = 0; i < EJECUCIONES; i++) {
            long inicio = System.nanoTime();
            MvcResult r = mvc.perform(get("/")).andExpect(status().isOk()).andReturn();
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            assertTrue(r.getResponse().getContentAsString().contains("id=\"hero\""));
            tiempos.add(ms);
        }
        Collections.sort(tiempos);
        int indiceP95 = (int) Math.ceil(0.95 * EJECUCIONES) - 1;
        long p95 = tiempos.get(indiceP95);
        assertTrue(p95 < P95_MS, "p95 de la landing = " + p95 + " ms (máximo " + P95_MS + " ms)");
    }

    /** Inserción por lotes: el criterio mide la consulta de la landing, no la creación de combates. */
    private void sembrarCombates(Usuario jugador, Luchador a, Luchador b, Arena arena) {
        List<Object[]> filas = new ArrayList<>();
        for (int i = 0; i < COMBATES; i++) {
            filas.add(new Object[]{jugador.getId(), a.getId(), b.getId(), arena.getId(),
                    i % 2 == 0, i % 7 == 0});
        }
        jdbc.batchUpdate("""
                insert into combates (jugador_id, luchador_id, oponente_id, arena_id, estado,
                                      ronda, turno_ronda, victorias_jugador, victorias_oponente,
                                      vida_jugador, vida_oponente, energia_jugador, energia_oponente,
                                      energia_final, ganador_jugador, fatality, creado_en)
                values (?, ?, ?, ?, 'FINALIZADO', 3, 12, 2, 1, 15, 0, 100, 40, 100, ?, ?, now())
                """, filas);
    }
}
