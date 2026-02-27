package com.example.clinica_psicologia.dto;

public record RelatorioProdutividadePsicologoDTO(
        String psicologo,
        long agendamentosTotal,
        long confirmados,
        long concluidos,
        long cancelados,
        long faltas,
        long sessoesRealizadas,
        double taxaCancelamento,
        double taxaFalta,
        double receitaRecebida
) {
}
