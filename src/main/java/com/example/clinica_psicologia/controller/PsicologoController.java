package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Psicologo;
import com.example.clinica_psicologia.service.PsicologoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/psicologos")
public class PsicologoController {
    
    @Autowired
    private PsicologoService psicologoService;
    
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
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "psicologos/form";
        }
        
        try {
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
