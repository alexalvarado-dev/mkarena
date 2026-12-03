package com.mkarena.config;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Carga datos ficticios de demostración (Ley 1581 de 2012).
 * Activable con APP_SEED=true (app.seed=true). Idempotente por clave natural: email o nombre.
 * Todos los nombres, arenas y torneos son originales; no se usan franquicias.
 */
@Configuration
@ConditionalOnProperty(name = "app.seed", havingValue = "true")
public class DatosIniciales {

    private record DatosLuchador(String nombre, String estilo, int vida, int ataque, int defensa,
                                 int velocidad, int ligero, int fuerte, int especial, String descripcion) { }

    private static final List<DatosLuchador> LUCHADORES = List.of(
            new DatosLuchador("Kael Vandor", "Bruiser", 110, 13, 8, 7, 9, 17, 28,
                    "Forjado entre ceniza y hierro; avanza sin retroceder."),
            new DatosLuchador("Nyra Voss", "Ágil", 95, 11, 7, 13, 7, 13, 24,
                    "Danza entre sombras y golpea antes de ser vista."),
            new DatosLuchador("Orin Tal", "Defensivo", 120, 9, 12, 6, 7, 14, 22,
                    "Guardián de marea; resiste y contraataca."),
            new DatosLuchador("Sera Ilyan", "Técnico", 100, 12, 9, 10, 8, 15, 26,
                    "Precisión solar en cada movimiento."),
            new DatosLuchador("Drak Morn", "Bruiser", 115, 14, 7, 6, 10, 18, 30,
                    "Puño de basalto y paso lento, pero implacable."),
            new DatosLuchador("Iria Nok", "Ágil", 92, 10, 8, 14, 6, 12, 23,
                    "Filo de niebla: esquiva y corta en el mismo aliento."),
            new DatosLuchador("Tavo Rehn", "Defensivo", 125, 8, 13, 5, 6, 13, 21,
                    "Muro de hierro que convierte cada golpe en una lección."),
            new DatosLuchador("Elya Sur", "Técnico", 98, 11, 10, 11, 7, 14, 25,
                    "Pulso de cristal; calcula el ángulo exacto del impacto."));

    private static final String[][] ARENAS = {
            {"Coliseo Umbra", "Anfiteatro de piedra negra bajo luces de eclipse."},
            {"Foso de Cristal", "Plataforma de cristal sobre una fosa profunda."},
            {"Terraza del Eclipse", "Terraza abierta al cielo, reservada para finales."}};

    private static final String[][] TORNEOS = {
            {"Copa Ascenso", "Round-robin: todos se enfrentan una vez y clasifica quien más puntos sume.",
                    "ROUND_ROBIN", "7", "0", "16"},
            {"Reto de las Cenizas", "Eliminación directa: perder una vez deja fuera del torneo.",
                    "ELIMINACION_SIMPLE", "14", "1", "8"},
            {"Liga del Eclipse", "Doble eliminación con llave de ganadores y de perdedores.",
                    "DOBLE_ELIMINACION", "-10", "2", "16"}};

    private static final String[] JUGADORES = {
            "Jugador Uno", "Jugador Dos", "Jugador Tres", "Jugador Cuatro",
            "Jugador Cinco", "Jugador Seis", "Jugador Siete", "Jugador Ocho",
            "Jugador Nueve", "Jugador Diez", "Jugador Once", "Jugador Doce"};

