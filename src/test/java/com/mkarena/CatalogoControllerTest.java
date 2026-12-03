package com.mkarena;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

/** REQ-MKA-007/008/009/010/033; AC-010.1, AC-033.1 y permisos de escritura del catálogo. */
@Transactional
class CatalogoControllerTest extends PostgresIntegrationTest {

    @Autowired LuchadorRepository luchadores;
    @Autowired ArenaRepository arenas;
    @Autowired TorneoRepository torneos;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private static int contar(String texto, String aguja) {
        int n = 0, i = 0;
        while ((i = texto.indexOf(aguja, i)) >= 0) { n++; i += aguja.length(); }
        return n;
    }

    private String html(String url) throws Exception {
        MvcResult r = mvc.perform(get(url)).andExpect(status().isOk()).andReturn();
        return r.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void listadosPublicosRespondenYEnlazanAlDetalle() throws Exception {
        Arena arena = arenas.save(new Arena("Coliseo Umbra", "Piedra negra"));
        Luchador l = luchadores.save(luchador("Kael Vandor", "Bruiser"));
        Usuario org = usuarios.save(new Usuario("Organizador", "org-cat@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        Torneo t = torneos.save(new Torneo("Copa Ascenso", "Round-robin", FormatoTorneo.ROUND_ROBIN,
                org, LocalDate.now().plusDays(5), arena, 8));

        assertThat(html("/luchadores"), containsString("/luchadores/" + l.getId()));
        assertThat(html("/arenas"), containsString("Coliseo Umbra"));
        String torneosHtml = html("/torneos");
        assertThat(torneosHtml, containsString("Copa Ascenso"));
        assertThat(torneosHtml, containsString("/torneos/" + t.getId()));
        assertThat(html("/torneos/" + t.getId()), containsString("Copa Ascenso"));
    }

    @Test
    void paginacionUnoBasedConTresPaginasYFiltroConservado() throws Exception {
        List<Luchador> nuevos = new ArrayList<>();
        for (int i = 1; i <= 25; i++) nuevos.add(luchador(String.format("Luchador %02d", i), "Equilibrado"));
        luchadores.saveAll(nuevos);

        String body = html("/luchadores?page=2&size=10&q=Luchador");

        assertEquals(10, contar(body, "data-luchador"), "La página 2 debe mostrar 10 filas");
        assertThat(body, containsString("Luchador 11"));
        assertThat(body, containsString("Luchador 20"));
        assertThat(body, not(containsString("Luchador 01</a>")));
        assertThat(body, containsString("page=3"));
        assertThat(body, containsString("q=Luchador"));
    }

    @Test
    void busquedaYFiltroPorEstilo() throws Exception {
        luchadores.saveAll(List.of(
                luchador("Kael Vandor", "Bruiser"),
                luchador("Drak Morn", "Bruiser"),
                luchador("Nyra Voss", "Ágil"),
                luchador("Iria Nok", "Ágil"),
                luchador("Elya Sur", "Técnico")));

        String porNombre = html("/luchadores?q=Nyra");
        assertThat(porNombre, containsString("Nyra Voss"));
        assertThat(porNombre, not(containsString("Kael Vandor</a>")));
        assertEquals(1, contar(porNombre, "data-luchador"));

        String porEstilo = mvc.perform(get("/luchadores").param("estilo", "Ágil"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertEquals(2, contar(porEstilo, "data-luchador"));
        assertThat(porEstilo, containsString("Nyra Voss"));
        assertThat(porEstilo, containsString("Iria Nok"));
        assertThat(porEstilo, not(containsString("Kael Vandor</a>")));
    }

    @Test
    void disenadorCreaLuchadorConEstilo() throws Exception {
        mvc.perform(post("/luchadores").with(csrf()).with(user("d@mk.test").roles("DISENADOR"))
                        .param("nombre", "Sera Ilyan")
                        .param("estilo", "Técnico")
                        .param("vida", "100")
                        .param("ataque", "11")
                        .param("defensa", "9")
                        .param("velocidad", "10")
                        .param("descripcion", "Precisión solar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/luchadores/*"))
                .andExpect(flash().attribute("ok", containsString("creado")));

        Luchador l = luchadores.findByNombre("Sera Ilyan").orElseThrow();
        assertEquals("Técnico", l.getEstilo());
    }

    @Test
    void crearLuchadorInvalidoNoGuarda() throws Exception {
        long antes = luchadores.count();
        mvc.perform(post("/luchadores").with(csrf()).with(user("d@mk.test").roles("DISENADOR"))
                        .param("nombre", "Inválido")
                        .param("vida", "0")
                        .param("ataque", "10")
                        .param("defensa", "10")
                        .param("velocidad", "10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/luchadores"))
                .andExpect(flash().attributeExists("error"));

        assertEquals(antes, luchadores.count());
        assertTrue(luchadores.findByNombre("Inválido").isEmpty());
    }

    @Test
    void disenadorAgregaMovimientoYNoPuedeDuplicarTipo() throws Exception {
        Luchador l = luchadores.save(luchador("Tavo Rehn", "Defensivo"));
        long id = l.getId();

        mvc.perform(post("/luchadores/" + id + "/movimientos").with(csrf()).with(user("d@mk.test").roles("DISENADOR"))
                        .param("nombre", "Martillo").param("tipo", "LIGERO").param("dano", "12"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/luchadores/" + id));

        Luchador recargado = luchadores.findById(id).orElseThrow();
        assertTrue(recargado.movimiento(Accion.LIGERO).isPresent());

        mvc.perform(post("/luchadores/" + id + "/movimientos").with(csrf()).with(user("d@mk.test").roles("DISENADOR"))
                        .param("nombre", "Otro ligero").param("tipo", "LIGERO").param("dano", "10"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void disenadorCreaArena() throws Exception {
        mvc.perform(post("/arenas").with(csrf()).with(user("d@mk.test").roles("DISENADOR"))
                        .param("nombre", "Terraza del Eclipse").param("descripcion", "Finales al aire libre"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/arenas"));

        assertTrue(arenas.findByNombre("Terraza del Eclipse").isPresent());
    }

    @Test
    void jugadorNoPuedeEscribirEnElCatalogo() throws Exception {
        mvc.perform(post("/luchadores").with(csrf()).with(user("j@mk.test").roles("JUGADOR"))
                        .param("nombre", "No permitido").param("vida", "10").param("ataque", "10")
                        .param("defensa", "10").param("velocidad", "10"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/arenas").with(csrf()).with(user("j@mk.test").roles("JUGADOR"))
                        .param("nombre", "No permitida"))
                .andExpect(status().isForbidden());
    }

    @Test
    void organizadorCreaTorneoConFechaArenaYCupo() throws Exception {
        Arena arena = arenas.save(new Arena("Foso de Cristal", "Cristal"));
        usuarios.save(new Usuario("Organizador", "org-post@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));

        mvc.perform(post("/torneos").with(csrf()).with(user("org-post@mk.test").roles("ORGANIZADOR"))
                        .param("nombre", "Copa Otoño")
                        .param("formato", "ROUND_ROBIN")
                        .param("descripcion", "Torneo de prueba")
                        .param("fechaInicio", "2027-01-15")
                        .param("arenaId", arena.getId().toString())
                        .param("cupoMax", "8"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/torneos/*"));

        Torneo t = torneos.findByNombre("Copa Otoño").orElseThrow();
        assertEquals(FormatoTorneo.ROUND_ROBIN, t.getFormato());
        assertEquals(LocalDate.of(2027, 1, 15), t.getFechaInicio());
        assertEquals("Foso de Cristal", t.getArena().getNombre());
        assertEquals(8, t.getCupoMax());
    }

    @Test
    void torneoConCupoFueraDeRangoNoSeGuarda() throws Exception {
        usuarios.save(new Usuario("Organizador", "org-cupo@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        long antes = torneos.count();

        mvc.perform(post("/torneos").with(csrf()).with(user("org-cupo@mk.test").roles("ORGANIZADOR"))
                        .param("nombre", "Copa Imposible").param("cupoMax", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/torneos"))
                .andExpect(flash().attributeExists("error"));

        assertEquals(antes, torneos.count());
    }
}
