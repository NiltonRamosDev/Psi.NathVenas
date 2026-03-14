package com.example.clinica_psicologia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
// import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "psicologos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Psicologo extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false)
    private String nome;
    
    @NotBlank(message = "CRP é obrigatório")
    @Column(name = "crp", unique = true, nullable = false)
    private String crp;
    
    @Email(message = "Email inválido")
    @Column(nullable = false)
    private String email;
    
    @NotBlank(message = "Celular é obrigatório")
    private String telefone;
    
    @NotBlank(message = "Especialização é obrigatória")
    @Column(name = "especializacao")
    private String especializacao;
    
    @Column(columnDefinition = "TEXT")
    private String formacao;
    
    @Column(columnDefinition = "TEXT")
    private String biografia;
    
    @Column(name = "ativo")
    private Boolean ativo = true;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;
    
    // RELACIONAMENTOS COM @JsonIgnore (ESSENCIAL!)
    @OneToMany(mappedBy = "psicologo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Agendamento> agendamentos = new ArrayList<>();
    
    @OneToMany(mappedBy = "psicologo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Sessao> sessoes = new ArrayList<>();
    
}
