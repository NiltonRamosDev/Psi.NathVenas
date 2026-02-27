package com.example.clinica_psicologia.dto;

import java.time.LocalDateTime;

public record RelatorioPacienteAtivoDTO(
        String paciente,
        String cpf,
        long quantidadeSessoes,
        LocalDateTime ultimaSessao,
        double totalPago
) {
}
