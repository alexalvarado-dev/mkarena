package com.mkarena.web;
import com.mkarena.domain.*;
import com.mkarena.repo.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CatalogoController {
    private final LuchadorRepository luchadores; private final ArenaRepository arenas; private final AuditoriaRepository auditoria;
    public CatalogoController(LuchadorRepository l, ArenaRepository a, AuditoriaRepository au) { luchadores = l; arenas = a; auditoria = au; }

    @GetMapping("/luchadores") public String listar(Model m) { m.addAttribute("luchadores", luchadores.findAllByOrderByNombre()); return "luchadores/lista"; }
    @GetMapping("/luchadores/{id}") public String ficha(@PathVariable Long id, Model m) {
        m.addAttribute("l", luchadores.findById(id).orElseThrow()); m.addAttribute("tipos", new Accion[]{Accion.LIGERO, Accion.FUERTE, Accion.ESPECIAL});
        return "luchadores/ficha";
    }
    @PostMapping("/luchadores") @PreAuthorize("hasRole('DISENADOR')") public String crear(@RequestParam String nombre, @RequestParam int vida, @RequestParam int ataque,
            @RequestParam int defensa, @RequestParam int velocidad, @RequestParam(defaultValue = "") String descripcion,
            Authentication a, RedirectAttributes f) {
        if (nombre.isBlank() || vida <= 0 || ataque <= 0 || defensa <= 0 || velocidad <= 0) { f.addFlashAttribute("error", "Todos los valores deben ser mayores que 0."); return "redirect:/luchadores"; }
        try {
            Luchador l = luchadores.save(new Luchador(nombre.trim(), vida, ataque, defensa, velocidad, descripcion));
            auditoria.save(new Auditoria(a.getName(), "CREAR_LUCHADOR", l.getNombre()));
            return "redirect:/luchadores/" + l.getId();
        } catch (Exception e) { f.addFlashAttribute("error", "Ya existe un luchador con ese nombre."); return "redirect:/luchadores"; }
    }
    @PostMapping("/luchadores/{id}/movimientos") @PreAuthorize("hasRole('DISENADOR')") public String movimiento(@PathVariable Long id, @RequestParam String nombre,
            @RequestParam Accion tipo, @RequestParam int dano, Authentication a, RedirectAttributes f) {
        Luchador l = luchadores.findById(id).orElseThrow();
        if (nombre.isBlank() || dano <= 0 || tipo == Accion.BLOQUEO) f.addFlashAttribute("error", "Movimiento inválido.");
        else if (l.movimiento(tipo).isPresent()) f.addFlashAttribute("error", "El luchador ya tiene un movimiento " + tipo + ".");
        else {
            l.getMovimientos().add(new Movimiento(l, nombre.trim(), tipo, dano)); luchadores.save(l);
            auditoria.save(new Auditoria(a.getName(), "CREAR_MOVIMIENTO", l.getNombre() + ": " + nombre));
        }
        return "redirect:/luchadores/" + id;
    }
    @GetMapping("/arenas") public String arenas(Model m) { m.addAttribute("arenas", arenas.findAllByOrderByNombre()); return "arenas/lista"; }
    @PostMapping("/arenas") @PreAuthorize("hasRole('DISENADOR')") public String crearArena(@RequestParam String nombre, @RequestParam(defaultValue = "") String descripcion,
            Authentication a, RedirectAttributes f) {
        try { arenas.save(new Arena(nombre.trim(), descripcion)); auditoria.save(new Auditoria(a.getName(), "CREAR_ARENA", nombre)); }
        catch (Exception e) { f.addFlashAttribute("error", "Nombre inválido o repetido."); }
        return "redirect:/arenas";
    }
}
