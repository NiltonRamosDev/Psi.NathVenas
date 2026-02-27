package com.example.clinica_psicologia.dto;

public record RelatorioFinanceiroPorPsicologoDTO(
        String psicologo,
        long quantidadeSessoes,
        double valorRecebido,
        double valorPendente
) {
}
