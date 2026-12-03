package com.mkarena;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mkarena.domain.Rol;
import com.mkarena.domain.Usuario;
import com.mkarena.repo.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

/** REQ-MKA-003/004; AC-003.1 y AC-004.1: alta con BCrypt y activación/desactivación. */
@Transactional
class UsuarioAdminTest extends PostgresIntegrationTest {

    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    @Test
    void administradorCreaUsuarioConBcrypt() throws Exception {
        mvc.perform(post("/admin/usuarios").with(csrf()).with(user("admin@mk.test").roles("ADMINISTRADOR"))
                        .param("nombre", "Nuevo Jugador")
                        .param("email", "Nuevo@Mk.Test")
                        .param("password", "ClaveSegura1")
                        .param("rol", "JUGADOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attribute("ok", containsString("creado")));

        Usuario u = usuarios.findByEmail("nuevo@mk.test").orElseThrow();
        assertEquals(Rol.JUGADOR, u.getRol());
        assertNotEquals("ClaveSegura1", u.getPasswordHash());
        assertTrue(encoder.matches("ClaveSegura1", u.getPasswordHash()));
    }

    @Test
    void correoDuplicadoNoCreaOtroUsuario() throws Exception {
        usuarios.save(new Usuario("Existente", "existe@mk.test", encoder.encode("ClaveSegura1"), Rol.JUGADOR));
        long antes = usuarios.count();

        mvc.perform(post("/admin/usuarios").with(csrf()).with(user("admin@mk.test").roles("ADMINISTRADOR"))
                        .param("nombre", "Otro")
                        .param("email", "existe@mk.test")
                        .param("password", "ClaveSegura1")
                        .param("rol", "JUGADOR"))
                .andExpect(flash().attribute("error", containsString("ya existe")));

        assertEquals(antes, usuarios.count());
    }

    @Test
    void claveCortaNoCreaUsuario() throws Exception {
        long antes = usuarios.count();
        mvc.perform(post("/admin/usuarios").with(csrf()).with(user("admin@mk.test").roles("ADMINISTRADOR"))
                        .param("nombre", "Corto")
                        .param("email", "corto@mk.test")
                        .param("password", "corta")
                        .param("rol", "JUGADOR"))
                .andExpect(flash().attributeExists("error"));

        assertEquals(antes, usuarios.count());
    }

    @Test
    void activarYDesactivarCuentaAlternaElAcceso() throws Exception {
        Usuario u = usuarios.save(new Usuario("Jugador", "toggle@mk.test", encoder.encode("ClaveSegura1"), Rol.JUGADOR));
        Long id = u.getId();

        mvc.perform(post("/admin/usuarios/" + id + "/estado").with(csrf())
                        .with(user("admin@mk.test").roles("ADMINISTRADOR")))
                .andExpect(redirectedUrl("/admin/usuarios"));
        assertFalse(usuarios.findById(id).orElseThrow().isActivo());

        mvc.perform(post("/admin/usuarios/" + id + "/estado").with(csrf())
                        .with(user("admin@mk.test").roles("ADMINISTRADOR")))
                .andExpect(redirectedUrl("/admin/usuarios"));
        assertTrue(usuarios.findById(id).orElseThrow().isActivo());
    }

    @Test
    void administradorNoPuedeDesactivarseASiMismo() throws Exception {
        Usuario admin = usuarios.save(new Usuario("Admin", "admin@mk.test", encoder.encode("ClaveSegura1"), Rol.ADMINISTRADOR));

        mvc.perform(post("/admin/usuarios/" + admin.getId() + "/estado").with(csrf())
                        .with(user("admin@mk.test").roles("ADMINISTRADOR")))
                .andExpect(flash().attribute("error", containsString("ti mismo")));

        assertTrue(usuarios.findById(admin.getId()).orElseThrow().isActivo());
    }

    @Test
    void rolNoAdministradorNoPuedeCrearUsuarios() throws Exception {
        mvc.perform(post("/admin/usuarios").with(csrf()).with(user("d@mk.test").roles("DISENADOR"))
                        .param("nombre", "Intruso").param("email", "intruso@mk.test")
                        .param("password", "ClaveSegura1").param("rol", "JUGADOR"))
                .andExpect(status().isForbidden());
        assertTrue(usuarios.findByEmail("intruso@mk.test").isEmpty());
    }
}
