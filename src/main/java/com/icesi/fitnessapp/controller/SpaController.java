package com.icesi.fitnessapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/spa", "/spa/"})
    public String spaRoot() {
        return "redirect:/spa/login";
    }
}
