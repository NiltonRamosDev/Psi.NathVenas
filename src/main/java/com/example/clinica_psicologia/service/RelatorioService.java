package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.dto.RelatorioFinanceiroPorPsicologoDTO;
import com.example.clinica_psicologia.dto.RelatorioFinanceiroResumoDTO;
import com.example.clinica_psicologia.dto.RelatorioPacienteAtivoDTO;
import com.example.clinica_psicologia.dto.RelatorioProdutividadePsicologoDTO;
import com.example.clinica_psicologia.dto.RelatorioTempoMedioPsicologoDTO;
import com.example.clinica_psicologia.dto.RelatorioTopPacienteDTO;
import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Sessao;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RelatorioService {

    private final AgendamentoService agendamentoService;
    private final SessaoService sessaoService;

    public RelatorioService(AgendamentoService agendamentoService, SessaoService sessaoService) {
        this.agendamentoService = agendamentoService;
        this.sessaoService = sessaoService;
    }

    public List<Agendamento> relatorioAgendamentos(
            LocalDate dataInicio,
            LocalDate dataFim,
            Agendamento.StatusAgendamento status,
            Long psicologoId
    ) {
        List<Agendamento> base = buscarAgendamentosPorPeriodo(dataInicio, dataFim);

        return base.stream()
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> psicologoId == null
                        || (a.getPsicologo() != null && psicologoId.equals(a.getPsicologo().getId())))
                .sorted(Comparator.comparing(Agendamento::getDataHora))
                .toList();
    }

    public List<Sessao> relatorioSessoes(
            LocalDate dataInicio,
            LocalDate dataFim,
            Boolean pago,
            Long psicologoId
    ) {
        List<Sessao> base = buscarSessoesPorPeriodo(dataInicio, dataFim);

        return base.stream()
                .filter(s -> pago == null || (s.getPago() != null && s.getPago().equals(pago)))
                .filter(s -> psicologoId == null
                        || (s.getPsicologo() != null && psicologoId.equals(s.getPsicologo().getId())))
                .sorted(Comparator.comparing(Sessao::getDataHora).reversed())
                .toList();
    }

    public RelatorioFinanceiroResumoDTO relatorioFinanceiroResumo(LocalDate dataInicio, LocalDate dataFim) {
        List<Sessao> sessoes = buscarSessoesPorPeriodo(dataInicio, dataFim);

        long quantidadeSessoes = sessoes.size();
        long quantidadePagas = sessoes.stream().filter(s -> Boolean.TRUE.equals(s.getPago())).count();
        long quantidadePendentes = quantidadeSessoes - quantidadePagas;

        double totalRecebido = sessoes.stream()
                .filter(s -> Boolean.TRUE.equals(s.getPago()))
                .map(Sessao::getValorSessao)
                .filter(v -> v != null)
                .mapToDouble(Double::doubleValue)
                .sum();

        double totalPendente = sessoes.stream()
                .filter(s -> !Boolean.TRUE.equals(s.getPago()))
                .map(Sessao::getValorSessao)
                .filter(v -> v != null)
                .mapToDouble(Double::doubleValue)
                .sum();

        double ticketMedioPago = quantidadePagas > 0 ? totalRecebido / quantidadePagas : 0.0;

        return new RelatorioFinanceiroResumoDTO(
                quantidadeSessoes,
                quantidadePagas,
                quantidadePendentes,
                totalRecebido,
                totalPendente,
                ticketMedioPago
        );
    }

    public List<RelatorioFinanceiroPorPsicologoDTO> relatorioFinanceiroPorPsicologo(LocalDate dataInicio, LocalDate dataFim) {
        List<Sessao> sessoes = buscarSessoesPorPeriodo(dataInicio, dataFim);
        Map<String, List<Sessao>> porPsicologo = new LinkedHashMap<>();

        for (Sessao sessao : sessoes) {
            String nome = sessao.getPsicologo() != null ? sessao.getPsicologo().getNome() : "Sem psicologo";
            porPsicologo.computeIfAbsent(nome, k -> new ArrayList<>()).add(sessao);
        }

        return porPsicologo.entrySet().stream()
                .map(entry -> {
                    List<Sessao> itens = entry.getValue();
                    long quantidade = itens.size();
                    double recebido = itens.stream()
                            .filter(s -> Boolean.TRUE.equals(s.getPago()))
                            .map(Sessao::getValorSessao)
                            .filter(v -> v != null)
                            .mapToDouble(Double::doubleValue)
                            .sum();
                    double pendente = itens.stream()
                            .filter(s -> !Boolean.TRUE.equals(s.getPago()))
                            .map(Sessao::getValorSessao)
                            .filter(v -> v != null)
                            .mapToDouble(Double::doubleValue)
                            .sum();

                    return new RelatorioFinanceiroPorPsicologoDTO(entry.getKey(), quantidade, recebido, pendente);
                })
                .sorted(Comparator.comparing(RelatorioFinanceiroPorPsicologoDTO::psicologo))
                .toList();
    }

    public List<RelatorioPacienteAtivoDTO> relatorioPacientesAtivos(LocalDate dataInicio, LocalDate dataFim, Long psicologoId) {
        List<Sessao> sessoes = buscarSessoesPorPeriodo(dataInicio, dataFim).stream()
                .filter(s -> psicologoId == null
                        || (s.getPsicologo() != null && psicologoId.equals(s.getPsicologo().getId())))
                .toList();

        Map<Long, List<Sessao>> porPaciente = new LinkedHashMap<>();
        for (Sessao sessao : sessoes) {
            if (sessao.getPaciente() == null || sessao.getPaciente().getId() == null) {
                continue;
            }
            porPaciente.computeIfAbsent(sessao.getPaciente().getId(), k -> new ArrayList<>()).add(sessao);
        }

        return porPaciente.values().stream()
                .map(itens -> {
                    Sessao referencia = itens.get(0);
                    String nome = referencia.getPaciente().getNome();
                    String cpf = referencia.getPaciente().getCpf();
                    long qtd = itens.size();
                    Optional<LocalDateTime> ultima = itens.stream().map(Sessao::getDataHora).max(LocalDateTime::compareTo);
                    double totalPago = itens.stream()
                            .filter(s -> Boolean.TRUE.equals(s.getPago()))
                            .map(Sessao::getValorSessao)
                            .filter(v -> v != null)
                            .mapToDouble(Double::doubleValue)
                            .sum();

                    return new RelatorioPacienteAtivoDTO(nome, cpf, qtd, ultima.orElse(null), totalPago);
                })
                .sorted(Comparator.comparing(RelatorioPacienteAtivoDTO::quantidadeSessoes).reversed())
                .toList();
    }

    public List<RelatorioProdutividadePsicologoDTO> relatorioProdutividadePsicologo(
            LocalDate dataInicio,
            LocalDate dataFim,
            Long psicologoId
    ) {
        List<Agendamento> agendamentos = buscarAgendamentosPorPeriodo(dataInicio, dataFim).stream()
                .filter(a -> psicologoId == null
                        || (a.getPsicologo() != null && psicologoId.equals(a.getPsicologo().getId())))
                .toList();

        List<Sessao> sessoes = buscarSessoesPorPeriodo(dataInicio, dataFim).stream()
                .filter(s -> psicologoId == null
                        || (s.getPsicologo() != null && psicologoId.equals(s.getPsicologo().getId())))
                .toList();

        Map<String, List<Agendamento>> agendamentosPorPsicologo = new LinkedHashMap<>();
        for (Agendamento ag : agendamentos) {
            String nome = ag.getPsicologo() != null ? ag.getPsicologo().getNome() : "Sem psicologo";
            agendamentosPorPsicologo.computeIfAbsent(nome, k -> new ArrayList<>()).add(ag);
        }

        Map<String, List<Sessao>> sessoesPorPsicologo = new LinkedHashMap<>();
        for (Sessao sessao : sessoes) {
            String nome = sessao.getPsicologo() != null ? sessao.getPsicologo().getNome() : "Sem psicologo";
            sessoesPorPsicologo.computeIfAbsent(nome, k -> new ArrayList<>()).add(sessao);
        }

        Map<String, RelatorioProdutividadePsicologoDTO> resultados = new LinkedHashMap<>();
        for (Map.Entry<String, List<Agendamento>> entry : agendamentosPorPsicologo.entrySet()) {
            String psicologo = entry.getKey();
            List<Agendamento> itens = entry.getValue();

            long total = itens.size();
            long confirmados = itens.stream().filter(a -> a.getStatus() == Agendamento.StatusAgendamento.CONFIRMADO).count();
            long concluidos = itens.stream().filter(a -> a.getStatus() == Agendamento.StatusAgendamento.CONCLUIDO).count();
            long cancelados = itens.stream().filter(a -> a.getStatus() == Agendamento.StatusAgendamento.CANCELADO).count();
            long faltas = itens.stream().filter(a -> a.getStatus() == Agendamento.StatusAgendamento.FALTOU).count();
            long sessoesRealizadas = sessoesPorPsicologo.getOrDefault(psicologo, List.of()).size();
            double receitaRecebida = sessoesPorPsicologo.getOrDefault(psicologo, List.of()).stream()
                    .filter(s -> Boolean.TRUE.equals(s.getPago()))
                    .map(Sessao::getValorSessao)
                    .filter(v -> v != null)
                    .mapToDouble(Double::doubleValue)
                    .sum();

            double taxaCancelamento = total > 0 ? (cancelados * 100.0 / total) : 0.0;
            double taxaFalta = total > 0 ? (faltas * 100.0 / total) : 0.0;

            resultados.put(psicologo, new RelatorioProdutividadePsicologoDTO(
                    psicologo, total, confirmados, concluidos, cancelados, faltas,
                    sessoesRealizadas, taxaCancelamento, taxaFalta, receitaRecebida
            ));
        }

        // Inclui psicologos com sessoes mas sem agendamentos no periodo
        for (Map.Entry<String, List<Sessao>> entry : sessoesPorPsicologo.entrySet()) {
            if (!resultados.containsKey(entry.getKey())) {
                String psicologo = entry.getKey();
                long sessoesRealizadas = entry.getValue().size();
                double receitaRecebida = entry.getValue().stream()
                        .filter(s -> Boolean.TRUE.equals(s.getPago()))
                        .map(Sessao::getValorSessao)
                        .filter(v -> v != null)
                        .mapToDouble(Double::doubleValue)
                        .sum();

                resultados.put(psicologo, new RelatorioProdutividadePsicologoDTO(
                        psicologo, 0, 0, 0, 0, 0, sessoesRealizadas, 0.0, 0.0, receitaRecebida
                ));
            }
        }

        return resultados.values().stream()
                .sorted(Comparator.comparing(RelatorioProdutividadePsicologoDTO::psicologo))
                .toList();
    }

    public List<RelatorioTempoMedioPsicologoDTO> relatorioTempoMedioEntreAgendamentoESessao(
            LocalDate dataInicio,
            LocalDate dataFim,
            Long psicologoId
    ) {
        List<Sessao> sessoes = buscarSessoesPorPeriodo(dataInicio, dataFim).stream()
                .filter(s -> s.getAgendamento() != null && s.getAgendamento().getDataHora() != null && s.getDataHora() != null)
                .filter(s -> psicologoId == null
                        || (s.getPsicologo() != null && psicologoId.equals(s.getPsicologo().getId())))
                .toList();

        Map<String, List<Sessao>> porPsicologo = new LinkedHashMap<>();
        for (Sessao sessao : sessoes) {
            String nome = sessao.getPsicologo() != null ? sessao.getPsicologo().getNome() : "Sem psicologo";
            porPsicologo.computeIfAbsent(nome, k -> new ArrayList<>()).add(sessao);
        }

        return porPsicologo.entrySet().stream()
                .map(entry -> {
                    AtomicLong somaMinutos = new AtomicLong(0);
                    entry.getValue().forEach(s -> {
                        long diff = java.time.Duration.between(
                                s.getAgendamento().getDataHora(),
                                s.getDataHora()
                        ).toMinutes();
                        somaMinutos.addAndGet(Math.max(0, diff));
                    });

                    double tempoMedioHoras = entry.getValue().isEmpty()
                            ? 0.0
                            : (somaMinutos.doubleValue() / entry.getValue().size()) / 60.0;

                    return new RelatorioTempoMedioPsicologoDTO(
                            entry.getKey(),
                            entry.getValue().size(),
                            tempoMedioHoras
                    );
                })
                .sorted(Comparator.comparing(RelatorioTempoMedioPsicologoDTO::psicologo))
                .toList();
    }

    public List<RelatorioTopPacienteDTO> relatorioTopPacientesPorFrequencia(
            LocalDate dataInicio,
            LocalDate dataFim,
            Integer limite
    ) {
        int top = (limite == null || limite <= 0) ? 10 : Math.min(limite, 100);
        List<Sessao> sessoes = buscarSessoesPorPeriodo(dataInicio, dataFim).stream()
                .filter(s -> s.getPaciente() != null && s.getPaciente().getId() != null)
                .toList();

        Map<Long, List<Sessao>> porPaciente = new LinkedHashMap<>();
        for (Sessao sessao : sessoes) {
            porPaciente.computeIfAbsent(sessao.getPaciente().getId(), k -> new ArrayList<>()).add(sessao);
        }

        return porPaciente.values().stream()
                .map(itens -> {
                    Sessao ref = itens.get(0);
                    long qtd = itens.size();
                    long qtdPagas = itens.stream().filter(s -> Boolean.TRUE.equals(s.getPago())).count();
                    double totalPago = itens.stream()
                            .filter(s -> Boolean.TRUE.equals(s.getPago()))
                            .map(Sessao::getValorSessao)
                            .filter(v -> v != null)
                            .mapToDouble(Double::doubleValue)
                            .sum();
                    Optional<LocalDateTime> ultima = itens.stream().map(Sessao::getDataHora).max(LocalDateTime::compareTo);
                    return new RelatorioTopPacienteDTO(
                            ref.getPaciente().getNome(),
                            ref.getPaciente().getCpf(),
                            qtd,
                            qtdPagas,
                            totalPago,
                            ultima.orElse(null)
                    );
                })
                .sorted(Comparator.comparing(RelatorioTopPacienteDTO::quantidadeSessoes).reversed())
                .limit(top)
                .toList();
    }

    private List<Agendamento> buscarAgendamentosPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null) {
            return agendamentoService.buscarPorPeriodo(dataInicio.atStartOfDay(), dataFim.atTime(LocalTime.MAX));
        }
        return agendamentoService.listarTodos();
    }

    private List<Sessao> buscarSessoesPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null) {
            return sessaoService.buscarPorPeriodo(dataInicio.atStartOfDay(), dataFim.atTime(LocalTime.MAX));
        }
        return sessaoService.listarTodos();
    }
}
