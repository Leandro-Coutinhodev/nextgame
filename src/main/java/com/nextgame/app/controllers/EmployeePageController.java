package com.nextgame.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EmployeePageController {

    @GetMapping("/funcionario")
    public String dashboard() {
        return "/funcionario/dashboard.html";
    }
}
