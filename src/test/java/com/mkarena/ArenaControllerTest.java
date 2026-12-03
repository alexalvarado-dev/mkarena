package com.mkarena;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MvcResult;

/** REQ-MKA-024, 027; AC-027.1: el resumen antes publicado en `/` ahora vive en `/arena`. */
@Transactional
class ArenaControllerTest extends PostgresIntegrationTest {

    @Autowired CombateRepository combates;
    @Autowired UsuarioRepository usuarios;
    @Autowired LuchadorRepository luchadores;
    @Autowired ArenaRepository arenas;
    @Autowired TorneoRepository torneos;
    @Autowired PasswordEncoder encoder;

    @Test
    void arenaRespondeYConservaRankingAlias() throws Exception {
        mvc.perform(get("/arena")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Resumen de la arena")))
                .andExpect(content().string(containsString("Ranking general")));

        mvc.perform(get("/ranking"))
                .andExpect(status().is3xxRedirection())
                .andExpect(forwardedUrl("/arena"));
    }

    @Test
    void arenaMuestraRankingYUltimosCombatesFinalizados() throws Exception {
        Usuario org = usuarios.save(new Usuario("Organizador", "org-arena@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        Usuario jug = usuarios.save(new Usuario("Jugador Arena", "jug-arena@mk.test", encoder.encode("Mk2026!x"), Rol.JUGADOR));
        Arena arena = arenas.save(new Arena("Foso de Cristal", "Plataforma de prueba"));
        Luchador a = luchadores.save(luchador("Kael Vandor", "Bruiser"));
        Luchador b = luchadores.save(luchador("Nyra Voss", "Ágil"));
        Torneo t = torneos.save(new Torneo("Reto de las Cenizas", org));
        Combate c = Combate.iniciar(jug, a, b, arena, t);
        Random rnd = new Random(99);
        for (int i = 0; c.getEstado() == EstadoCombate.EN_CURSO && i < 200; i++) {
            c.jugarTurno(Accion.FUERTE, rnd);
        }
        combates.save(c);

        MvcResult r = mvc.perform(get("/arena")).andExpect(status().isOk()).andReturn();
        String body = r.getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertTrue(body.contains("Jugador Arena"));
        assertTrue(body.contains("Kael Vandor"));
        assertTrue(body.contains("Nyra Voss"));
        assertTrue(body.contains("data-combate"));
        assertEquals(1, combates.countByEstado(EstadoCombate.FINALIZADO));
    }
}
