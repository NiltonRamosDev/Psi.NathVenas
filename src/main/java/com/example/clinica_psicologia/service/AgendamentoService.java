package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Agendamento.StatusAgendamento;
import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.model.Psicologo;
import com.example.clinica_psicologia.repository.AgendamentoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final PacienteService pacienteService;
    private final PsicologoService psicologoService;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            PacienteService pacienteService,
            PsicologoService psicologoService) {

        this.agendamentoRepository = agendamentoRepository;
        this.pacienteService = pacienteService;
        this.psicologoService = psicologoService;
    }

    
    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAllWithRelations();
    }
    
    public Optional<Agendamento> buscarPorId(Long id) {
        return agendamentoRepository.findById(id);
    }
    
    public List<Agendamento> buscarPorPaciente(Long pacienteId) {
        Optional<Paciente> paciente = pacienteService.buscarPorId(pacienteId);
        return paciente.map(agendamentoRepository::findByPaciente).orElse(List.of());
    }
    
    public List<Agendamento> buscarPorPsicologo(Long psicologoId) {
        Optional<Psicologo> psicologo = psicologoService.buscarPorId(psicologoId);
        return psicologo.map(agendamentoRepository::findByPsicologo).orElse(List.of());
    }
    
    public List<Agendamento> buscarFuturosPorPsicologo(Long psicologoId) {
        Optional<Psicologo> psicologo = psicologoService.buscarPorId(psicologoId);
        if (psicologo.isPresent()) {
            return agendamentoRepository.buscarFuturosPorPsicologo(psicologo.get(), LocalDateTime.now());
        }
        return List.of();
    }
    
    public List<Agendamento> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return agendamentoRepository.buscarPorPeriodo(inicio, fim);
    }
    
    public List<Agendamento> buscarPorStatus(StatusAgendamento status) {
        return agendamentoRepository.findByStatus(status);
    }
    
    public Agendamento salvar(Agendamento agendamento) {
        // Validar se paciente existe
        if (agendamento.getPaciente().getId() == null || !pacienteService.existe(agendamento.getPaciente().getId())) {
            throw new RuntimeException("Paciente não encontrado!");
        }
        
        // Validar se psicólogo existe e está ativo
        Optional<Psicologo> psicologo = psicologoService.buscarPorId(agendamento.getPsicologo().getId());
        if (psicologo.isEmpty()) {
            throw new RuntimeException("Psicólogo não encontrado!");
        }
        if (!psicologo.get().getAtivo()) {
            throw new RuntimeException("Psicólogo inativo!");
        }
        
        // Verificar conflito de horário
        if (agendamento.getId() == null) {
            List<Agendamento> conflitos = agendamentoRepository.verificarConflitoHorario(
                psicologo.get(), 
                agendamento.getDataHora()
            );
            if (!conflitos.isEmpty()) {
                throw new RuntimeException("Já existe um agendamento neste horário para este psicólogo!");
            }
        }
        
        return agendamentoRepository.save(agendamento);
    }
    
    public void deletar(Long id) {
        agendamentoRepository.deleteById(id);
    }
    
    public Agendamento atualizarStatus(Long id, StatusAgendamento status) {
        Optional<Agendamento> agendamento = agendamentoRepository.findById(id);
        if (agendamento.isPresent()) {
            agendamento.get().setStatus(status);
            return agendamentoRepository.save(agendamento.get());
        }
        throw new RuntimeException("Agendamento nao encontrado.");
    }
    
    public Agendamento cancelar(Long id) {
        return atualizarStatus(id, StatusAgendamento.CANCELADO);
    }
    
    public Agendamento confirmar(Long id) {
        return atualizarStatus(id, StatusAgendamento.CONFIRMADO);
    }

    public long contarTodos() {
        return agendamentoRepository.count();
    }

    public List<Agendamento> buscarProximos() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limite = agora.plusDays(30);

        return buscarPorPeriodo(agora, limite);
    }

}