    @Bean
    CommandLineRunner cargar(UsuarioRepository us, LuchadorRepository ls, ArenaRepository as,
                             TorneoRepository ts, InscripcionRepository ins, CombateRepository cs,
                             PasswordEncoder pe,
                             @Value("${SEED_ADMIN_PASSWORD:Mk2026!}") String adminPass,
                             @Value("${SEED_JUGADOR_PASSWORD:Mk2026!}") String jugadorPass,
                             @Value("${SEED_DISENADOR_PASSWORD:Mk2026!}") String disenadorPass,
                             @Value("${SEED_ORGANIZADOR_PASSWORD:Mk2026!}") String organizadorPass,
                             @Value("${SEED_MODERADOR_PASSWORD:Mk2026!}") String moderadorPass) {
        return args -> {
            crearUsuarios(us, pe, adminPass, jugadorPass, disenadorPass, organizadorPass, moderadorPass);
            List<Arena> arenas = crearArenas(as);
            List<Luchador> luchadores = crearLuchadores(ls);
            List<Torneo> torneos = crearTorneos(ts, us, arenas);
            List<Usuario> jugadores = us.findByRolOrderByNombre(Rol.JUGADOR);
            inscribir(ins, torneos, jugadores);
            sembrarCombates(cs, jugadores, luchadores, arenas, torneos);
        };
    }

    private void crearUsuarios(UsuarioRepository us, PasswordEncoder pe, String adminPass, String jugadorPass,
                               String disenadorPass, String organizadorPass, String moderadorPass) {
        guardarUsuario(us, pe, "Admin", "admin@mk.test", adminPass, Rol.ADMINISTRADOR);
        for (int i = 0; i < JUGADORES.length; i++) {
            String email = i == 0 ? "jugador@mk.test" : "jugador" + (i + 1) + "@mk.test";
            guardarUsuario(us, pe, JUGADORES[i], email, jugadorPass, Rol.JUGADOR);
        }
        guardarUsuario(us, pe, "Diseñadora", "disenador@mk.test", disenadorPass, Rol.DISENADOR);
        guardarUsuario(us, pe, "Organizador", "organizador@mk.test", organizadorPass, Rol.ORGANIZADOR);
        guardarUsuario(us, pe, "Moderador", "moderador@mk.test", moderadorPass, Rol.MODERADOR);
    }

    private void guardarUsuario(UsuarioRepository us, PasswordEncoder pe, String nombre, String email,
                                String password, Rol rol) {
        if (!us.existsByEmail(email)) {
            us.save(new Usuario(nombre, email, pe.encode(password), rol));
        }
    }

    private List<Arena> crearArenas(ArenaRepository as) {
        for (String[] a : ARENAS) {
            if (as.findByNombre(a[0]).isEmpty()) {
                as.save(new Arena(a[0], a[1]));
            }
        }
        return as.findAllByOrderByNombre();
    }

    private List<Luchador> crearLuchadores(LuchadorRepository ls) {
        Map<String, Luchador> existentes = ls.findAllConMovimientos().stream()
                .collect(Collectors.toMap(Luchador::getNombre, l -> l, (a, b) -> a));
        for (DatosLuchador d : LUCHADORES) {
            Luchador l = existentes.get(d.nombre());
            if (l == null) {
                l = new Luchador(d.nombre(), d.estilo(), d.vida(), d.ataque(), d.defensa(), d.velocidad(), d.descripcion());
                l.getMovimientos().add(new Movimiento(l, "Golpe rápido", Accion.LIGERO, d.ligero()));
                l.getMovimientos().add(new Movimiento(l, "Golpe pesado", Accion.FUERTE, d.fuerte()));
                l.getMovimientos().add(new Movimiento(l, "Especial de " + d.nombre().split(" ")[0], Accion.ESPECIAL, d.especial()));
                ls.save(l);
            } else {
                repararMovimientos(l);
                l.setEstilo(d.estilo());
                ls.save(l);
            }
        }
        return ls.findAllConMovimientos();
    }

    private void repararMovimientos(Luchador l) {
        if (l.movimiento(Accion.LIGERO).isEmpty())
            l.getMovimientos().add(new Movimiento(l, "Golpe rápido", Accion.LIGERO, 8));
        if (l.movimiento(Accion.FUERTE).isEmpty())
            l.getMovimientos().add(new Movimiento(l, "Golpe pesado", Accion.FUERTE, 15));
        if (l.movimiento(Accion.ESPECIAL).isEmpty())
            l.getMovimientos().add(new Movimiento(l, "Especial de " + l.getNombre().split(" ")[0], Accion.ESPECIAL, 25));
    }

