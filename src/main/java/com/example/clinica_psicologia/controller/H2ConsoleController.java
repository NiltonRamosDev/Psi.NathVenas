package com.example.clinica_psicologia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class H2ConsoleController {
    
    @GetMapping("/h2-console")
    public String h2Console() {
        return "forward:/h2-console/";
    }
}
