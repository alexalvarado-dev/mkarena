package com.mkarena.web;

import com.mkarena.csv.CsvException;
import com.mkarena.csv.CsvFile;
import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Importación CSV por formularios MVC. Valida todas las filas y aplica todo o nada.
 * No hay capa Service: el controlador transaccional usa el parser puro y los validadores de entidad.
 */
@Controller
@RequestMapping("/importar")
public class CsvImportController {
    private final LuchadorRepository luchadores;
    private final ArenaRepository arenas;
    private final TorneoRepository torneos;
    private final UsuarioRepository usuarios;
    private final AuditoriaRepository auditoria;

    public CsvImportController(LuchadorRepository l, ArenaRepository a, TorneoRepository t,
                               UsuarioRepository u, AuditoriaRepository au) {
        luchadores = l;
        arenas = a;
        torneos = t;
        usuarios = u;
        auditoria = au;
    }

    @PostMapping("/luchadores")
    @Transactional
    @PreAuthorize("hasAnyRole('DISENADOR','ADMINISTRADOR')")
    public String luchadores(@RequestParam("archivo") MultipartFile archivo,
                             Authentication a, RedirectAttributes f) {
        if (archivo == null || archivo.isEmpty()) {
            f.addFlashAttribute("error", "Selecciona un archivo CSV.");
            return "redirect:/luchadores";
        }
        List<String> errores = new ArrayList<>();
        List<Luchador> nuevos = new ArrayList<>();
        try {
            List<List<String>> filas = CsvFile.leer(archivo.getInputStream());
            int offset = conCabecera(filas) ? 2 : 1;
            Set<String> nombres = new HashSet<>();
            List<List<String>> datos = CsvFile.sinCabecera(filas);
            for (int i = 0; i < datos.size(); i++) {
                try {
                    Luchador l = Luchador.desdeCsv(datos.get(i));
                    String clave = l.getNombre().toLowerCase();
                    if (!nombres.add(clave) || luchadores.findByNombre(l.getNombre()).isPresent()) {
                        throw new AccionInvalidaException("Ya existe un luchador con el nombre " + l.getNombre() + ".");
                    }
                    nuevos.add(l);
                } catch (AccionInvalidaException e) {
                    errores.add("Línea " + (i + offset) + ": " + e.getMessage());
                }
            }
        } catch (CsvException e) {
            errores.add((e.getLinea() > 0 ? "Línea " + e.getLinea() + ": " : "") + e.getMessage());
        } catch (IOException e) {
            errores.add("No se pudo leer el archivo.");
        }
        return guardar(nuevos, errores, "luchadores", "IMPORTAR_LUCHADORES", "/luchadores", a, f);
    }

    @PostMapping("/arenas")
    @Transactional
    @PreAuthorize("hasAnyRole('DISENADOR','ADMINISTRADOR')")
    public String arenas(@RequestParam("archivo") MultipartFile archivo,
                         Authentication a, RedirectAttributes f) {
        if (archivo == null || archivo.isEmpty()) {
            f.addFlashAttribute("error", "Selecciona un archivo CSV.");
            return "redirect:/arenas";
        }
        List<String> errores = new ArrayList<>();
        List<Arena> nuevas = new ArrayList<>();
        try {
            List<List<String>> filas = CsvFile.leer(archivo.getInputStream());
            int offset = conCabecera(filas) ? 2 : 1;
            Set<String> nombres = new HashSet<>();
            List<List<String>> datos = CsvFile.sinCabecera(filas);
            for (int i = 0; i < datos.size(); i++) {
                try {
                    Arena arena = Arena.desdeCsv(datos.get(i));
                    String clave = arena.getNombre().toLowerCase();
                    if (!nombres.add(clave) || arenas.findByNombre(arena.getNombre()).isPresent()) {
                        throw new AccionInvalidaException("Ya existe una arena con el nombre " + arena.getNombre() + ".");
                    }
                    nuevas.add(arena);
                } catch (AccionInvalidaException e) {
                    errores.add("Línea " + (i + offset) + ": " + e.getMessage());
                }
            }
        } catch (CsvException e) {
            errores.add((e.getLinea() > 0 ? "Línea " + e.getLinea() + ": " : "") + e.getMessage());
        } catch (IOException e) {
            errores.add("No se pudo leer el archivo.");
        }
        return guardar(nuevas, errores, "arenas", "IMPORTAR_ARENAS", "/arenas", a, f);
    }

