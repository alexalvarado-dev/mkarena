package com.mkarena.web;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/torneos")
public class TorneoController {
    private final TorneoRepository torneos;
    private final InscripcionRepository inscripciones;
    private final UsuarioRepository usuarios;
    private final CombateRepository combates;
    private final AuditoriaRepository auditoria;

    public TorneoController(TorneoRepository t, InscripcionRepository i, UsuarioRepository u,
                            CombateRepository c, AuditoriaRepository a) {
        torneos = t; inscripciones = i; usuarios = u; combates = c; auditoria = a;
    }

    @GetMapping
    public String listar(Model m) {
        m.addAttribute("torneos", torneos.findAllByOrderByIdDesc());
        m.addAttribute("formatos", FormatoTorneo.values());
        return "torneos/lista";
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public String crear(@RequestParam String nombre,
                        @RequestParam(defaultValue = "ELIMINACION_SIMPLE") FormatoTorneo formato,
                        @RequestParam(required = false) String descripcion,
                        Authentication a, RedirectAttributes f) {
        if (nombre == null || nombre.isBlank()) {
            f.addFlashAttribute("error", "El nombre es obligatorio.");
            return "redirect:/torneos";
        }
        String detalle = descripcion == null ? "" : descripcion.trim();
        if (detalle.length() > 255) detalle = detalle.substring(0, 255);
        Torneo t = torneos.save(new Torneo(nombre.trim(), detalle, formato,
                usuarios.findByEmail(a.getName()).orElseThrow()));
        auditoria.save(new Auditoria(a.getName(), "CREAR_TORNEO",
                t.getNombre() + " · " + t.getFormato().getEtiqueta()));
        return "redirect:/torneos/" + t.getId();
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model m) {
        Torneo t = torneos.findById(id).orElseThrow();
        List<Inscripcion> inscritos = inscripciones.findByTorneoId(id);
        List<String> nombres = inscritos.stream().map(i -> i.getJugador().getNombre()).toList();
        m.addAttribute("t", t);
        m.addAttribute("inscritos", inscritos);
        m.addAttribute("jugadores", usuarios.findByRolOrderByNombre(Rol.JUGADOR));
        m.addAttribute("ranking", combates.rankingTorneo(EstadoCombate.FINALIZADO, id));
        m.addAttribute("cuadro", t.getFormato().cuadro(nombres));
        m.addAttribute("participantes", nombres.size());
        m.addAttribute("partidosPrevistos", t.getFormato().totalPartidos(nombres.size()));
        return "torneos/detalle";
    }

    @PostMapping("/{id}/inscripciones")
    @Transactional
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public String inscribir(@PathVariable Long id, @RequestParam Long jugadorId,
                            Authentication a, RedirectAttributes f) {
        Torneo t = torneos.findById(id).orElseThrow();
        if (t.getEstado() != EstadoTorneo.ABIERTO) {
            f.addFlashAttribute("error", "El torneo está cerrado.");
        } else if (inscripciones.existsByTorneoIdAndJugadorId(id, jugadorId)) {
            f.addFlashAttribute("error", "El jugador ya está inscrito.");
        } else {
            Usuario jugador = usuarios.findById(jugadorId).orElseThrow();
            if (jugador.getRol() != Rol.JUGADOR) {
                f.addFlashAttribute("error", "Solo se pueden inscribir jugadores.");
            } else {
                inscripciones.save(new Inscripcion(t, jugador));
                auditoria.save(new Auditoria(a.getName(), "INSCRIBIR",
                        t.getNombre() + " ← " + jugador.getNombre()));
            }
        }
        return "redirect:/torneos/" + id;
    }

    @PostMapping("/{id}/cerrar")
    @Transactional
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public String cerrar(@PathVariable Long id, Authentication a) {
        Torneo t = torneos.findById(id).orElseThrow();
        t.setEstado(EstadoTorneo.CERRADO);
        torneos.save(t);
        auditoria.save(new Auditoria(a.getName(), "CERRAR_TORNEO", t.getNombre()));
        return "redirect:/torneos/" + id;
    }
}
