package com.mkarena;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** REQ-MKA-034 y BR-MKA-015; AC-034.1/.2/.3: importación CSV por MVC, todo o nada. */
@Transactional
class CsvImportControllerTest extends PostgresIntegrationTest {

    private static final String CABECERA =
            "nombre,estilo,vida,ataque,defensa,velocidad,ligero,fuerte,especial,descripcion\n";

    @Autowired LuchadorRepository luchadores;
    @Autowired ArenaRepository arenas;
    @Autowired TorneoRepository torneos;
    @Autowired UsuarioRepository usuarios;
    @Autowired AuditoriaRepository auditoria;
    @Autowired PasswordEncoder encoder;

    private static MockMultipartFile csv(String nombre, String contenido) {
        return new MockMultipartFile("archivo", nombre, "text/csv", contenido.getBytes(StandardCharsets.UTF_8));
    }

    private MockMultipartHttpServletRequestBuilder importar(String ruta) {
        return (MockMultipartHttpServletRequestBuilder) multipart(ruta).with(csrf());
    }

    @Test
    void unaFilaInvalidaNoGuardaNingunaYReportaLinea() throws Exception {
        long antes = luchadores.count();
        String contenido = CABECERA
                + "Valido Uno,Ágil,100,10,10,10,8,15,25,ok\n"
                + "Invalido,Ágil,0,10,10,10,8,15,25,mal\n";

        mvc.perform(importar("/importar/luchadores").file(csv("luchadores.csv", contenido))
                        .with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/luchadores"))
                .andExpect(flash().attribute("errores", hasItem(containsString("Línea 3"))));

        assertEquals(antes, luchadores.count());
        assertTrue(luchadores.findByNombre("Valido Uno").isEmpty());
        assertTrue(luchadores.findByNombre("Invalido").isEmpty());
    }

    @Test
    void csvValidoImportaTodoYAudita() throws Exception {
        long antes = luchadores.count();
        long auditoriaAntes = auditoria.count();
        String contenido = CABECERA
                + "Kael Vandor,Bruiser,110,13,8,7,9,17,28,Ceniza\n"
                + "Nyra Voss,Ágil,95,11,7,13,7,13,24,Sombras\n";

        mvc.perform(importar("/importar/luchadores").file(csv("luchadores.csv", contenido))
                        .with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/luchadores"))
                .andExpect(flash().attribute("ok", containsString("2 luchadores")));

        assertEquals(antes + 2, luchadores.count());
        assertEquals(auditoriaAntes + 1, auditoria.count());
        Luchador kael = luchadores.findByNombre("Kael Vandor").orElseThrow();
        assertEquals("Bruiser", kael.getEstilo());
        assertEquals(3, kael.getMovimientos().size());
    }

    @Test
    void cabeceraDuplicadaEnBdSeReportaYNoSeGuarda() throws Exception {
        luchadores.save(luchador("Kael Vandor", "Bruiser"));
        long antes = luchadores.count();
        String contenido = CABECERA + "Kael Vandor,Bruiser,100,10,10,10,8,15,25,repetido\n";

        mvc.perform(importar("/importar/luchadores").file(csv("dup.csv", contenido))
                        .with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(flash().attribute("errores", hasItem(containsString("Línea 2"))));

        assertEquals(antes, luchadores.count());
    }

    @Test
    void csvConComillasSinCerrarNoGuarda() throws Exception {
        long antes = luchadores.count();
        String contenido = CABECERA + "\"Sin cerrar,Bruiser,100,10,10,10,8,15,25,x\n";

        mvc.perform(importar("/importar/luchadores").file(csv("roto.csv", contenido))
                        .with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(flash().attribute("errores", hasItem(containsString("comillas"))));

        assertEquals(antes, luchadores.count());
    }

    @Test
    void archivoVacioMuestraError() throws Exception {
        mvc.perform(importar("/importar/luchadores").file(csv("vacio.csv", ""))
                        .with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/luchadores"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void rolNoAutorizadoRecibe403() throws Exception {
        String contenido = CABECERA + "No Autorizado,Ágil,100,10,10,10,8,15,25,x\n";
        mvc.perform(importar("/importar/luchadores").file(csv("x.csv", contenido))
                        .with(user("j@mk.test").roles("JUGADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void importaArenasValidas() throws Exception {
        long antes = arenas.count();
        String contenido = "nombre,descripcion\n"
                + "Coliseo Umbra,Anfiteatro de piedra negra\n"
                + "Foso de Cristal,Plataforma de cristal\n";

        mvc.perform(importar("/importar/arenas").file(csv("arenas.csv", contenido))
                        .with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(redirectedUrl("/arenas"))
                .andExpect(flash().attribute("ok", containsString("2 arenas")));

        assertEquals(antes + 2, arenas.count());
        assertTrue(arenas.findByNombre("Coliseo Umbra").isPresent());
    }

    @Test
    void organizadorImportaTorneoConArenaExistente() throws Exception {
        Arena arena = arenas.save(new Arena("Terraza del Eclipse", "Finales"));
        usuarios.save(new Usuario("Organizador", "org-import@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        String contenido = "nombre,descripcion,formato,fecha_inicio,arena,cupo_max\n"
                + "Copa Importada,Torneo CSV,ROUND_ROBIN,2027-02-01,Terraza del Eclipse,8\n";

        mvc.perform(importar("/importar/torneos").file(csv("torneos.csv", contenido))
                        .with(user("org-import@mk.test").roles("ORGANIZADOR")))
                .andExpect(redirectedUrl("/torneos"))
                .andExpect(flash().attribute("ok", containsString("1 torneos")));

        Torneo t = torneos.findByNombre("Copa Importada").orElseThrow();
        assertEquals(FormatoTorneo.ROUND_ROBIN, t.getFormato());
        assertEquals("Terraza del Eclipse", t.getArena().getNombre());
        assertEquals(8, t.getCupoMax());
        assertEquals(arena.getId(), t.getArena().getId());
    }

    @Test
    void arenaInexistenteEnTorneoReportaErrorYSinGuardar() throws Exception {
        usuarios.save(new Usuario("Organizador", "org-import2@mk.test", encoder.encode("Mk2026!x"), Rol.ORGANIZADOR));
        long antes = torneos.count();
        String contenido = "nombre,descripcion,formato,fecha_inicio,arena,cupo_max\n"
                + "Copa Fantasma,Torneo CSV,ROUND_ROBIN,2027-02-01,Arena Inexistente,8\n";

        mvc.perform(importar("/importar/torneos").file(csv("torneos.csv", contenido))
                        .with(user("org-import2@mk.test").roles("ORGANIZADOR")))
                .andExpect(flash().attribute("errores", hasItem(containsString("no existe"))));

        assertEquals(antes, torneos.count());
    }
}
