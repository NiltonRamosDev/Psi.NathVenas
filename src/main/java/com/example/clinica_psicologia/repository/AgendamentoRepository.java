package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Agendamento.StatusAgendamento;
import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.model.Psicologo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    
    // Buscar agendamentos de um paciente
    List<Agendamento> findByPaciente(Paciente paciente);
    
    // Buscar agendamentos de um psicólogo
    List<Agendamento> findByPsicologo(Psicologo psicologo);
    
    // Buscar por status
    List<Agendamento> findByStatus(StatusAgendamento status);
    
    // Buscar todos os agendamentos com relacionamentos carregados
    @Query("SELECT DISTINCT a FROM Agendamento a LEFT JOIN FETCH a.paciente LEFT JOIN FETCH a.psicologo ORDER BY a.dataHora")
    List<Agendamento> findAllWithRelations();
    
    // Buscar agendamentos entre datas com relacionamentos carregados
    @Query("SELECT DISTINCT a FROM Agendamento a LEFT JOIN FETCH a.paciente LEFT JOIN FETCH a.psicologo WHERE a.dataHora BETWEEN :inicio AND :fim ORDER BY a.dataHora")
    List<Agendamento> buscarPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
    
    // Buscar agendamentos futuros de um psicólogo
    @Query("SELECT a FROM Agendamento a WHERE a.psicologo = :psicologo AND a.dataHora >= :agora ORDER BY a.dataHora")
    List<Agendamento> buscarFuturosPorPsicologo(@Param("psicologo") Psicologo psicologo, @Param("agora") LocalDateTime agora);
    
    // Verificar conflito de horário
    @Query("SELECT a FROM Agendamento a WHERE a.psicologo = :psicologo AND a.dataHora = :dataHora AND a.status NOT IN (com.example.clinica_psicologia.model.Agendamento.StatusAgendamento.CANCELADO, com.example.clinica_psicologia.model.Agendamento.StatusAgendamento.FALTOU)")
    List<Agendamento> verificarConflitoHorario(@Param("psicologo") Psicologo psicologo, @Param("dataHora") LocalDateTime dataHora);
}
