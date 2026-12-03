package com.mkarena;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mkarena.domain.Rol;
import com.mkarena.domain.Usuario;
import com.mkarena.repo.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

/** REQ-MKA-001/002/006; AC-001.1, AC-002.1 y AC-006.1…006.6. */
@Transactional
class SecurityAccessTest extends PostgresIntegrationTest {

    private static final String CLAVE = "ClaveSegura1";

    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    private Usuario crear(String email, Rol rol) {
        return usuarios.save(new Usuario(rol.name(), email, encoder.encode(CLAVE), rol));
    }

    @Test
    void loginDeLosCincoRolesRedirigeAInicio() throws Exception {
        for (Rol rol : Rol.values()) {
            String email = "login-" + rol.name().toLowerCase() + "@mk.test";
            crear(email, rol);

            mvc.perform(formLogin().user(email).password(CLAVE))
                    .andExpect(authenticated().withUsername(email))
                    .andExpect(redirectedUrl("/"));
        }
    }

    @Test
    void credencialesInvalidasNoInicianSesion() throws Exception {
        String email = "fallo@mk.test";
        crear(email, Rol.JUGADOR);

        mvc.perform(formLogin().user(email).password("incorrecta"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void cuentaInactivaNoIniciaSesion() throws Exception {
        Usuario u = crear("inactivo@mk.test", Rol.JUGADOR);
        u.setActivo(false);
        usuarios.save(u);

        mvc.perform(formLogin().user("inactivo@mk.test").password(CLAVE))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void jugadorNoAccedeAAdministracionNiModeracion() throws Exception {
        mvc.perform(get("/admin/usuarios").with(user("j@mk.test").roles("JUGADOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/moderacion").with(user("j@mk.test").roles("JUGADOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/combates").with(user("j@mk.test").roles("JUGADOR")))
                .andExpect(status().isOk());
        mvc.perform(get("/combates/nuevo").with(user("j@mk.test").roles("JUGADOR")))
                .andExpect(status().isOk());
    }

    @Test
    void administradorAccedeAUsuariosYAuditoriaPeroNoABalance() throws Exception {
        mvc.perform(get("/admin/usuarios").with(user("a@mk.test").roles("ADMINISTRADOR")))
                .andExpect(status().isOk());
        mvc.perform(get("/auditoria").with(user("a@mk.test").roles("ADMINISTRADOR")))
                .andExpect(status().isOk());
        mvc.perform(get("/balance").with(user("a@mk.test").roles("ADMINISTRADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void disenadorAccedeABalancePeroNoAUsuarios() throws Exception {
        mvc.perform(get("/balance").with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(status().isOk());
        mvc.perform(get("/admin/usuarios").with(user("d@mk.test").roles("DISENADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void moderadorAccedeAModeracionPeroNoABalanceNiUsuarios() throws Exception {
        mvc.perform(get("/moderacion").with(user("m@mk.test").roles("MODERADOR")))
                .andExpect(status().isOk());
        mvc.perform(get("/balance").with(user("m@mk.test").roles("MODERADOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/usuarios").with(user("m@mk.test").roles("MODERADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void organizadorNoAccedeAUsuariosNiBalance() throws Exception {
        mvc.perform(get("/admin/usuarios").with(user("o@mk.test").roles("ORGANIZADOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/balance").with(user("o@mk.test").roles("ORGANIZADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void visitanteEsEnviadoAlLoginEnRutasPrivadas() throws Exception {
        mvc.perform(get("/combates"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/admin/usuarios"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
