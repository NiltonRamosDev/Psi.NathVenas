package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.service.PsicologoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private PsicologoService psicologoService;

    @ModelAttribute("nomeClinica")
    public String getNomeClinica() {
        return psicologoService.buscarPorId(1L)
                .map(psicologo -> {
                    String nome = psicologo.getNome();
                    // Remove "Dr.", "Dra.", "Dr" ou "Dra" (case insensitive) seguidos de espaço no início da string
                    return nome.replaceFirst("(?i)^(Dr\\.?|Dra\\.?)\\s+", "");
                })
                .orElse("Sistema de Gestão"); // Fallback caso o ID 1 não exista
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        // Aqui você também pode centralizar a lógica do isAdmin se desejar
        return true; // Exemplo simplificado
    }
}