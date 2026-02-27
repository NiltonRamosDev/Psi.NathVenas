package com.example.clinica_psicologia.controller;

import com.example.clinica_psicologia.dto.AdminUserForm;
import com.example.clinica_psicologia.model.AppUser;
import com.example.clinica_psicologia.model.Role;
import com.example.clinica_psicologia.repository.RoleRepository;
import com.example.clinica_psicologia.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users/listar";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new AdminUserForm());
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("isNew", true);
        return "admin/users/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        AppUser user = userRepository.findById(id).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("erro", "Usuario nao encontrado.");
            return "redirect:/admin/users";
        }

        model.addAttribute("form", toForm(user));
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("isNew", false);
        return "admin/users/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("form") AdminUserForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        boolean isNew = form.getId() == null;
        if (isNew && (form.getPassword() == null || form.getPassword().isBlank())) {
            result.rejectValue("password", "password.required", "Senha e obrigatoria para novo usuario.");
        }

        if (result.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("isNew", isNew);
            return "admin/users/form";
        }

        AppUser user = isNew
                ? new AppUser()
                : userRepository.findById(form.getId()).orElse(new AppUser());

        user.setName(form.getName());
        user.setEmail(form.getEmail());

        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }

        Role role = roleRepository.findById(form.getRoleId()).orElse(null);
        if (role == null) {
            result.rejectValue("roleId", "role.invalid", "Perfil invalido.");
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("isNew", isNew);
            return "admin/users/form";
        }

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        try {
            userRepository.save(user);
            redirectAttributes.addFlashAttribute("mensagem", "Usuario salvo com sucesso.");
            return "redirect:/admin/users";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("isNew", isNew);
            model.addAttribute("erro", "Email ja cadastrado.");
            return "admin/users/form";
        }
    }

    @PostMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        AppUser user = userRepository.findById(id).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("erro", "Usuario nao encontrado.");
            return "redirect:/admin/users";
        }

        if (authentication != null && user.getEmail().equalsIgnoreCase(authentication.getName())) {
            redirectAttributes.addFlashAttribute("erro", "Voce nao pode excluir o proprio usuario.");
            return "redirect:/admin/users";
        }

        userRepository.delete(user);
        redirectAttributes.addFlashAttribute("mensagem", "Usuario removido com sucesso.");
        return "redirect:/admin/users";
    }

    private AdminUserForm toForm(AppUser user) {
        AdminUserForm form = new AdminUserForm();
        form.setId(user.getId());
        form.setName(user.getName());
        form.setEmail(user.getEmail());
        user.getRoles().stream().findFirst().ifPresent(r -> form.setRoleId(r.getId()));
        return form;
    }
}
