package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    
    // Buscar por CPF
    Optional<Paciente> findByCpf(String cpf);
    
    // Buscar por nome (contém)
    List<Paciente> findByNomeContainingIgnoreCase(String nome);
    
    // Buscar por email
    Optional<Paciente> findByEmail(String email);
    
    // Busca customizada com query
    @Query("SELECT p FROM Paciente p WHERE p.nome LIKE %:termo% OR p.cpf LIKE %:termo% OR p.email LIKE %:termo%")
    List<Paciente> buscarPorTermo(@Param("termo") String termo);
}
