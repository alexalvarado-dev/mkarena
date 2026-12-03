package com.mkarena.web;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CatalogoController {
    private static final int TAMANO_PAGINA = 10;

    private final LuchadorRepository luchadores;
    private final ArenaRepository arenas;
    private final TorneoRepository torneos;
    private final CombateRepository combates;
    private final AuditoriaRepository auditoria;

    public CatalogoController(LuchadorRepository l, ArenaRepository a, TorneoRepository t,
                              CombateRepository c, AuditoriaRepository au) {
        luchadores = l;
        arenas = a;
        torneos = t;
        combates = c;
        auditoria = au;
    }

    @GetMapping("/luchadores")
    public String listar(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "") String estilo,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model m) {
        int tamano = Math.max(1, Math.min(50, size));
        Pageable pagina = PageRequest.of(Math.max(1, page) - 1, tamano, Sort.by("nombre"));
        String busqueda = q == null ? "" : q.trim();
        String filtro = estilo == null ? "" : estilo.trim();
        Page<Luchador> resultado = filtro.isBlank()
                ? luchadores.findByNombreContainingIgnoreCase(busqueda, pagina)
                : luchadores.findByEstiloIgnoreCaseAndNombreContainingIgnoreCase(filtro, busqueda, pagina);
        m.addAttribute("pagina", resultado);
        m.addAttribute("luchadores", resultado.getContent());
        m.addAttribute("q", busqueda);
        m.addAttribute("estilo", filtro);
        m.addAttribute("estilos", luchadores.findEstilos());
        m.addAttribute("page", resultado.getNumber() + 1);
        m.addAttribute("size", tamano);
        m.addAttribute("totalPaginas", resultado.getTotalPages());
        m.addAttribute("total", resultado.getTotalElements());
        return "luchadores/lista";
    }

    @GetMapping("/luchadores/{id}")
    public String ficha(@PathVariable Long id, Model m) {
        m.addAttribute("l", luchadores.findById(id).orElseThrow());
        m.addAttribute("tipos", new Accion[]{Accion.LIGERO, Accion.FUERTE, Accion.ESPECIAL});
        return "luchadores/ficha";
    }

    @PostMapping("/luchadores")
    @PreAuthorize("hasRole('DISENADOR')")
    public String crear(@RequestParam String nombre,
                        @RequestParam(defaultValue = "Equilibrado") String estilo,
                        @RequestParam int vida,
                        @RequestParam int ataque,
                        @RequestParam int defensa,
                        @RequestParam int velocidad,
                        @RequestParam(defaultValue = "") String descripcion,
                        Authentication a, RedirectAttributes f) {
        if (nombre.isBlank() || vida <= 0 || ataque <= 0 || defensa <= 0 || velocidad <= 0) {
            f.addFlashAttribute("error", "Todos los valores deben ser mayores que 0.");
            return "redirect:/luchadores";
        }
        try {
            Luchador l = luchadores.save(new Luchador(nombre.trim(), estilo, vida, ataque, defensa, velocidad, descripcion));
            auditoria.save(new Auditoria(a.getName(), "CREAR_LUCHADOR", l.getNombre()));
            f.addFlashAttribute("ok", "Luchador creado.");
            return "redirect:/luchadores/" + l.getId();
        } catch (AccionInvalidaException e) {
            f.addFlashAttribute("error", e.getMessage());
            return "redirect:/luchadores";
        } catch (RuntimeException e) {
            f.addFlashAttribute("error", "Ya existe un luchador con ese nombre.");
            return "redirect:/luchadores";
        }
    }

    @PostMapping("/luchadores/{id}/movimientos")
    @PreAuthorize("hasRole('DISENADOR')")
    public String movimiento(@PathVariable Long id, @RequestParam String nombre,
                             @RequestParam Accion tipo, @RequestParam int dano,
                             Authentication a, RedirectAttributes f) {
        Luchador l = luchadores.findById(id).orElseThrow();
        if (nombre.isBlank() || dano <= 0 || tipo == Accion.BLOQUEO) {
            f.addFlashAttribute("error", "Movimiento inválido.");
        } else if (l.movimiento(tipo).isPresent()) {
            f.addFlashAttribute("error", "El luchador ya tiene un movimiento " + tipo + ".");
        } else {
            l.getMovimientos().add(new Movimiento(l, nombre.trim(), tipo, dano));
            luchadores.save(l);
            auditoria.save(new Auditoria(a.getName(), "CREAR_MOVIMIENTO", l.getNombre() + ": " + nombre));
            f.addFlashAttribute("ok", "Movimiento agregado.");
        }
        return "redirect:/luchadores/" + id;
    }

    @GetMapping("/arenas")
    public String arenas(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "1") int page,
                         Model m) {
        Pageable pagina = PageRequest.of(Math.max(1, page) - 1, TAMANO_PAGINA, Sort.by("nombre"));
        String busqueda = q == null ? "" : q.trim();
        Page<Arena> resultado = arenas.findByNombreContainingIgnoreCase(busqueda, pagina);
        m.addAttribute("pagina", resultado);
        m.addAttribute("arenas", resultado.getContent());
        m.addAttribute("q", busqueda);
        m.addAttribute("page", resultado.getNumber() + 1);
        m.addAttribute("totalPaginas", resultado.getTotalPages());
        m.addAttribute("total", resultado.getTotalElements());
        return "arenas/lista";
    }

    @GetMapping("/arenas/{id}")
    public String arena(@PathVariable Long id, Model m) {
        Arena arena = arenas.findById(id).orElseThrow();
        m.addAttribute("a", arena);
        m.addAttribute("torneosArena", torneos.findByArenaIdOrderByFechaInicioAsc(id));
        m.addAttribute("combatesArena",
                combates.findTop10ByArenaIdAndEstadoOrderByIdDesc(id, EstadoCombate.FINALIZADO));
        return "arenas/detalle";
    }

    @PostMapping("/arenas")
    @PreAuthorize("hasRole('DISENADOR')")
    public String crearArena(@RequestParam String nombre,
                             @RequestParam(defaultValue = "") String descripcion,
                             Authentication a, RedirectAttributes f) {
        try {
            arenas.save(new Arena(nombre.trim(), descripcion));
            auditoria.save(new Auditoria(a.getName(), "CREAR_ARENA", nombre));
            f.addFlashAttribute("ok", "Arena creada.");
        } catch (AccionInvalidaException e) {
            f.addFlashAttribute("error", e.getMessage());
        } catch (RuntimeException e) {
            f.addFlashAttribute("error", "Nombre inválido o repetido.");
        }
        return "redirect:/arenas";
    }
}
