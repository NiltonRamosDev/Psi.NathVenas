package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.model.Psicologo;
import com.example.clinica_psicologia.model.Sessao;
import com.example.clinica_psicologia.repository.SessaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SessaoService {

    private final SessaoRepository sessaoRepository;
    private final PacienteService pacienteService;
    private final PsicologoService psicologoService;

    public SessaoService(
            SessaoRepository sessaoRepository,
            PacienteService pacienteService,
            PsicologoService psicologoService) {

        this.sessaoRepository = sessaoRepository;
        this.pacienteService = pacienteService;
        this.psicologoService = psicologoService;
    }
    
    public List<Sessao> listarTodos() {
        return sessaoRepository.findAllWithRelations();
    }
    
    public Optional<Sessao> buscarPorId(Long id) {
        return sessaoRepository.findById(id);
    }

    public List<Sessao> buscarPorPaciente(Long pacienteId) {
        Optional<Paciente> paciente =
                pacienteService.buscarPorId(pacienteId);

        return paciente
                .map(sessaoRepository::findByPaciente)
                .orElse(List.of());
    }

    public List<Sessao> buscarPorPsicologo(Long psicologoId) {
        Optional<Psicologo> psicologo =
                psicologoService.buscarPorId(psicologoId);

        return psicologo
                .map(sessaoRepository::findByPsicologo)
                .orElse(List.of());
    }
    
    public List<Sessao> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return sessaoRepository.buscarPorPeriodo(inicio, fim);
    }
    
    public Sessao salvar(Sessao sessao) {
        // Validar se paciente existe
        if (sessao.getPaciente().getId() == null || !pacienteService.existe(sessao.getPaciente().getId())) {
            throw new RuntimeException("Paciente não encontrado!");
        }
        
        // Validar se psicólogo existe e está ativo
        Optional<com.example.clinica_psicologia.model.Psicologo> psicologo = psicologoService.buscarPorId(sessao.getPsicologo().getId());
        if (psicologo.isEmpty()) {
            throw new RuntimeException("Psicólogo não encontrado!");
        }
        if (!psicologo.get().getAtivo()) {
            throw new RuntimeException("Psicólogo inativo!");
        }
        
        return sessaoRepository.save(sessao);
    }
    
    public void deletar(Long id) {
        sessaoRepository.deleteById(id);
    }
    
    public void marcarComoPago(Long id) {
        Optional<Sessao> sessao = sessaoRepository.findById(id);
        if (sessao.isPresent()) {
            sessao.get().setPago(true);
            sessaoRepository.save(sessao.get());
        }
    }
    
    public Double calcularReceitaPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        Double receita = sessaoRepository.calcularReceitaPorPeriodo(inicio, fim);
        return receita != null ? receita : 0.0;
    }

    public long contarTodos() {
        return sessaoRepository.count();
    }

}
