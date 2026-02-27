package com.example.clinica_psicologia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@Entity
@Table(name = "sessoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sessao extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Paciente é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    @JsonIgnoreProperties({"agendamentos", "sessoes", "createdAt", "updatedAt"})
    private Paciente paciente;
    
    @NotNull(message = "Psicólogo é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "psicologo_id", nullable = false)
    @JsonIgnoreProperties({"agendamentos", "sessoes", "createdAt", "updatedAt"})
    private Psicologo psicologo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agendamento_id")
    @JsonIgnoreProperties({"paciente", "psicologo", "createdAt", "updatedAt"})
    private Agendamento agendamento;
    
    @NotNull(message = "Data e hora são obrigatórias")
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
    
    @Column(name = "duracao_minutos")
    private Integer duracaoMinutos = 50;
    
    @Column(columnDefinition = "TEXT")
    private String anamnese;
    
    @Column(columnDefinition = "TEXT")
    private String observacoes;
    
    @Column(columnDefinition = "TEXT")
    private String planoTerapeutico;
    
    @Column(name = "valor_sessao")
    private Double valorSessao;
    
    @Column(name = "pago")
    private Boolean pago = false;
    
}
