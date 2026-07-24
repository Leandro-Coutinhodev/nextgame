package com.nextgame.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ArenaPageController {

    /** Landing pública com listagem/busca de arenas — reaproveita "/" mas também aceita "/arenas". */
    @GetMapping("/arenas")
    public String list() {
        return "index.html";
    }

    /** Detalhe da arena + seleção de horário e reserva. O JS lê o :id da própria URL. */
    @GetMapping("/arena/{id}")
    public String detail() {
        return "/arenas/detail.html";
    }
}
