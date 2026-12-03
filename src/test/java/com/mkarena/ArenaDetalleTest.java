package com.mkarena;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

/** REQ-MKA-030, 033; AC-030.1: el detalle de arena muestra datos, torneos y combates enlazados. */
@Transactional
class ArenaDetalleTest extends PostgresIntegrationTest {

    @Autowired ArenaRepository arenas;
    @Autowired TorneoRepository torneos;
    @Autowired LuchadorRepository luchadores;
    @Autowired CombateRepository combates;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private String html(String url) throws Exception {
        MvcResult r = mvc.perform(get(url)).andExpect(status().isOk()).andReturn();
        return r.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void detalleMuestraArenaTorneosYCombates() throws Exception {
        Usuario org = usuarios.save(new Usuario("Organizador", "org-arena@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        Usuario jug = usuarios.save(new Usuario("Jugador Uno", "jug-arena@mk.test", encoder.encode("Mk2026!x"), Rol.JUGADOR));
        Arena arena = arenas.save(new Arena("Coliseo Umbra", "Anfiteatro de piedra negra"));
        Luchador a = luchadores.save(luchador("Kael Vandor", "Bruiser"));
        Luchador b = luchadores.save(luchador("Nyra Voss", "Ágil"));
        Torneo t = torneos.save(new Torneo("Copa Ascenso", "Round-robin", FormatoTorneo.ROUND_ROBIN,
                org, LocalDate.now().plusDays(7), arena, 16));
        Combate c = Combate.iniciar(jug, a, b, arena, t);
        Random rnd = new Random(20261202L);
        for (int i = 0; c.getEstado() == EstadoCombate.EN_CURSO && i < 200; i++) {
            c.jugarTurno(c.getEnergiaJugador() >= Combate.COSTO_ESPECIAL ? Accion.ESPECIAL : Accion.FUERTE, rnd);
        }
        assertEquals(EstadoCombate.FINALIZADO, c.getEstado());
        combates.save(c);

        String body = html("/arenas/" + arena.getId());

        assertThat(body, containsString("Coliseo Umbra"));
        assertThat(body, containsString("Anfiteatro de piedra negra"));
        assertThat(body, containsString("Copa Ascenso"));
        assertThat(body, containsString("/torneos/" + t.getId()));
        assertThat(body, containsString("Kael Vandor"));
        assertThat(body, containsString("Nyra Voss"));
        assertThat(body, not(containsString("No hay torneos en esta arena")));
        assertThat(body, not(containsString("No hay combates finalizados en esta arena")));
    }

    @Test
    void detalleSinTorneosNiCombatesMuestraEstadosVacios() throws Exception {
        Arena arena = arenas.save(new Arena("Terraza del Eclipse", "Finales al aire libre"));

        String body = html("/arenas/" + arena.getId());

        assertThat(body, containsString("Terraza del Eclipse"));
        assertThat(body, containsString("No hay torneos en esta arena"));
        assertThat(body, containsString("No hay combates finalizados en esta arena"));
    }

    @Test
    void listaDeArenasEnlazaAlDetalle() throws Exception {
        Arena arena = arenas.save(new Arena("Foso de Cristal", "Cristal"));

        String body = html("/arenas");

        assertThat(body, containsString("href=\"/arenas/" + arena.getId() + "\""));
    }
}
