package com.mkarena.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Conserva `/ranking` como alias de `/arena` para no romper enlaces existentes. */
@Controller
public class RankingController {

    @GetMapping("/ranking")
    public String alias() {
        return "forward:/arena";
    }
}
