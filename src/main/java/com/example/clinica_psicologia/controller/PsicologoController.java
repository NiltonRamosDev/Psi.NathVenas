package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Psicologo;
import com.example.clinica_psicologia.service.FileStorageService;
import com.example.clinica_psicologia.service.PsicologoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/psicologos")
public class PsicologoController {

    private final PsicologoService psicologoService;
    private final FileStorageService fileStorageService;

    public PsicologoController(PsicologoService psicologoService, FileStorageService fileStorageService) {
        this.psicologoService = psicologoService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String listar(Model model, @RequestParam(required = false) String busca) {
        List<Psicologo> psicologos;
        if (busca != null && !busca.isEmpty()) {
            psicologos = psicologoService.buscarPorNome(busca);
        } else {
            psicologos = psicologoService.listarTodos();
        }
        model.addAttribute("psicologos", psicologos);
        model.addAttribute("busca", busca);
        return "psicologos/listar";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("psicologo", new Psicologo());
        return "psicologos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Psicologo psicologo = psicologoService.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Psicólogo não encontrado"));
        model.addAttribute("psicologo", psicologo);
        return "psicologos/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute Psicologo psicologo,
                         BindingResult result,
                         @RequestParam(name = "foto", required = false) MultipartFile foto,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        String fotoAtual = null;
        if (psicologo.getId() != null) {
            fotoAtual = psicologoService.buscarPorId(psicologo.getId())
                    .map(Psicologo::getFotoUrl)
                    .orElse(null);
        }

        try {
            fileStorageService.validatePhoto(foto);
        } catch (RuntimeException ex) {
            model.addAttribute("erro", ex.getMessage());
            return "psicologos/form";
        }

        if (result.hasErrors()) {
            return "psicologos/form";
        }

        try {
            if (foto != null && !foto.isEmpty()) {
                psicologo.setFotoUrl(fileStorageService.storePsicologoPhoto(foto));
            } else {
                psicologo.setFotoUrl(fotoAtual);
            }

            psicologoService.salvar(psicologo);
            redirectAttributes.addFlashAttribute("mensagem", "Psicólogo salvo com sucesso!");
            return "redirect:/psicologos";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "psicologos/form";
        }
    }

    @PostMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            psicologoService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Psicólogo deletado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao deletar psicólogo: " + e.getMessage());
        }
        return "redirect:/psicologos";
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        psicologoService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Psicólogo desativado com sucesso!");
        return "redirect:/psicologos";
    }

    @PostMapping("/{id}/ativar")
    public String ativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        psicologoService.ativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Psicólogo ativado com sucesso!");
        return "redirect:/psicologos";
    }
}
