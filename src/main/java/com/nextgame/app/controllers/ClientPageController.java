package com.nextgame.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ClientPageController {

    @GetMapping("/minhas-reservas")
    public String myBookings() {
        return "/cliente/minhas-reservas.html";
    }

    @GetMapping("/checkout/{bookingId}")
    public String checkout() {
        return "/checkout/checkout.html";
    }
}
