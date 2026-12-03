package com.mkarena;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MvcResult;

/** REQ-MKA-026, 028–032; AC-026.1/.2, AC-028.1, AC-029.1, AC-030.1, AC-031.1, AC-032.1/.2. */
@Transactional
class LandingControllerTest extends PostgresIntegrationTest {

    @Autowired LuchadorRepository luchadores;
    @Autowired ArenaRepository arenas;
    @Autowired TorneoRepository torneos;
    @Autowired CombateRepository combates;
    @Autowired UsuarioRepository usuarios;
    @Autowired InscripcionRepository inscripciones;
    @Autowired PasswordEncoder encoder;

    private String html(String url) throws Exception {
        MvcResult r = mvc.perform(get(url)).andExpect(status().isOk()).andReturn();
        return r.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private static int contar(String texto, String aguja) {
        int n = 0, i = 0;
        while ((i = texto.indexOf(aguja, i)) >= 0) { n++; i += aguja.length(); }
        return n;
    }

    private Combate combateFinalizado(Usuario j, Luchador a, Luchador b, Arena arena, Torneo t) {
        Combate c = Combate.iniciar(j, a, b, arena, t);
        Random rnd = new Random(20261202L);
        for (int i = 0; c.getEstado() == EstadoCombate.EN_CURSO && i < 200; i++) {
            c.jugarTurno(c.getEnergiaJugador() >= Combate.COSTO_ESPECIAL ? Accion.ESPECIAL : Accion.FUERTE, rnd);
        }
        assertEquals(EstadoCombate.FINALIZADO, c.getEstado(), "el combate de prueba debe finalizar");
        return combates.save(c);
    }

    @Test
    void seccionesOchoEnOrdenYComponentesEsperados() throws Exception {
        String body = html("/");

        String[] ids = {"id=\"hero\"", "id=\"cifras\"", "id=\"destacados\"", "id=\"proximos\"",
                "id=\"como-funciona\"", "id=\"roles\"", "id=\"ranking-combates\"", "id=\"cta\""};
        int anterior = -1;
        for (String id : ids) {
            int pos = body.indexOf(id);
            assertTrue(pos > anterior, "La sección " + id + " debe existir y respetar el orden");
            anterior = pos;
        }
        assertEquals(3, contar(body, "data-paso"), "Deben existir 3 pasos");
        assertEquals(5, contar(body, "data-rol"), "Deben existir 5 tarjetas de rol");
        assertEquals(4, contar(body, "data-stat"), "Deben existir 4 cifras");
        assertThat(body, containsString("Cómo funciona"));
        assertThat(body, containsString("La arena en cifras"));
    }

    @Test
    void heroOfreceIngresarYVerTorneos() throws Exception {
        String body = html("/");
        String hero = body.substring(body.indexOf("id=\"hero\""), body.indexOf("id=\"cifras\""));

        assertThat(hero, containsString("Ingresar"));
        assertThat(hero, containsString("href=\"/login\""));
        assertThat(hero, containsString("Ver torneos"));
        assertThat(hero, containsString("href=\"/torneos\""));
        assertThat(hero, not(containsString("Explorar luchadores")));
        assertThat(hero, not(containsString("Ver el ranking")));
    }

    @Test
    void proximosTorneosMuestranCuposDisponibles() throws Exception {
        Usuario org = usuarios.save(new Usuario("Organizador", "org-cupos@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        Usuario j1 = usuarios.save(new Usuario("Jugador Uno", "j1-cupos@mk.test", encoder.encode("Mk2026!x"), Rol.JUGADOR));
        Usuario j2 = usuarios.save(new Usuario("Jugador Dos", "j2-cupos@mk.test", encoder.encode("Mk2026!x"), Rol.JUGADOR));
        Arena arena = arenas.save(new Arena("Foso de Cristal", "Cristal"));
        Torneo t = torneos.save(new Torneo("Reto de las Cenizas", "Eliminación directa",
                FormatoTorneo.ELIMINACION_SIMPLE, org, LocalDate.now().plusDays(10), arena, 8));
        inscripciones.save(new Inscripcion(t, j1));
        inscripciones.save(new Inscripcion(t, j2));

        String body = html("/");

        assertThat(body, containsString("Cupos disponibles"));
        assertThat(body, containsString(">6 de 8<"));
    }

    @Test
    void estadoVacioEnSeccionesDinamicas() throws Exception {
        String body = html("/");

        assertThat(body, containsString("Todavía no hay combates finalizados"));
        assertThat(body, containsString("Aún no hay victorias registradas"));
        assertThat(body, containsString("No hay torneos programados por ahora"));
    }

    @Test
    void cifrasDestacadosProximosRankingYUltimosConDatos() throws Exception {
        Usuario org = usuarios.save(new Usuario("Organizador", "org-landing@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        Usuario jug = usuarios.save(new Usuario("Jugador Uno", "jug-landing@mk.test", encoder.encode("Mk2026!x"), Rol.JUGADOR));
        Arena arena = arenas.save(new Arena("Coliseo Umbra", "Anfiteatro de prueba"));
        Luchador a = luchadores.save(luchador("Kael Vandor", "Bruiser"));
        Luchador b = luchadores.save(luchador("Nyra Voss", "Ágil"));
        Torneo t = torneos.save(new Torneo("Copa Ascenso", "Round-robin", FormatoTorneo.ROUND_ROBIN,
                org, LocalDate.now().plusDays(7), arena, 16));
        Combate c = combateFinalizado(jug, a, b, arena, t);

        String body = html("/");

        assertThat(body, containsString("data-stat=\"luchadores\">2<"));
        assertThat(body, containsString("data-stat=\"arenas\">1<"));
        assertThat(body, containsString("data-stat=\"torneos\">1<"));
        assertThat(body, containsString("data-stat=\"combates\">1<"));
        assertThat(body, containsString("Kael Vandor"));
        assertThat(body, containsString("Nyra Voss"));
        assertThat(body, containsString("Bruiser"));
        assertThat(body, containsString("Copa Ascenso"));
        assertThat(body, containsString("Coliseo Umbra"));
        assertThat(body, containsString("data-ranking"));
        assertThat(body, containsString("data-combate"));
        assertThat(body, containsString("Jugador Uno"));
        assertThat(body, containsString("/torneos/" + t.getId()));
        assertThat(body, not(containsString("No hay torneos programados por ahora")));
        assertNotNull(c.getId());
    }

    @Test
    void navVisitanteMuestraIngresarYNoMiPanel() throws Exception {
        String body = html("/");
        assertThat(body, containsString("Ingresar"));
        assertThat(body, containsString("href=\"/login\""));
        assertThat(body, not(containsString(">Mi panel<")));
    }

    @Test
    void navAutenticadoMuestraPanelDelRol() throws Exception {
        String[][] casos = {
                {"JUGADOR", "/combates"},
                {"ADMINISTRADOR", "/admin/usuarios"},
                {"DISENADOR", "/balance"},
                {"ORGANIZADOR", "/torneos"},
                {"MODERADOR", "/moderacion"}
        };
        for (String[] caso : casos) {
            String body = mvc.perform(get("/").with(user("usuario@mk.test").roles(caso[0])))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
            assertThat("Rol " + caso[0], body, containsString("Mi panel"));
            assertThat("Rol " + caso[0], body, containsString("href=\"" + caso[1] + "\""));
            assertThat("Rol " + caso[0], body, not(containsString(">Ingresar<")));
        }
    }
}
