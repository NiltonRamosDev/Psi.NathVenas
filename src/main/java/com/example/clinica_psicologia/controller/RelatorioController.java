package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.dto.RelatorioFinanceiroPorPsicologoDTO;
import com.example.clinica_psicologia.dto.RelatorioFinanceiroResumoDTO;
import com.example.clinica_psicologia.dto.RelatorioPacienteAtivoDTO;
import com.example.clinica_psicologia.dto.RelatorioProdutividadePsicologoDTO;
import com.example.clinica_psicologia.dto.RelatorioTempoMedioPsicologoDTO;
import com.example.clinica_psicologia.dto.RelatorioTopPacienteDTO;
import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Sessao;
import com.example.clinica_psicologia.service.PsicologoService;
import com.example.clinica_psicologia.service.RelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {

    private static final java.time.format.DateTimeFormatter DATETIME_FORMAT = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final RelatorioService relatorioService;
    private final PsicologoService psicologoService;

    public RelatorioController(RelatorioService relatorioService, PsicologoService psicologoService) {
        this.relatorioService = relatorioService;
        this.psicologoService = psicologoService;
    }

    @GetMapping
    public String index() {
        return "relatorios/index";
    }

    @GetMapping("/agendamentos")
    public Object agendamentos(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Agendamento.StatusAgendamento status,
            @RequestParam(required = false) Long psicologoId,
            @RequestParam(required = false) String formato
    ) {
        List<Agendamento> resultados = relatorioService.relatorioAgendamentos(dataInicio, dataFim, status, psicologoId);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder("ID,Paciente,Psicologo,Data Hora,Duracao,Status\n");
            for (Agendamento item : resultados) {
                csv.append(item.getId()).append(",")
                        .append(csvEscape(item.getPaciente() != null ? item.getPaciente().getNome() : "")).append(",")
                        .append(csvEscape(item.getPsicologo() != null ? item.getPsicologo().getNome() : "")).append(",")
                        .append(item.getDataHora() != null ? item.getDataHora().format(DATETIME_FORMAT) : "").append(",")
                        .append(item.getDuracaoMinutos() != null ? item.getDuracaoMinutos() : "").append(",")
                        .append(item.getStatus() != null ? item.getStatus().name() : "")
                        .append("\n");
            }
            return csvResponse("relatorio-agendamentos.csv", csv.toString());
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("psicologos", psicologoService.listarTodos());
        model.addAttribute("statusList", Agendamento.StatusAgendamento.values());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("status", status);
        model.addAttribute("psicologoId", psicologoId);
        return "relatorios/agendamentos";
    }

    @GetMapping("/sessoes")
    public Object sessoes(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Boolean pago,
            @RequestParam(required = false) Long psicologoId,
            @RequestParam(required = false) String formato
    ) {
        List<Sessao> resultados = relatorioService.relatorioSessoes(dataInicio, dataFim, pago, psicologoId);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder("ID,Paciente,Psicologo,Data Hora,Duracao,Valor,Pago\n");
            for (Sessao item : resultados) {
                csv.append(item.getId()).append(",")
                        .append(csvEscape(item.getPaciente() != null ? item.getPaciente().getNome() : "")).append(",")
                        .append(csvEscape(item.getPsicologo() != null ? item.getPsicologo().getNome() : "")).append(",")
                        .append(item.getDataHora() != null ? item.getDataHora().format(DATETIME_FORMAT) : "").append(",")
                        .append(item.getDuracaoMinutos() != null ? item.getDuracaoMinutos() : "").append(",")
                        .append(item.getValorSessao() != null ? item.getValorSessao() : "").append(",")
                        .append(Boolean.TRUE.equals(item.getPago()) ? "SIM" : "NAO")
                        .append("\n");
            }
            return csvResponse("relatorio-sessoes.csv", csv.toString());
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("psicologos", psicologoService.listarTodos());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("pago", pago);
        model.addAttribute("psicologoId", psicologoId);
        return "relatorios/sessoes";
    }

    @GetMapping("/financeiro")
    public Object financeiro(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) String formato
    ) {
        RelatorioFinanceiroResumoDTO resumo = relatorioService.relatorioFinanceiroResumo(dataInicio, dataFim);
        List<RelatorioFinanceiroPorPsicologoDTO> porPsicologo =
                relatorioService.relatorioFinanceiroPorPsicologo(dataInicio, dataFim);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder("Psicologo,Quantidade Sessoes,Valor Recebido,Valor Pendente\n");
            for (RelatorioFinanceiroPorPsicologoDTO item : porPsicologo) {
                csv.append(csvEscape(item.psicologo())).append(",")
                        .append(item.quantidadeSessoes()).append(",")
                        .append(item.valorRecebido()).append(",")
                        .append(item.valorPendente())
                        .append("\n");
            }
            return csvResponse("relatorio-financeiro.csv", csv.toString());
        }

        model.addAttribute("resumo", resumo);
        model.addAttribute("porPsicologo", porPsicologo);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "relatorios/financeiro";
    }

    @GetMapping("/pacientes-ativos")
    public Object pacientesAtivos(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Long psicologoId,
            @RequestParam(required = false) String formato
    ) {
        List<RelatorioPacienteAtivoDTO> resultados =
                relatorioService.relatorioPacientesAtivos(dataInicio, dataFim, psicologoId);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder("Paciente,CPF,Quantidade Sessoes,Ultima Sessao,Total Pago\n");
            for (RelatorioPacienteAtivoDTO item : resultados) {
                csv.append(csvEscape(item.paciente())).append(",")
                        .append(csvEscape(item.cpf())).append(",")
                        .append(item.quantidadeSessoes()).append(",")
                        .append(item.ultimaSessao() != null ? item.ultimaSessao().format(DATETIME_FORMAT) : "").append(",")
                        .append(item.totalPago())
                        .append("\n");
            }
            return csvResponse("relatorio-pacientes-ativos.csv", csv.toString());
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("psicologos", psicologoService.listarTodos());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("psicologoId", psicologoId);
        return "relatorios/pacientes-ativos";
    }

    @GetMapping("/produtividade-psicologos")
    public Object produtividadePsicologos(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Long psicologoId,
            @RequestParam(required = false) String formato
    ) {
        List<RelatorioProdutividadePsicologoDTO> resultados =
                relatorioService.relatorioProdutividadePsicologo(dataInicio, dataFim, psicologoId);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder(
                    "Psicologo,Agendamentos Totais,Confirmados,Concluidos,Cancelados,Faltas,Sessoes Realizadas,Taxa Cancelamento (%),Taxa Falta (%),Receita Recebida\n"
            );
            for (RelatorioProdutividadePsicologoDTO item : resultados) {
                csv.append(csvEscape(item.psicologo())).append(",")
                        .append(item.agendamentosTotal()).append(",")
                        .append(item.confirmados()).append(",")
                        .append(item.concluidos()).append(",")
                        .append(item.cancelados()).append(",")
                        .append(item.faltas()).append(",")
                        .append(item.sessoesRealizadas()).append(",")
                        .append(item.taxaCancelamento()).append(",")
                        .append(item.taxaFalta()).append(",")
                        .append(item.receitaRecebida())
                        .append("\n");
            }
            return csvResponse("relatorio-produtividade-psicologos.csv", csv.toString());
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("psicologos", psicologoService.listarTodos());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("psicologoId", psicologoId);
        return "relatorios/produtividade-psicologos";
    }

    @GetMapping("/tempo-medio")
    public Object tempoMedio(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Long psicologoId,
            @RequestParam(required = false) String formato
    ) {
        List<RelatorioTempoMedioPsicologoDTO> resultados =
                relatorioService.relatorioTempoMedioEntreAgendamentoESessao(dataInicio, dataFim, psicologoId);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder("Psicologo,Quantidade Sessoes com Agendamento,Tempo Medio (horas)\n");
            for (RelatorioTempoMedioPsicologoDTO item : resultados) {
                csv.append(csvEscape(item.psicologo())).append(",")
                        .append(item.quantidadeSessoesComAgendamento()).append(",")
                        .append(item.tempoMedioHoras())
                        .append("\n");
            }
            return csvResponse("relatorio-tempo-medio.csv", csv.toString());
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("psicologos", psicologoService.listarTodos());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("psicologoId", psicologoId);
        return "relatorios/tempo-medio";
    }

    @GetMapping("/top-pacientes")
    public Object topPacientes(
            Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false, defaultValue = "10") Integer limite,
            @RequestParam(required = false) String formato
    ) {
        List<RelatorioTopPacienteDTO> resultados =
                relatorioService.relatorioTopPacientesPorFrequencia(dataInicio, dataFim, limite);

        if ("csv".equalsIgnoreCase(formato)) {
            StringBuilder csv = new StringBuilder("Paciente,CPF,Quantidade Sessoes,Quantidade Pagas,Total Pago,Ultima Sessao\n");
            for (RelatorioTopPacienteDTO item : resultados) {
                csv.append(csvEscape(item.paciente())).append(",")
                        .append(csvEscape(item.cpf())).append(",")
                        .append(item.quantidadeSessoes()).append(",")
                        .append(item.quantidadePagas()).append(",")
                        .append(item.totalPago()).append(",")
                        .append(item.ultimaSessao() != null ? item.ultimaSessao().format(DATETIME_FORMAT) : "")
                        .append("\n");
            }
            return csvResponse("relatorio-top-pacientes.csv", csv.toString());
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("limite", limite);
        return "relatorios/top-pacientes";
    }

    private ResponseEntity<byte[]> csvResponse(String filename, String content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content.getBytes(StandardCharsets.UTF_8));
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
