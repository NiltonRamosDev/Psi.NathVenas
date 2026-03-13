package com.example.clinica_psicologia.config;

import com.example.clinica_psicologia.model.*;
import com.example.clinica_psicologia.repository.PacienteRepository;
import com.example.clinica_psicologia.repository.PsicologoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!prod")
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private PacienteRepository pacienteRepository;
    
    @Autowired
    private PsicologoRepository psicologoRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Criar dados de exemplo apenas se o banco estiver vazio
        if (pacienteRepository.count() == 0 && psicologoRepository.count() == 0) {
            criarDadosExemplo();
        }
    }
    
    private void criarDadosExemplo() {
        // Criar Psicólogos
        /*Psicologo psicologo1 = new Psicologo();
        psicologo1.setNome("Dr. João Silva");
        psicologo1.setCrp("06/123456");
        psicologo1.setEmail("joao.silva@clinica.com");
        psicologo1.setTelefone("(11) 98765-4321");
        psicologo1.setEspecializacao("Psicologia Clínica");
        psicologo1.setAtivo(false);
        psicologo1 = psicologoRepository.save(psicologo1);
        
        Psicologo psicologo2 = new Psicologo();
        psicologo2.setNome("Dra. Maria Santos");
        psicologo2.setCrp("06/234567");
        psicologo2.setEmail("maria.santos@clinica.com");
        psicologo2.setTelefone("(11) 98765-4322");
        psicologo2.setEspecializacao("Psicologia Infantil");
        psicologo2.setAtivo(false);
        psicologo2 = psicologoRepository.save(psicologo2);*/

        Psicologo psicologo1 = new Psicologo();
        psicologo1.setNome("Dra. Nathalia Venas");
        psicologo1.setCrp("06/765732");
        psicologo1.setEmail("nathalia.venas@hotmail.com");
        psicologo1.setTelefone("(71) 99901-5982");
        psicologo1.setEspecializacao("Psicologia Clínica");
        psicologo1.setAtivo(true);
        psicologo1 = psicologoRepository.save(psicologo1);        
        
        // Criar Pacientes
        Paciente paciente1 = new Paciente();
        paciente1.setNome("Paciente Exemplo");
        paciente1.setCpf("123.456.789-00");
        paciente1.setEmail("paciente.exemplo@email.com.br");
        paciente1.setTelefone("(71) 91234-5678");
        paciente1.setDataNascimento(LocalDate.of(1990, 5, 15));
        paciente1.setEndereco("Rua das Flores, 123 - Salvador/BA");
        paciente1.setFotoUrl("/images/default-patient-photo.png");
        paciente1 = pacienteRepository.save(paciente1);
        
        /*Paciente paciente2 = new Paciente();
        paciente2.setNome("Carlos Pereira");
        paciente2.setCpf("987.654.321-00");
        paciente2.setEmail("carlos.pereira@email.com");
        paciente2.setTelefone("(11) 92345-6789");
        paciente2.setDataNascimento(LocalDate.of(1985, 8, 20));
        paciente2.setEndereco("Av. Paulista, 1000 - São Paulo/SP");
        paciente2 = pacienteRepository.save(paciente2);*/
        
        System.out.println("✅ Dados de exemplo criados com sucesso!");
        System.out.println("   - 2 Psicólogos");
        System.out.println("   - 2 Pacientes");
    }
}
