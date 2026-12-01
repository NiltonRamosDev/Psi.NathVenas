package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.service.AppSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private AppSettingService appSettingService;

    @ModelAttribute("nomeClinica")
    public String getNomeClinica() {
        return appSettingService.getNomeClinica();
    }

    @ModelAttribute("logoClinica")
    public String getLogoClinica() {
        return appSettingService.getLogoClinica();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        // Aqui você também pode centralizar a lógica do isAdmin se desejar
        return true; // Exemplo simplificado
    }
}
