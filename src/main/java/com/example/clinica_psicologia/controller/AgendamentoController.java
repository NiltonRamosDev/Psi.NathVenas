package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Agendamento.StatusAgendamento;
import com.example.clinica_psicologia.service.AgendamentoService;
import com.example.clinica_psicologia.service.AppSettingService;
import com.example.clinica_psicologia.service.PacienteService;
import com.example.clinica_psicologia.service.PsicologoService;
import com.example.clinica_psicologia.service.WhatsAppService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;
    private final PacienteService pacienteService;
    private final PsicologoService psicologoService;
    private final WhatsAppService whatsAppService;
    private final AppSettingService appSettingService;

    public AgendamentoController(AgendamentoService agendamentoService,
                                 PacienteService pacienteService,
                                 PsicologoService psicologoService,
                                 WhatsAppService whatsAppService,
                                 AppSettingService appSettingService) {
        this.agendamentoService = agendamentoService;
        this.pacienteService = pacienteService;
        this.psicologoService = psicologoService;
        this.whatsAppService = whatsAppService;
        this.appSettingService = appSettingService;
    }

    @GetMapping
    public String listar(Model model,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        List<Agendamento> agendamentos;

        if (dataInicio != null) {
            LocalDate dataFinalEfetiva = (dataFim != null) ? dataFim : dataInicio;
            LocalDateTime inicio = dataInicio.atStartOfDay();
            LocalDateTime fim = dataFinalEfetiva.atTime(LocalTime.MAX);
            agendamentos = agendamentoService.buscarPorPeriodo(inicio, fim);
        } else {
            agendamentos = agendamentoService.listarTodos();
        }

        List<Agendamento> safeAgendamentos = agendamentos != null ? agendamentos : List.of();
        Map<Long, String> whatsAppLinks = new LinkedHashMap<>();
        for (Agendamento agendamento : safeAgendamentos) {
            whatsAppLinks.put(agendamento.getId(), whatsAppService.buildConfirmationLink(agendamento));
        }

        model.addAttribute("agendamentos", safeAgendamentos);
        model.addAttribute("whatsAppLinks", whatsAppLinks);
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
            .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado"));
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

        if (result.hasErrors()) {
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("psicologos", psicologoService.listarAtivos());
            model.addAttribute("statusList", StatusAgendamento.values());
            return "agendamentos/form";
        }

        try {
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
        Agendamento agendamento = agendamentoService.confirmar(id);
        String whatsAppUrl = whatsAppService.buildConfirmationLink(agendamento);

        if (appSettingService.isWhatsappSendOnConfirmEnabled()) {
            if (whatsAppUrl != null) {
                return "redirect:" + whatsAppUrl;
            }
            redirectAttributes.addFlashAttribute("erro", "Agendamento confirmado, mas o celular do paciente esta invalido para WhatsApp.");
            return "redirect:/agendamentos";
        }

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

        @GetMapping("/{id}")
        public ResponseEntity<Agendamento> buscarPorId(@PathVariable Long id) {
            return agendamentoService.buscarPorId(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }
    }
}
