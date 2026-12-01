package com.example.clinica_psicologia.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WhatsAppConfigForm {

    @NotBlank(message = "Informe o nome da clínica.")
    private String nomeClinica;

    @NotBlank(message = "Informe o caminho da logo da clínica.")
    private String logoClinica;

    private boolean enviarAoConfirmar;

    @NotBlank(message = "Informe o template da mensagem de confirmacao.")
    private String templateMensagem;
}
