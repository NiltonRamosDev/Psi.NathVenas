package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository
        extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByCpf(String cpf);

    List<Paciente> findByNomeContainingIgnoreCase(String nome);

    Optional<Paciente> findByEmail(String email);

    @Query("""
           SELECT p
           FROM Paciente p
           WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
              OR p.cpf LIKE CONCAT('%', :termo, '%')
              OR LOWER(p.email) LIKE LOWER(CONCAT('%', :termo, '%'))
           """)
    List<Paciente> buscarPorTermo(@Param("termo") String termo);
}
