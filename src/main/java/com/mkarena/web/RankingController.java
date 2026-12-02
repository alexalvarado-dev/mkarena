package com.mkarena.web;
import com.mkarena.domain.EstadoCombate;
import com.mkarena.repo.CombateRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Resumen público (visitante/espectador) y ranking general: 3 puntos por victoria, sin anulados. */
@Controller
public class RankingController {
    private final CombateRepository combates;
    public RankingController(CombateRepository combates) { this.combates = combates; }

    @GetMapping({"/", "/ranking"})
    public String resumen(Model m) {
        m.addAttribute("ranking", combates.rankingGeneral(EstadoCombate.FINALIZADO));
        m.addAttribute("finalizados", combates.findTop10ByEstadoOrderByIdDesc(EstadoCombate.FINALIZADO));
        return "inicio";
    }
}
