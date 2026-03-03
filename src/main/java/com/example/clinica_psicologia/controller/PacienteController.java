package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.service.FileStorageService;
import com.example.clinica_psicologia.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;
    private final FileStorageService fileStorageService;

    public PacienteController(PacienteService pacienteService, FileStorageService fileStorageService) {
        this.pacienteService = pacienteService;
        this.fileStorageService = fileStorageService;
    }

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
                .orElseThrow(() -> new RuntimeException("Paciente nao encontrado"));
        model.addAttribute("paciente", paciente);
        return "pacientes/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute Paciente paciente,
                         BindingResult result,
                         @RequestParam(name = "foto", required = false) MultipartFile foto,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        String fotoAtual = null;
        if (paciente.getId() != null) {
            fotoAtual = pacienteService.buscarPorId(paciente.getId())
                    .map(Paciente::getFotoUrl)
                    .orElse(null);
        }

        try {
            fileStorageService.validatePhoto(foto);
        } catch (RuntimeException ex) {
            model.addAttribute("erro", ex.getMessage());
            return "pacientes/form";
        }

        if (result.hasErrors()) {
            return "pacientes/form";
        }

        try {
            if (foto != null && !foto.isEmpty()) {
                paciente.setFotoUrl(fileStorageService.storePacientePhoto(foto));
            } else {
                paciente.setFotoUrl(fotoAtual);
            }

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
