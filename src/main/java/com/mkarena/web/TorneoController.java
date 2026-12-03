package com.mkarena.web;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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
    private static final int TAMANO_PAGINA = 10;

    private final TorneoRepository torneos;
    private final InscripcionRepository inscripciones;
    private final UsuarioRepository usuarios;
    private final CombateRepository combates;
    private final ArenaRepository arenas;
    private final AuditoriaRepository auditoria;

    public TorneoController(TorneoRepository t, InscripcionRepository i, UsuarioRepository u,
                            CombateRepository c, ArenaRepository a, AuditoriaRepository au) {
        torneos = t; inscripciones = i; usuarios = u; combates = c; arenas = a; auditoria = au;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String q,
                         @RequestParam(required = false) EstadoTorneo estado,
                         @RequestParam(defaultValue = "1") int page,
                         Model m) {
        Pageable pagina = PageRequest.of(Math.max(1, page) - 1, TAMANO_PAGINA, Sort.by(Sort.Direction.DESC, "id"));
        String busqueda = q == null ? "" : q.trim();
        Page<Torneo> resultado = estado == null
                ? torneos.findByNombreContainingIgnoreCase(busqueda, pagina)
                : torneos.findByEstadoAndNombreContainingIgnoreCase(estado, busqueda, pagina);
        m.addAttribute("pagina", resultado);
        m.addAttribute("torneos", resultado.getContent());
        m.addAttribute("q", busqueda);
        m.addAttribute("estado", estado);
        m.addAttribute("estados", EstadoTorneo.values());
        m.addAttribute("formatos", FormatoTorneo.values());
        m.addAttribute("arenas", arenas.findAllByOrderByNombre());
        m.addAttribute("page", resultado.getNumber() + 1);
        m.addAttribute("totalPaginas", resultado.getTotalPages());
        m.addAttribute("total", resultado.getTotalElements());
        return "torneos/lista";
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public String crear(@RequestParam String nombre,
                        @RequestParam(defaultValue = "ELIMINACION_SIMPLE") FormatoTorneo formato,
                        @RequestParam(required = false) String descripcion,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                        @RequestParam(required = false) Long arenaId,
                        @RequestParam(defaultValue = "16") int cupoMax,
                        Authentication a, RedirectAttributes f) {
        if (nombre == null || nombre.isBlank()) {
            f.addFlashAttribute("error", "El nombre es obligatorio.");
            return "redirect:/torneos";
        }
        if (cupoMax < 2 || cupoMax > 128) {
            f.addFlashAttribute("error", "El cupo debe estar entre 2 y 128.");
            return "redirect:/torneos";
        }
        String detalle = descripcion == null ? "" : descripcion.trim();
        if (detalle.length() > 255) detalle = detalle.substring(0, 255);
        Arena arena = arenaId == null ? null : arenas.findById(arenaId).orElse(null);
        if (arenaId != null && arena == null) {
            f.addFlashAttribute("error", "La arena seleccionada no existe.");
            return "redirect:/torneos";
        }
        Torneo t = torneos.save(new Torneo(nombre.trim(), detalle, formato,
                usuarios.findByEmail(a.getName()).orElseThrow(), fechaInicio, arena, cupoMax));
        auditoria.save(new Auditoria(a.getName(), "CREAR_TORNEO",
                t.getNombre() + " · " + t.getFormato().getEtiqueta()));
        f.addFlashAttribute("ok", "Torneo creado.");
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
        } else if (inscripciones.findByTorneoId(id).size() >= t.getCupoMax()) {
            f.addFlashAttribute("error", "El torneo alcanzó su cupo máximo de " + t.getCupoMax() + ".");
        } else {
            Usuario jugador = usuarios.findById(jugadorId).orElseThrow();
            if (jugador.getRol() != Rol.JUGADOR) {
                f.addFlashAttribute("error", "Solo se pueden inscribir jugadores.");
            } else {
                inscripciones.save(new Inscripcion(t, jugador));
                auditoria.save(new Auditoria(a.getName(), "INSCRIBIR",
                        t.getNombre() + " ← " + jugador.getNombre()));
                f.addFlashAttribute("ok", "Jugador inscrito.");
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
