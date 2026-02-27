package com.example.clinica_psicologia.dto;

public record RelatorioFinanceiroResumoDTO(
        long quantidadeSessoes,
        long quantidadePagas,
        long quantidadePendentes,
        double totalRecebido,
        double totalPendente,
        double ticketMedioPago
) {
}
