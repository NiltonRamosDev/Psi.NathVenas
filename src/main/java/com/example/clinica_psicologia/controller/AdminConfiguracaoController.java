package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.dto.WhatsAppConfigForm;
import com.example.clinica_psicologia.service.AppSettingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/configuracoes")
public class AdminConfiguracaoController {

    private final AppSettingService appSettingService;

    public AdminConfiguracaoController(AppSettingService appSettingService) {
        this.appSettingService = appSettingService;
    }

    @GetMapping
    public String formulario(Model model) {
        if (!model.containsAttribute("form")) {
            WhatsAppConfigForm form = new WhatsAppConfigForm();
            form.setNomeClinica(appSettingService.getNomeClinica());
            form.setLogoClinica(appSettingService.getLogoClinica());
            form.setEnviarAoConfirmar(appSettingService.isWhatsappSendOnConfirmEnabled());
            form.setTemplateMensagem(appSettingService.getWhatsappConfirmationTemplate());
            model.addAttribute("form", form);
        }
        return "admin/configuracoes/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("form") WhatsAppConfigForm form,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.form", result);
            redirectAttributes.addFlashAttribute("form", form);
            redirectAttributes.addFlashAttribute("erro", "Corrija os campos e tente novamente.");
            return "redirect:/admin/configuracoes";
        }

        appSettingService.setNomeClinica(form.getNomeClinica().trim());
        appSettingService.setLogoClinica(form.getLogoClinica().trim());
        appSettingService.setWhatsappSendOnConfirmEnabled(form.isEnviarAoConfirmar());
        appSettingService.setWhatsappConfirmationTemplate(form.getTemplateMensagem());
        redirectAttributes.addFlashAttribute("mensagem", "Configurações salvas com sucesso.");
        return "redirect:/admin/configuracoes";
    }
}
