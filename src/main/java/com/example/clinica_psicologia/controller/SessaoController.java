package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Sessao;
import com.example.clinica_psicologia.service.AgendamentoService;
import com.example.clinica_psicologia.service.PacienteService;
import com.example.clinica_psicologia.service.PsicologoService;
import com.example.clinica_psicologia.service.SessaoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/sessoes")
public class SessaoController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SessaoController.class);

    @Autowired
    private SessaoService sessaoService;
    
    @Autowired
    private PacienteService pacienteService;
    
    @Autowired
    private PsicologoService psicologoService;
    
    @Autowired
    @Lazy
    private AgendamentoService agendamentoService;

    @GetMapping
    public String listar(Model model,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        List<Sessao> sessoes;

        if (dataInicio != null) {
            LocalDate dataFinalEfetiva = (dataFim != null) ? dataFim : dataInicio;
            LocalDateTime inicio = dataInicio.atStartOfDay();
            LocalDateTime fim = dataFinalEfetiva.atTime(LocalTime.MAX);
            sessoes = sessaoService.buscarPorPeriodo(inicio, fim);
        } else {
            sessoes = sessaoService.listarTodos();
        }

        model.addAttribute("sessoes", sessoes != null ? sessoes : List.of());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "sessoes/listar";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        log.debug("Iniciando método novo para criar uma nova sessão");
        Sessao sessao = new Sessao();
        sessao.setDataHora(LocalDateTime.now());
        model.addAttribute("sessao", sessao);
        log.debug("Sessão inicializada com data e hora: {}", sessao.getDataHora());

        try {
            model.addAttribute("pacientes", pacienteService.listarTodos());
            log.debug("Pacientes carregados com sucesso");

            model.addAttribute("psicologos", psicologoService.listarAtivos());
            log.debug("Psicólogos ativos carregados com sucesso");

            model.addAttribute("agendamentos", agendamentoService.buscarPorStatus(Agendamento.StatusAgendamento.CONFIRMADO));
            log.debug("Agendamentos confirmados carregados com sucesso");
        } catch (Exception e) {
            log.error("Erro ao carregar dados para nova sessão: ", e);
            throw e;
        }

        return "sessoes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Sessao sessao = sessaoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Sessão não encontrada"));
        model.addAttribute("sessao", sessao);
        model.addAttribute("pacientes", pacienteService.listarTodos());
        model.addAttribute("psicologos", psicologoService.listarAtivos());
        model.addAttribute("agendamentos", agendamentoService.buscarPorStatus(Agendamento.StatusAgendamento.CONFIRMADO));
        return "sessoes/form";
    }

    // ✅ ÚNICO método POST - igual ao AgendamentoController
    @PostMapping
    public String salvar(@Valid @ModelAttribute("sessao") Sessao sessao,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        
        // DEBUG: Verificar erros de validação
        if (result.hasErrors()) {
            System.out.println("=== ERROS DE VALIDAÇÃO ===");
            result.getAllErrors().forEach(error -> 
                System.out.println("Campo: " + error.getObjectName() + " - " + error.getDefaultMessage())
            );
        }

        // Lógica de validação e reidratação da entidade Agendamento
        if (sessao.getAgendamento() != null && sessao.getAgendamento().getId() != null) {
            Agendamento agendamentoCompleto = agendamentoService.buscarPorId(sessao.getAgendamento().getId())
                    .orElse(null);
            if (agendamentoCompleto != null) {
                sessao.setAgendamento(agendamentoCompleto);
                sessao.setPaciente(agendamentoCompleto.getPaciente());
                sessao.setPsicologo(agendamentoCompleto.getPsicologo());
                if (sessao.getDataHora() == null) {
                    sessao.setDataHora(agendamentoCompleto.getDataHora());
                }
            } else {
                result.rejectValue("agendamento", "agendamento.notFound", "Agendamento selecionado não foi encontrado.");
            }
        } else {
            result.rejectValue("agendamento", "agendamento.notNull", "Agendamento é obrigatório.");
        }

        // Validar paciente e psicólogo (mesmo que no Service, mas para feedback imediato)
        if (sessao.getPaciente() == null || sessao.getPaciente().getId() == null) {
            result.rejectValue("paciente", "paciente.notNull", "Paciente é obrigatório.");
        }
        
        if (sessao.getPsicologo() == null || sessao.getPsicologo().getId() == null) {
            result.rejectValue("psicologo", "psicologo.notNull", "Psicólogo é obrigatório.");
        }

        if (result.hasErrors()) {
            model.addAttribute("agendamentos", agendamentoService.buscarPorStatus(Agendamento.StatusAgendamento.CONFIRMADO));
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("psicologos", psicologoService.listarAtivos());
            return "sessoes/form"; // ← Retorna ao formulário com erros
        }

        try {
            sessaoService.salvar(sessao);
            redirectAttributes.addFlashAttribute("mensagem", "Sessão salva com sucesso!");
            return "redirect:/sessoes";
        } catch (Exception e) {
            System.out.println("=== ERRO AO SALVAR SESSÃO ===");
            e.printStackTrace();
            model.addAttribute("erro", "Erro ao salvar a sessão: " + e.getMessage());
            model.addAttribute("agendamentos", agendamentoService.buscarPorStatus(Agendamento.StatusAgendamento.CONFIRMADO));
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("psicologos", psicologoService.listarAtivos());
            return "sessoes/form";
        }
    }

    @PostMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            sessaoService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Sessão deletada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao deletar sessão: " + e.getMessage());
        }
        return "redirect:/sessoes";
    }

    @PostMapping("/{id}/marcar-pago")
    public String marcarComoPago(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        sessaoService.marcarComoPago(id);
        redirectAttributes.addFlashAttribute("mensagem", "Sessão marcada como paga!");
        return "redirect:/sessoes";
    }
}