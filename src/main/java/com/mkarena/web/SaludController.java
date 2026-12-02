package com.mkarena.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Health check MVC público para Render (sin REST/@ResponseBody). */
@Controller
public class SaludController {

    @GetMapping("/salud")
    public String salud() {
        return "salud";
    }
}
