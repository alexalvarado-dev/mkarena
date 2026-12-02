package com.mkarena.web;
import com.mkarena.domain.*;
import com.mkarena.repo.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Moderación, balance y auditoría. Usa EntityManager + JPQL para las consultas dinámicas. */
@Controller
public class SupervisionController {
    @PersistenceContext private EntityManager em;
    private final CombateRepository combates; private final UsuarioRepository usuarios; private final AuditoriaRepository auditoria;
    public SupervisionController(CombateRepository c, UsuarioRepository u, AuditoriaRepository a) { combates = c; usuarios = u; auditoria = a; }

    @GetMapping("/moderacion") @PreAuthorize("hasRole('MODERADOR')") public String moderacion(Model m) {
        m.addAttribute("combates", combates.findByEstadoNotOrderByIdDesc(EstadoCombate.ANULADO));
        m.addAttribute("jugadores", usuarios.findByRolOrderByNombre(Rol.JUGADOR)); return "moderacion/lista";
    }
    @PostMapping("/moderacion/combates/{id}/anular") @PreAuthorize("hasRole('MODERADOR')") public String anular(@PathVariable Long id, @RequestParam String motivo, Authentication a, RedirectAttributes f) {
        Combate c = combates.findById(id).orElseThrow();
        try { c.anular(motivo); combates.save(c); auditoria.save(new Auditoria(a.getName(), "ANULAR_COMBATE", "#" + id + ": " + motivo)); f.addFlashAttribute("ok", "Combate anulado; el ranking se recalculó."); }
        catch (AccionInvalidaException e) { f.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/moderacion";
    }
    @PostMapping("/moderacion/usuarios/{id}/suspender") @PreAuthorize("hasRole('MODERADOR')") public String suspender(@PathVariable Long id, Authentication a, RedirectAttributes f) {
        Usuario u = usuarios.findById(id).orElseThrow();
        if (u.getRol() != Rol.JUGADOR) { f.addFlashAttribute("error", "Solo se suspenden jugadores."); return "redirect:/moderacion"; }
        u.setActivo(false); usuarios.save(u); auditoria.save(new Auditoria(a.getName(), "SUSPENDER_USUARIO", u.getEmail()));
        f.addFlashAttribute("ok", "Cuenta suspendida."); return "redirect:/moderacion";
    }
    @GetMapping("/balance") @PreAuthorize("hasRole('DISENADOR')") public String balance(Model m) {
        m.addAttribute("filas", em.createQuery("select c.luchador.nombre, sum(case when c.ganadorJugador = true then 1 else 0 end), "
            + "sum(case when c.ganadorJugador = false then 1 else 0 end) from Combate c where c.estado = :e group by c.luchador.nombre order by c.luchador.nombre", Object[].class)
            .setParameter("e", EstadoCombate.FINALIZADO).getResultList());
        return "balance/estadisticas";
    }
    @GetMapping("/auditoria") @PreAuthorize("hasRole('ADMINISTRADOR')") public String auditoria(@RequestParam(required = false) String usuario, @RequestParam(required = false) String accion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta, Model m) {
        StringBuilder q = new StringBuilder("select a from Auditoria a where 1=1");
        if (usuario != null && !usuario.isBlank()) q.append(" and lower(a.usuario) like :u");
        if (accion != null && !accion.isBlank()) q.append(" and a.accion = :acc");
        if (desde != null) q.append(" and a.fecha >= :d");
        if (hasta != null) q.append(" and a.fecha < :h");
        TypedQuery<Auditoria> t = em.createQuery(q + " order by a.fecha desc", Auditoria.class).setMaxResults(200);
        if (usuario != null && !usuario.isBlank()) t.setParameter("u", "%" + usuario.toLowerCase() + "%");
        if (accion != null && !accion.isBlank()) t.setParameter("acc", accion.trim());
        if (desde != null) t.setParameter("d", desde.atStartOfDay());
        if (hasta != null) t.setParameter("h", hasta.plusDays(1).atStartOfDay());
        m.addAttribute("registros", t.getResultList()); return "auditoria/lista";
    }
}
