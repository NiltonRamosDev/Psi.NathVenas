package com.example.clinica_psicologia.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WhatsAppConfigForm {

    private boolean enviarAoConfirmar;

    @NotBlank(message = "Informe o template da mensagem de confirmacao.")
    private String templateMensagem;
}

