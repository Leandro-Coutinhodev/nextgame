package com.nextgame.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OwnerPageController {

    @GetMapping("/dono")
    public String dashboard() {
        return "/dono/dashboard.html";
    }

    @GetMapping("/dono/nova-arena")
    public String novaArena() {
        return "/dono/nova-arena.html";
    }
}
