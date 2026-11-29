package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.model.Psicologo;
import com.example.clinica_psicologia.repository.PsicologoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PsicologoService {

    private final PsicologoRepository psicologoRepository;

    public PsicologoService(PsicologoRepository psicologoRepository) {
        this.psicologoRepository = psicologoRepository;
    }

    public List<Psicologo> listarTodos() {
        return psicologoRepository.findAll();
    }

    public List<Psicologo> listarAtivos() {
        return psicologoRepository.findByAtivoTrue();
    }

    public Optional<Psicologo> buscarPorId(Long id) {
        return psicologoRepository.findById(id);
    }

    public Optional<Psicologo> buscarPorCrp(String crp) {
        return psicologoRepository.findByCrp(crp);
    }

    public List<Psicologo> buscarPorNome(String nome) {
        return psicologoRepository.findByNomeContainingIgnoreCase(nome);
    }

    public Psicologo salvar(Psicologo psicologo) {
        // Verificar se CRP já existe
        if (psicologo.getId() == null) {
            Optional<Psicologo> existente =
                    psicologoRepository.findByCrp(psicologo.getCrp());

            if (existente.isPresent()) {
                throw new RuntimeException("CRP já cadastrado!");
            }
        } else {
            Optional<Psicologo> existente =
                    psicologoRepository.findByCrp(psicologo.getCrp());

            if (existente.isPresent()
                    && !existente.get().getId().equals(psicologo.getId())) {

                throw new RuntimeException(
                        "CRP já cadastrado para outro psicólogo!"
                );
            }
        }

        return psicologoRepository.save(psicologo);
    }

    public void deletar(Long id) {
        psicologoRepository.deleteById(id);
    }

    public void desativar(Long id) {
        Optional<Psicologo> psicologo =
                psicologoRepository.findById(id);

        if (psicologo.isPresent()) {
            psicologo.get().setAtivo(false);
            psicologoRepository.save(psicologo.get());
        }
    }

    public void ativar(Long id) {
        Optional<Psicologo> psicologo =
                psicologoRepository.findById(id);

        if (psicologo.isPresent()) {
            psicologo.get().setAtivo(true);
            psicologoRepository.save(psicologo.get());
        }
    }

    public long contarTodos() {
        return psicologoRepository.count();
    }
}
