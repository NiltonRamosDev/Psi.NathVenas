package com.example.clinica_psicologia.config;

import com.example.clinica_psicologia.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;

    public GlobalModelAttributes(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return false;
        }

        return AuthorityUtils.authorityListToSet(authentication.getAuthorities()).contains("ROLE_ADMIN");
    }

    @ModelAttribute("titulo")
    public String titulo() {
        HttpServletRequest request = currentRequest();
        if (request == null) {
            return "Dashboard";
        }

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();

        if (uri.equals(contextPath) || uri.equals(contextPath + "/")) {
            return "Dashboard";
        }
        if (uri.startsWith(contextPath + "/pacientes")) {
            return "Pacientes";
        }
        if (uri.startsWith(contextPath + "/psicologos")) {
            return "Psicólogos";
        }
        if (uri.startsWith(contextPath + "/agendamentos")) {
            return "Agendamentos";
        }
        if (uri.startsWith(contextPath + "/sessoes")) {
            return "Sessões";
        }
        if (uri.startsWith(contextPath + "/relatorios")) {
            return "Relatórios";
        }
        if (uri.startsWith(contextPath + "/admin/configuracoes")) {
            return "Configurações";
        }
        if (uri.startsWith(contextPath + "/admin")) {
            return "Admin";
        }

        return "Dashboard";
    }

    @ModelAttribute("usuarioNome")
    public String usuarioNome(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return "";
        }

        return userRepository.findByEmail(authentication.getName())
                .map(user -> user.getName())
                .filter(name -> name != null && !name.isBlank())
                .orElse(authentication.getName());
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
