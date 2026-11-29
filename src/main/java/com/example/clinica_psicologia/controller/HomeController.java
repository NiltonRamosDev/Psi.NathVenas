package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.service.AgendamentoService;
import com.example.clinica_psicologia.service.PacienteService;
import com.example.clinica_psicologia.service.PsicologoService;
import com.example.clinica_psicologia.service.SessaoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PacienteService pacienteService;
    private final PsicologoService psicologoService;
    private final AgendamentoService agendamentoService;
    private final SessaoService sessaoService;

    public HomeController(
            PacienteService pacienteService,
            PsicologoService psicologoService,
            AgendamentoService agendamentoService,
            SessaoService sessaoService) {

        this.pacienteService = pacienteService;
        this.psicologoService = psicologoService;
        this.agendamentoService = agendamentoService;
        this.sessaoService = sessaoService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("titulo", "Dashboard");

        model.addAttribute(
                "totalPacientes",
                pacienteService.contarTodos()
        );

        model.addAttribute(
                "totalPsicologos",
                psicologoService.contarTodos()
        );

        model.addAttribute(
                "totalAgendamentos",
                agendamentoService.contarTodos()
        );

        model.addAttribute(
                "totalSessoes",
                sessaoService.contarTodos()
        );

        model.addAttribute(
                "proximosAgendamentos",
                agendamentoService.buscarProximos()
        );

        return "index";
    }
}
