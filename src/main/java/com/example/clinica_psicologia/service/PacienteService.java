package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.model.Paciente;
import com.example.clinica_psicologia.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    public Optional<Paciente> buscarPorId(Long id) {
        return pacienteRepository.findById(id);
    }

    public Optional<Paciente> buscarPorCpf(String cpf) {
        return pacienteRepository.findByCpf(cpf);
    }

    public List<Paciente> buscarPorNome(String nome) {
        return pacienteRepository.findByNomeContainingIgnoreCase(nome);
    }

    public List<Paciente> buscarPorTermo(String termo) {
        return pacienteRepository.buscarPorTermo(termo);
    }

    public Paciente salvar(Paciente paciente) {
        if (paciente.getId() == null) {
            Optional<Paciente> existente =
                    pacienteRepository.findByCpf(paciente.getCpf());

            if (existente.isPresent()) {
                throw new RuntimeException("CPF já cadastrado!");
            }
        } else {
            Optional<Paciente> existente =
                    pacienteRepository.findByCpf(paciente.getCpf());

            if (existente.isPresent()
                    && !existente.get().getId().equals(paciente.getId())) {

                throw new RuntimeException(
                        "CPF já cadastrado para outro paciente!"
                );
            }
        }

        return pacienteRepository.save(paciente);
    }

    public void deletar(Long id) {
        pacienteRepository.deleteById(id);
    }

    public boolean existe(Long id) {
        return pacienteRepository.existsById(id);
    }

    public long contarTodos() {
        return pacienteRepository.count();
    }
}
