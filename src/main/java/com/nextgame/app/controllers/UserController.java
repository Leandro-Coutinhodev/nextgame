package com.nextgame.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserController {

    @GetMapping("/cadastro")
    public String index() {
        return "/cadastro/cadastro.html";
    }

    // Mesma tela — o JS detecta a rota e abre a aba "Tenho arena"
    @GetMapping("/cadastro-arena")
    public String cadastroArena() {
        return "/cadastro/cadastro.html";
    }
}
