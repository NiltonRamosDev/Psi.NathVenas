package com.example.clinica_psicologia.dto;

import java.time.LocalDateTime;

public record RelatorioTopPacienteDTO(
        String paciente,
        String cpf,
        long quantidadeSessoes,
        long quantidadePagas,
        double totalPago,
        LocalDateTime ultimaSessao
) {
}
