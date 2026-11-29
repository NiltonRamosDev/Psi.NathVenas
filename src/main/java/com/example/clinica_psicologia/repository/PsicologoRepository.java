package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.Psicologo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PsicologoRepository
        extends JpaRepository<Psicologo, Long> {

    // Buscar por CRP
    Optional<Psicologo> findByCrp(String crp);

    // Buscar por nome
    List<Psicologo> findByNomeContainingIgnoreCase(String nome);

    // Buscar apenas psicólogos ativos
    List<Psicologo> findByAtivoTrue();

    // Contar apenas psicólogos ativos
    long countByAtivoTrue();

    // Busca por nome ou CRP
    @Query("""
           SELECT p
           FROM Psicologo p
           WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
              OR p.crp LIKE CONCAT('%', :termo, '%')
           """)
    List<Psicologo> buscarPorTermo(@Param("termo") String termo);
}