    @PostMapping("/torneos")
    @Transactional
    @PreAuthorize("hasAnyRole('ORGANIZADOR','ADMINISTRADOR')")
    public String torneos(@RequestParam("archivo") MultipartFile archivo,
                          Authentication a, RedirectAttributes f) {
        if (archivo == null || archivo.isEmpty()) {
            f.addFlashAttribute("error", "Selecciona un archivo CSV.");
            return "redirect:/torneos";
        }
        List<String> errores = new ArrayList<>();
        List<Torneo> nuevos = new ArrayList<>();
        Usuario organizador = usuarios.findByEmail(a.getName()).orElseThrow();
        try {
            List<List<String>> filas = CsvFile.leer(archivo.getInputStream());
            int offset = conCabecera(filas) ? 2 : 1;
            Set<String> nombres = new HashSet<>();
            List<List<String>> datos = CsvFile.sinCabecera(filas);
            for (int i = 0; i < datos.size(); i++) {
                try {
                    List<String> fila = datos.get(i);
                    String nombreArena = fila.size() > 4 && fila.get(4) != null ? fila.get(4).trim() : "";
                    Arena arena = nombreArena.isBlank() ? null : arenas.findByNombre(nombreArena).orElse(null);
                    if (arena == null && !nombreArena.isBlank()) {
                        throw new AccionInvalidaException("La arena " + nombreArena + " no existe.");
                    }
                    Torneo t = Torneo.desdeCsv(fila, arena, organizador);
                    String clave = t.getNombre().toLowerCase();
                    if (!nombres.add(clave) || torneos.findByNombre(t.getNombre()).isPresent()) {
                        throw new AccionInvalidaException("Ya existe un torneo con el nombre " + t.getNombre() + ".");
                    }
                    nuevos.add(t);
                } catch (AccionInvalidaException e) {
                    errores.add("Línea " + (i + offset) + ": " + e.getMessage());
                }
            }
        } catch (CsvException e) {
            errores.add((e.getLinea() > 0 ? "Línea " + e.getLinea() + ": " : "") + e.getMessage());
        } catch (IOException e) {
            errores.add("No se pudo leer el archivo.");
        }
        return guardar(nuevos, errores, "torneos", "IMPORTAR_TORNEOS", "/torneos", a, f);
    }

    private String guardar(List<?> nuevos, List<String> errores, String etiqueta, String accion,
                           String destino, Authentication a, RedirectAttributes f) {
        if (!errores.isEmpty()) {
            f.addFlashAttribute("errores", errores);
            return "redirect:" + destino;
        }
        if (nuevos.isEmpty()) {
            f.addFlashAttribute("error", "El archivo no contiene filas de datos.");
            return "redirect:" + destino;
        }
        if (nuevos.get(0) instanceof Luchador) {
            luchadores.saveAll(nuevos.stream().map(Luchador.class::cast).toList());
        } else if (nuevos.get(0) instanceof Arena) {
            arenas.saveAll(nuevos.stream().map(Arena.class::cast).toList());
        } else if (nuevos.get(0) instanceof Torneo) {
            torneos.saveAll(nuevos.stream().map(Torneo.class::cast).toList());
        }
        auditoria.save(new Auditoria(a.getName(), accion, nuevos.size() + " " + etiqueta + " importados"));
        f.addFlashAttribute("ok", "Importación completada: " + nuevos.size() + " " + etiqueta + ".");
        return "redirect:" + destino;
    }

    private boolean conCabecera(List<List<String>> filas) {
        return !filas.isEmpty() && !filas.get(0).isEmpty()
                && "nombre".equalsIgnoreCase(filas.get(0).get(0).trim());
    }
}
