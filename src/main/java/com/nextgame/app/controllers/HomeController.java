package com.nextgame.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // "" sozinho não casa com "/" de forma confiável — usar "/" explicitamente.
    @GetMapping("/")
    public String index() {
        return "index.html";
    }
}
