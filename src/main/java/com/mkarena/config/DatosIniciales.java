package com.mkarena.config;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Carga datos ficticios de demostración (Ley 1581 de 2012).
 * Activable con APP_SEED=true (app.seed=true). Idempotente: cada catálogo se verifica por separado.
 */
@Configuration
@ConditionalOnProperty(name = "app.seed", havingValue = "true")
public class DatosIniciales {
    @Bean
    CommandLineRunner cargar(UsuarioRepository us, LuchadorRepository ls, ArenaRepository as,
                             TorneoRepository ts, PasswordEncoder pe,
                             @Value("${SEED_ADMIN_PASSWORD:Mk2026!}") String adminPass,
                             @Value("${SEED_JUGADOR_PASSWORD:Mk2026!}") String jugadorPass,
                             @Value("${SEED_DISENADOR_PASSWORD:Mk2026!}") String disenadorPass,
                             @Value("${SEED_ORGANIZADOR_PASSWORD:Mk2026!}") String organizadorPass,
                             @Value("${SEED_MODERADOR_PASSWORD:Mk2026!}") String moderadorPass) {
        return args -> {
            if (us.count() == 0) {
                us.saveAll(List.of(
                        new Usuario("Admin", "admin@mk.test", pe.encode(adminPass), Rol.ADMINISTRADOR),
                        new Usuario("Jugador Uno", "jugador@mk.test", pe.encode(jugadorPass), Rol.JUGADOR),
                        new Usuario("Jugador Dos", "jugador2@mk.test", pe.encode(jugadorPass), Rol.JUGADOR),
                        new Usuario("Diseñadora", "disenador@mk.test", pe.encode(disenadorPass), Rol.DISENADOR),
                        new Usuario("Organizador", "organizador@mk.test", pe.encode(organizadorPass), Rol.ORGANIZADOR),
                        new Usuario("Moderador", "moderador@mk.test", pe.encode(moderadorPass), Rol.MODERADOR)));
            }

            // Torneos de ejemplo con los tres formatos; el script SQL ya los inserta si se importó.
            if (ts.count() == 0) {
                Usuario organizador = us.findByEmail("organizador@mk.test").orElse(null);
                if (organizador != null) {
                    ts.saveAll(List.of(
                            new Torneo("Copa Mortal Kombat · Eliminación simple",
                                    "Eliminación directa: si pierdes, quedas fuera. Cabeceras 1 contra N, 2 contra N-1.",
                                    FormatoTorneo.ELIMINACION_SIMPLE, organizador),
                            new Torneo("Liga de Campeones · Doble eliminación",
                                    "Llaves de ganadores y perdedores: perder una vez no elimina; la gran final puede repetirse.",
                                    FormatoTorneo.DOBLE_ELIMINACION, organizador),
                            new Torneo("Cuadrangular · Todos contra todos",
                                    "Round-robin: todos se enfrentan una vez y se clasifica por puntos (3 por victoria).",
                                    FormatoTorneo.ROUND_ROBIN, organizador)));
                }
            }

            Object[][] datos = {
                    {"Scorpion", 100, 12, 8, 9, "Espectro de fuego"},
                    {"Sub-Zero", 100, 10, 10, 8, "Maestro del hielo"},
                    {"Raiden", 110, 11, 9, 7, "Dios del trueno"},
                    {"Liu Kang", 95, 13, 7, 11, "Campeón shaolin"}};

            if (ls.count() == 0) {
                for (Object[] d : datos) {
                    Luchador l = new Luchador((String) d[0], (int) d[1], (int) d[2], (int) d[3], (int) d[4], (String) d[5]);
                    l.getMovimientos().add(new Movimiento(l, "Golpe rápido", Accion.LIGERO, 8));
                    l.getMovimientos().add(new Movimiento(l, "Golpe pesado", Accion.FUERTE, 15));
                    l.getMovimientos().add(new Movimiento(l, "Especial de " + d[0], Accion.ESPECIAL, 25));
                    ls.save(l);
                }
            } else {
                // Repara catálogos incompletos para que nunca se inicie un combate inválido.
                for (Luchador l : ls.findAllConMovimientos()) {
                    if (!l.movimiento(Accion.LIGERO).isPresent())
                        l.getMovimientos().add(new Movimiento(l, "Golpe rápido", Accion.LIGERO, 8));
                    if (!l.movimiento(Accion.FUERTE).isPresent())
                        l.getMovimientos().add(new Movimiento(l, "Golpe pesado", Accion.FUERTE, 15));
                    if (!l.movimiento(Accion.ESPECIAL).isPresent())
                        l.getMovimientos().add(new Movimiento(l, "Especial de " + l.getNombre(), Accion.ESPECIAL, 25));
                    ls.save(l);
                }
            }

            if (as.count() == 0) {
                as.saveAll(List.of(new Arena("El Templo", "Templo antiguo entre montañas"),
                                   new Arena("La Fosa", "Foso de piedra con lava")));
            }
        };
    }
}
