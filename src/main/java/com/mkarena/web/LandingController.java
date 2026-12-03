package com.mkarena.web;

import com.mkarena.domain.*;
import com.mkarena.repo.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Landing pública: 8 secciones con datos reales y estados vacíos.
 * No hay capa Service: el controlador orquesta consultas de solo lectura.
 */
@Controller
public class LandingController {
    private final LuchadorRepository luchadores;
    private final ArenaRepository arenas;
    private final TorneoRepository torneos;
    private final CombateRepository combates;
    private final InscripcionRepository inscripciones;

    public LandingController(LuchadorRepository l, ArenaRepository a, TorneoRepository t,
                             CombateRepository c, InscripcionRepository i) {
        luchadores = l;
        arenas = a;
        torneos = t;
        combates = c;
        inscripciones = i;
    }

    @GetMapping("/")
    public String inicio(Model m) {
        m.addAttribute("stats", new LandingStats(
                luchadores.count(),
                arenas.count(),
                torneos.countByEstado(EstadoTorneo.ABIERTO),
                combates.countByEstado(EstadoCombate.FINALIZADO)));
        m.addAttribute("destacados", luchadores.destacados());
        List<Torneo> proximos = torneos.findProximos(EstadoTorneo.ABIERTO, LocalDate.now(), PageRequest.of(0, 5));
        m.addAttribute("proximos", proximos);
        m.addAttribute("cupos", cuposOcupados(proximos));
        m.addAttribute("top5", combates.rankingGeneral(EstadoCombate.FINALIZADO, PageRequest.of(0, 5)));
        m.addAttribute("ultimos", combates.findTop5ByEstadoOrderByIdDesc(EstadoCombate.FINALIZADO));
        m.addAttribute("roles", Rol.values());
        return "inicio";
    }

    /** Cupos ocupados por torneo, en una sola consulta para los torneos que muestra la landing. */
    private Map<Long, Integer> cuposOcupados(List<Torneo> proximos) {
        Map<Long, Integer> cupos = new HashMap<>();
        if (proximos.isEmpty()) return cupos;
        List<Long> ids = proximos.stream().map(Torneo::getId).toList();
        for (Object[] fila : inscripciones.contarPorTorneos(ids)) {
            cupos.put((Long) fila[0], ((Number) fila[1]).intValue());
        }
        return cupos;
    }
}
