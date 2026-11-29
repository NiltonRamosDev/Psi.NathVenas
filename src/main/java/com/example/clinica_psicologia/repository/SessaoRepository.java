package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.model.Psicologo;
import com.example.clinica_psicologia.model.Sessao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SessaoRepository
        extends JpaRepository<Sessao, Long> {
    
    // Buscar sessões de um paciente
    List<Sessao> findByPaciente(Paciente paciente);
    
    // Buscar sessões de um psicólogo
    List<Sessao> findByPsicologo(Psicologo psicologo);
    
    // Buscar sessões pagas
    List<Sessao> findByPagoTrue();
    
    // Buscar sessões não pagas
    List<Sessao> findByPagoFalse();
    
    // Buscar todas as sessões com relacionamentos carregados
    @Query("SELECT DISTINCT s FROM Sessao s LEFT JOIN FETCH s.paciente LEFT JOIN FETCH s.psicologo ORDER BY s.dataHora DESC")
    List<Sessao> findAllWithRelations();
    
    // Buscar sessões por período com relacionamentos carregados
    @Query("SELECT DISTINCT s FROM Sessao s LEFT JOIN FETCH s.paciente LEFT JOIN FETCH s.psicologo WHERE s.dataHora BETWEEN :inicio AND :fim ORDER BY s.dataHora DESC")
    List<Sessao> buscarPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
    
    // Calcular total de receita
    @Query("SELECT SUM(s.valorSessao) FROM Sessao s WHERE s.pago = true AND s.dataHora BETWEEN :inicio AND :fim")
    Double calcularReceitaPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
