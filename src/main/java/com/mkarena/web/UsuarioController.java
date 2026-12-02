package com.mkarena.web;
import com.mkarena.domain.*;
import com.mkarena.repo.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller @RequestMapping("/admin/usuarios") @PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioController {
    private final UsuarioRepository usuarios; private final AuditoriaRepository auditoria; private final PasswordEncoder pe;
    public UsuarioController(UsuarioRepository u, AuditoriaRepository a, PasswordEncoder pe) { usuarios = u; auditoria = a; this.pe = pe; }

    @GetMapping public String listar(Model m) {
        m.addAttribute("usuarios", usuarios.findAll()); m.addAttribute("roles", Rol.values()); return "admin/usuarios";
    }
    @PostMapping public String crear(@RequestParam String nombre, @RequestParam String email, @RequestParam String password,
                                     @RequestParam Rol rol, Authentication a, RedirectAttributes f) {
        if (nombre.isBlank() || !email.contains("@") || password.length() < 8) f.addFlashAttribute("error", "Datos inválidos (clave mínimo 8 caracteres).");
        else if (usuarios.existsByEmail(email)) f.addFlashAttribute("error", "Ese correo ya existe.");
        else {
            usuarios.save(new Usuario(nombre.trim(), email.trim().toLowerCase(), pe.encode(password), rol));
            auditoria.save(new Auditoria(a.getName(), "CREAR_USUARIO", email + " (" + rol + ")"));
            f.addFlashAttribute("ok", "Usuario creado.");
        }
        return "redirect:/admin/usuarios";
    }
    @PostMapping("/{id}/estado") public String estado(@PathVariable Long id, Authentication a, RedirectAttributes f) {
        Usuario u = usuarios.findById(id).orElseThrow();
        if (u.getEmail().equals(a.getName())) { f.addFlashAttribute("error", "No puedes desactivarte a ti mismo."); return "redirect:/admin/usuarios"; }
        u.setActivo(!u.isActivo()); usuarios.save(u);
        auditoria.save(new Auditoria(a.getName(), u.isActivo() ? "ACTIVAR_USUARIO" : "DESACTIVAR_USUARIO", u.getEmail()));
        return "redirect:/admin/usuarios";
    }
}
