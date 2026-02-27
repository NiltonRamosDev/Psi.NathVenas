package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.Psicologo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PsicologoRepository extends JpaRepository<Psicologo, Long> {
    
    // Buscar por CRP
    Optional<Psicologo> findByCrp(String crp);
    
    // Buscar por nome (contém)
    List<Psicologo> findByNomeContainingIgnoreCase(String nome);
    
    // Buscar apenas ativos
    List<Psicologo> findByAtivoTrue();
    
    // Busca customizada
    @Query("SELECT p FROM Psicologo p WHERE p.nome LIKE %:termo% OR p.crp LIKE %:termo%")
    List<Psicologo> buscarPorTermo(@Param("termo") String termo);
}