    private List<Torneo> crearTorneos(TorneoRepository ts, UsuarioRepository us, List<Arena> arenas) {
        Usuario organizador = us.findByEmail("organizador@mk.test").orElse(null);
        if (organizador == null || arenas.isEmpty()) return ts.findAllByOrderByIdDesc();
        for (String[] t : TORNEOS) {
            if (ts.findByNombre(t[0]).isEmpty()) {
                int dias = Integer.parseInt(t[3]);
                int indiceArena = Math.min(Integer.parseInt(t[4]), arenas.size() - 1);
                Torneo torneo = new Torneo(t[0], t[1], FormatoTorneo.valueOf(t[2]), organizador,
                        LocalDate.now().plusDays(dias), arenas.get(Math.max(0, indiceArena)),
                        Integer.parseInt(t[5]));
                if ("Liga del Eclipse".equals(t[0])) torneo.setEstado(EstadoTorneo.CERRADO);
                ts.save(torneo);
            }
        }
        return ts.findAllByOrderByIdDesc();
    }

    private void inscribir(InscripcionRepository ins, List<Torneo> torneos, List<Usuario> jugadores) {
        if (jugadores.isEmpty()) return;
        for (Torneo t : torneos) {
            // Un torneo cerrado es histórico: no se le agregan inscripciones nuevas.
            if (t.getEstado() != EstadoTorneo.ABIERTO) continue;
            int limite = Math.min(t.getCupoMax(), jugadores.size());
            for (int i = 0; i < limite; i++) {
                Usuario j = jugadores.get(i);
                if (!ins.existsByTorneoIdAndJugadorId(t.getId(), j.getId())) {
                    ins.save(new Inscripcion(t, j));
                }
            }
        }
    }

    private void sembrarCombates(CombateRepository cs, List<Usuario> jugadores, List<Luchador> luchadores,
                                 List<Arena> arenas, List<Torneo> torneos) {
        if (cs.count() > 0 || jugadores.size() < 2 || luchadores.size() < 2 || arenas.isEmpty()) return;
        Random rnd = new Random(20261202L);
        // Solo los torneos abiertos reciben combates; los cerrados son historial del torneo.
        List<Torneo> abiertos = torneos.stream().filter(t -> t.getEstado() == EstadoTorneo.ABIERTO).toList();
        Torneo abiertoA = abiertos.isEmpty() ? null : abiertos.get(0);
        Torneo abiertoB = abiertos.size() > 1 ? abiertos.get(1) : null;
        for (int i = 0; i < 30; i++) {
            Usuario jugador = jugadores.get(rnd.nextInt(jugadores.size()));
            int indice = rnd.nextInt(luchadores.size());
            Luchador l = luchadores.get(indice);
            int indiceRival = (indice + 1 + rnd.nextInt(luchadores.size() - 1)) % luchadores.size();
            Luchador oponente = luchadores.get(indiceRival);
            Arena arena = arenas.get(rnd.nextInt(arenas.size()));
            Torneo torneo = i % 3 == 0 ? abiertoA : i % 3 == 1 ? abiertoB : null;
            Combate c = Combate.iniciar(jugador, l, oponente, arena, torneo);
            int guardia = 0;
            while (c.getEstado() == EstadoCombate.EN_CURSO && guardia++ < 100) {
                c.jugarTurno(accion(rnd, c), rnd);
            }
            cs.save(c);
        }
    }

    private Accion accion(Random rnd, Combate c) {
        int r = rnd.nextInt(100);
        if (r < 35) return Accion.LIGERO;
        if (r < 60) return Accion.FUERTE;
        if (r < 80) return Accion.BLOQUEO;
        return c.getEnergiaJugador() >= Combate.COSTO_ESPECIAL ? Accion.ESPECIAL : Accion.LIGERO;
    }
}
