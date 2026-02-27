package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Agendamento.StatusAgendamento;
import com.example.clinica_psicologia.service.AgendamentoService;
import com.example.clinica_psicologia.service.PacienteService;
import com.example.clinica_psicologia.service.PsicologoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/agendamentos")
public class AgendamentoController {
    
    @Autowired
    private AgendamentoService agendamentoService;
    
    @Autowired
    private PacienteService pacienteService;
    
    @Autowired
    private PsicologoService psicologoService;
    
    @GetMapping
    public String listar(Model model, 
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        List<Agendamento> agendamentos;
        
        if (dataInicio != null && dataFim != null) {
            LocalDateTime inicio = dataInicio.atStartOfDay();
            LocalDateTime fim = dataFim.atTime(LocalTime.MAX);
            agendamentos = agendamentoService.buscarPorPeriodo(inicio, fim);
        } else {
            agendamentos = agendamentoService.listarTodos();
        }
        
        model.addAttribute("agendamentos", agendamentos != null ? agendamentos : List.of());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "agendamentos/listar";
    }
    
    @GetMapping("/novo")
    public String novo(Model model) {
        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0));
        model.addAttribute("agendamento", agendamento);
        model.addAttribute("pacientes", pacienteService.listarTodos());
        model.addAttribute("psicologos", psicologoService.listarAtivos());
        model.addAttribute("statusList", StatusAgendamento.values());
        return "agendamentos/form";
    }
    
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Agendamento agendamento = agendamentoService.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Agendamento não encontrado"));
        model.addAttribute("agendamento", agendamento);
        model.addAttribute("pacientes", pacienteService.listarTodos());
        model.addAttribute("psicologos", psicologoService.listarAtivos());
        model.addAttribute("statusList", StatusAgendamento.values());
        return "agendamentos/form";
    }
    
    @PostMapping
    public String salvar(@Valid @ModelAttribute("agendamento") Agendamento agendamento, 
                        BindingResult result, 
                        Model model,
                        RedirectAttributes redirectAttributes) {
        
        // Repopula os dropdowns em caso de erro de validação
        if (result.hasErrors()) {
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("psicologos", psicologoService.listarAtivos());
            model.addAttribute("statusList", StatusAgendamento.values());
            return "agendamentos/form";
        }
        
        try {
            // Lógica para reassociar as entidades completas antes de salvar
            if (agendamento.getPaciente() != null && agendamento.getPaciente().getId() != null) {
                pacienteService.buscarPorId(agendamento.getPaciente().getId())
                    .ifPresent(agendamento::setPaciente);
            }
            if (agendamento.getPsicologo() != null && agendamento.getPsicologo().getId() != null) {
                psicologoService.buscarPorId(agendamento.getPsicologo().getId())
                    .ifPresent(agendamento::setPsicologo);
            }

            agendamentoService.salvar(agendamento);
            redirectAttributes.addFlashAttribute("mensagem", "Agendamento salvo com sucesso!");
            return "redirect:/agendamentos";

        } catch (Exception e) {
            model.addAttribute("erro", "Erro ao salvar o agendamento: " + e.getMessage());
            // Garante que o objeto agendamento no modelo é o mesmo que o usuário tentou submeter
            model.addAttribute("agendamento", agendamento); 
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("psicologos", psicologoService.listarAtivos());
            model.addAttribute("statusList", StatusAgendamento.values());
            return "agendamentos/form";
        }
    }
    
    @PostMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            agendamentoService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Agendamento deletado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao deletar agendamento: " + e.getMessage());
        }
        return "redirect:/agendamentos";
    }
    
    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        agendamentoService.confirmar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Agendamento confirmado!");
        return "redirect:/agendamentos";
    }
    
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        agendamentoService.cancelar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Agendamento cancelado!");
        return "redirect:/agendamentos";
    }

    @RestController
    @RequestMapping("/api/agendamentos")
    public class AgendamentoApiController {
        
        @Autowired
        private AgendamentoService agendamentoService;
        
        @GetMapping("/{id}")
        public ResponseEntity<Agendamento> buscarPorId(@PathVariable Long id) {
            return agendamentoService.buscarPorId(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }
    }    
}
