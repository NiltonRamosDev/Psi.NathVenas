package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    Optional<AppUser> findFirstByOrderByIdAsc();
    boolean existsByRoles_Name(String name);
}
