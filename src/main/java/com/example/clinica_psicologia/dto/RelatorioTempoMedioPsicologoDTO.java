package com.example.clinica_psicologia.dto;

public record RelatorioTempoMedioPsicologoDTO(
        String psicologo,
        long quantidadeSessoesComAgendamento,
        double tempoMedioHoras
) {
}
