package com.mkarena.web;

import com.mkarena.domain.EstadoCombate;
import com.mkarena.repo.CombateRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Resumen público de la arena (antes vivía en `/`): ranking y últimos combates. */
@Controller
public class ArenaController {
    private final CombateRepository combates;

    public ArenaController(CombateRepository combates) {
        this.combates = combates;
    }

    @GetMapping("/arena")
    public String resumen(Model m) {
        m.addAttribute("ranking", combates.rankingGeneral(EstadoCombate.FINALIZADO));
        m.addAttribute("finalizados", combates.findTop10ByEstadoOrderByIdDesc(EstadoCombate.FINALIZADO));
        return "arena/resumen";
    }
}
