package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {
    
    @Autowired
    private PacienteService pacienteService;
    
    @GetMapping
    public String listar(Model model, @RequestParam(required = false) String busca) {
        List<Paciente> pacientes;
        if (busca != null && !busca.isEmpty()) {
            pacientes = pacienteService.buscarPorTermo(busca);
        } else {
            pacientes = pacienteService.listarTodos();
        }
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("busca", busca);
        return "pacientes/listar";
    }
    
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "pacientes/form";
    }
    
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Paciente paciente = pacienteService.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Paciente não encontrado"));
        model.addAttribute("paciente", paciente);
        return "pacientes/form";
    }
    
    @PostMapping
    public String salvar(@Valid @ModelAttribute Paciente paciente, 
                        BindingResult result, 
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "pacientes/form";
        }
        
        try {
            pacienteService.salvar(paciente);
            redirectAttributes.addFlashAttribute("mensagem", "Paciente salvo com sucesso!");
            return "redirect:/pacientes";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "pacientes/form";
        }
    }
    
    @PostMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            pacienteService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Paciente deletado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao deletar paciente: " + e.getMessage());
        }
        return "redirect:/pacientes";
    }
}
