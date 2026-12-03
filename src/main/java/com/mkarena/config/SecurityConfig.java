package com.mkarena.config;

import com.mkarena.domain.Usuario;
import com.mkarena.repo.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Permisos por ruta (Spring Security) y por método (@PreAuthorize en los controladores). */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository repo) {
        // Tipo explícito en la lambda: evita "Cannot infer type argument(s) for map(...)"
        // cuando el compilador de Eclipse (JDT) no puede inferir Optional<Usuario>.
        return email -> repo.findByEmail(email)
                .map((Usuario u) -> User.withUsername(u.getEmail())
                        .password(u.getPasswordHash())
                        .roles(u.getRol().name())
                        .disabled(!u.isActivo())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(email));
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/webjars/**", "/css/**", "/error",
                        "/", "/arena", "/ranking", "/salud").permitAll()
                .requestMatchers(HttpMethod.GET, "/luchadores/**", "/arenas/**", "/torneos/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/importar/luchadores", "/importar/arenas")
                    .hasAnyRole("DISENADOR", "ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/importar/torneos")
                    .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/luchadores", "/luchadores/*/movimientos", "/arenas")
                    .hasRole("DISENADOR")
                .requestMatchers(HttpMethod.POST, "/torneos", "/torneos/*/inscripciones", "/torneos/*/cerrar")
                    .hasRole("ORGANIZADOR")
                .requestMatchers(HttpMethod.GET,
                        "/combates/{id:[0-9]+}",
                        "/combates/{id:[0-9]+}/resultado",
                        "/combates/{id:[0-9]+}/historial")
                    .hasAnyRole("JUGADOR", "MODERADOR", "ADMINISTRADOR")
                .requestMatchers("/combates/**").hasRole("JUGADOR")
                .requestMatchers("/admin/**", "/auditoria").hasRole("ADMINISTRADOR")
                .requestMatchers("/moderacion/**").hasRole("MODERADOR")
                .requestMatchers("/balance").hasRole("DISENADOR")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?salio"));
        return http.build();
    }
}
