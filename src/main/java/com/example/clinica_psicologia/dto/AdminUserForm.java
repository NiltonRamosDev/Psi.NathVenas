package com.example.clinica_psicologia.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserForm {
    private Long id;

    @NotBlank(message = "Nome e obrigatorio")
    private String name;

    @NotBlank(message = "Email e obrigatorio")
    @Email(message = "Email invalido")
    private String email;

    private String password;

    @NotNull(message = "Perfil e obrigatorio")
    private Long roleId;
}
