package com.example.clinica_psicologia.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "auth/login";
    }

    @GetMapping("/esqueci-senha")
    public String forgotPassword() {
        return "auth/forgot-password";
    }

    @PostMapping("/esqueci-senha")
    public String forgotPasswordSubmit(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Solicitacao recebida. Entre em contato com o administrador para redefinir sua senha."
        );
        return "redirect:/login";
    }
}
