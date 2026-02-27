package com.example.clinica_psicologia.config;

import com.example.clinica_psicologia.model.AppUser;
import com.example.clinica_psicologia.model.Role;
import com.example.clinica_psicologia.repository.RoleRepository;
import com.example.clinica_psicologia.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final String initialAdminEmail;

    public SecurityDataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            @Value("${app.security.initial-admin-email:niltonramosdev@gmail.com}") String initialAdminEmail
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.initialAdminEmail = initialAdminEmail;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(new Role(null, "ADMIN")));

        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new Role(null, "USER")));

        if (!userRepository.existsByRoles_Name("ADMIN")) {
            Optional<AppUser> preferredAdmin = userRepository.findByEmail(initialAdminEmail);
            Optional<AppUser> fallbackAdmin = userRepository.findFirstByOrderByIdAsc();
            preferredAdmin.or(() -> fallbackAdmin).ifPresent(user -> {
                user.getRoles().add(adminRole);
                user.getRoles().add(userRole);
                userRepository.save(user);
            });
        }
    }
}
