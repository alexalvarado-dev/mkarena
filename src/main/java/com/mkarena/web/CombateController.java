package com.mkarena.web;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** MVC puro: formularios POST -> redirect -> GET con vista Thymeleaf. Sin REST y sin capa Service. */
@Controller
@RequestMapping("/combates")
public class CombateController {
    private final CombateRepository combates;
    private final LuchadorRepository luchadores;
    private final ArenaRepository arenas;
    private final UsuarioRepository usuarios;
    private final TorneoRepository torneos;
    private final InscripcionRepository inscripciones;
    private final AuditoriaRepository auditoria;
    private final TurnoRepository turnos;
    private final EventoCombateRepository eventos;
    private final Random rnd = new Random();

    public CombateController(CombateRepository c, LuchadorRepository l, ArenaRepository a, UsuarioRepository u,
                             TorneoRepository t, InscripcionRepository i, AuditoriaRepository au,
                             TurnoRepository tur, EventoCombateRepository eve) {
        combates = c; luchadores = l; arenas = a; usuarios = u; torneos = t; inscripciones = i;
        auditoria = au; turnos = tur; eventos = eve;
    }

    @GetMapping
    @PreAuthorize("hasRole('JUGADOR')")
    public String mis(Authentication a, Model m) {
        m.addAttribute("combates", combates.findByJugadorEmailOrderByIdDesc(a.getName()));
        return "combates/lista";
    }

    @GetMapping("/nuevo")
    @PreAuthorize("hasRole('JUGADOR')")
    public String nuevo(Authentication a, Model m) {
        m.addAttribute("luchadores", luchadores.findAllConMovimientos());
        m.addAttribute("arenas", arenas.findAllByOrderByNombre());
        m.addAttribute("torneos", inscripciones.torneosDe(a.getName(), EstadoTorneo.ABIERTO));
        return "combates/nuevo";
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasRole('JUGADOR')")
    public String iniciar(@RequestParam(required = false) Long luchadorId,
                          @RequestParam(required = false) Long arenaId,
                          @RequestParam(required = false) Long torneoId,
                          Authentication a, RedirectAttributes f) {
        if (luchadorId == null || arenaId == null) {
            f.addFlashAttribute("error", "Selecciona un luchador y una arena.");
            return "redirect:/combates/nuevo";
        }
        Luchador l = luchadores.findById(luchadorId).orElse(null);
        Arena arena = arenas.findById(arenaId).orElse(null);
        if (l == null || arena == null) {
            f.addFlashAttribute("error", "El luchador o la arena seleccionados no existen.");
            return "redirect:/combates/nuevo";
        }

        Torneo t = null;
        if (torneoId != null) {
            t = torneos.findById(torneoId).orElse(null);
            Usuario j = usuarios.findByEmail(a.getName()).orElseThrow();
            if (t == null || t.getEstado() != EstadoTorneo.ABIERTO
                    || !inscripciones.existsByTorneoIdAndJugadorId(torneoId, j.getId())) {
                f.addFlashAttribute("error", "Debes estar inscrito (por el Organizador) en un torneo abierto.");
                return "redirect:/combates/nuevo";
            }
        }

        // RF-11: el rival del sistema se elige solo entre luchadores con los 3 golpes.
        List<Long> otros = luchadores.findAllConMovimientos().stream()
                .map(Luchador::getId)
                .filter(id -> !id.equals(l.getId()))
                .toList();
        // findById carga el grafo "movimientos" (necesario para validar al rival fuera de la vista).
        Luchador rival = otros.isEmpty() ? null : luchadores.findById(otros.get(rnd.nextInt(otros.size()))).orElse(null);
        try {
            Usuario j = usuarios.findByEmail(a.getName()).orElseThrow();
            Combate c = combates.save(Combate.iniciar(j, l, rival, arena, t));
            auditoria.save(new Auditoria(a.getName(), "INICIAR_COMBATE",
                    "#" + c.getId() + " · " + l.getNombre() + " vs " + rival.getNombre() + " en " + arena.getNombre()));
            return "redirect:/combates/" + c.getId();
        } catch (AccionInvalidaException e) {
            f.addFlashAttribute("error", e.getMessage());
            return "redirect:/combates/nuevo";
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('JUGADOR','MODERADOR','ADMINISTRADOR')")
    public String ver(@PathVariable Long id, Authentication a, Model m) {
        return vistaCombate(id, a, m, "combates/pantalla");
    }

    @GetMapping("/{id}/resultado")
    @PreAuthorize("hasAnyRole('JUGADOR','MODERADOR','ADMINISTRADOR')")
    public String resultado(@PathVariable Long id, Authentication a, Model m) {
        return vistaCombate(id, a, m, "combates/resultado");
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("hasAnyRole('JUGADOR','MODERADOR','ADMINISTRADOR')")
    public String historial(@PathVariable Long id, Authentication a, Model m) {
        return vistaCombate(id, a, m, "combates/historial");
    }

    private String vistaCombate(Long id, Authentication a, Model m, String vista) {
        Combate c = accesible(id, a);
        m.addAttribute("c", c);
        m.addAttribute("turnos", turnos.findByCombateIdOrderByIdAsc(id));
        m.addAttribute("eventos", eventos.findByCombateIdOrderByIdAsc(id));
        m.addAttribute("esDueno", esDueno(c, a));
        m.addAttribute("maxTurnos", Combate.MAX_TURNOS);
        m.addAttribute("energiaMax", Combate.ENERGIA_MAX);
        return vista;
    }

    @PostMapping("/{id}/turnos")
    @Transactional
    @PreAuthorize("hasRole('JUGADOR')")
    public String turno(@PathVariable Long id, @RequestParam Accion accion, Authentication a, RedirectAttributes f) {
        Combate c = propio(id, a);
        try {
            c.jugarTurno(accion, rnd);
            combates.save(c);
            auditoria.save(new Auditoria(a.getName(), "TURNO", "#" + id + " · " + accion));
        } catch (AccionInvalidaException e) {
            f.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/combates/" + id;
    }

    @PostMapping("/{id}/fatality")
    @Transactional
    @PreAuthorize("hasRole('JUGADOR')")
    public String fatality(@PathVariable Long id, Authentication a, RedirectAttributes f) {
        Combate c = propio(id, a);
        try {
            c.ejecutarFatality();
            combates.save(c);
            auditoria.save(new Auditoria(a.getName(), "FATALITY", "#" + id));
            f.addFlashAttribute("ok", "¡FATALITY registrado en el historial!");
            return "redirect:/combates/" + id + "/resultado";
        } catch (AccionInvalidaException e) {
            f.addFlashAttribute("error", e.getMessage());
            return "redirect:/combates/" + id;
        }
    }

    /** Un JUGADOR solo ve sus combates; MODERADOR y ADMINISTRADOR pueden consultar cualquiera. */
    private Combate accesible(Long id, Authentication a) {
        Combate c = combates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (esJugador(a) && !esDueno(c, a))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return c;
    }

    /** Las mutaciones (turno, Fatality) son exclusivas del dueño, incluso para MOD/ADMIN. */
    private Combate propio(Long id, Authentication a) {
        Combate c = combates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!esDueno(c, a)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return c;
    }

    private boolean esJugador(Authentication a) {
        return a.getAuthorities().stream().anyMatch(x -> "ROLE_JUGADOR".equals(x.getAuthority()));
    }

    private boolean esDueno(Combate c, Authentication a) {
        return c.getJugador().getEmail().equals(a.getName());
    }
}
