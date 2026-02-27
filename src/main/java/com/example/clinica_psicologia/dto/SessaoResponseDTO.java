// src/main/java/com/example/clinica_psicologia/dto/SessaoResponseDTO.java
package com.example.clinica_psicologia.dto;

import java.time.LocalDateTime;

public class SessaoResponseDTO {
    private Long id;
    private Long pacienteId;
    private String pacienteNome;
    private Long psicologoId;
    private String psicologoNome;
    private Long agendamentoId;
    private LocalDateTime dataHora;
    private Integer duracaoMinutos;
    private String observacoes;
    private Boolean pago;
    private LocalDateTime createdAt;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    
    public String getPacienteNome() { return pacienteNome; }
    public void setPacienteNome(String pacienteNome) { this.pacienteNome = pacienteNome; }
    
    public Long getPsicologoId() { return psicologoId; }
    public void setPsicologoId(Long psicologoId) { this.psicologoId = psicologoId; }
    
    public String getPsicologoNome() { return psicologoNome; }
    public void setPsicologoNome(String psicologoNome) { this.psicologoNome = psicologoNome; }
    
    public Long getAgendamentoId() { return agendamentoId; }
    public void setAgendamentoId(Long agendamentoId) { this.agendamentoId = agendamentoId; }
    
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    
    public Integer getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(Integer duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }
    
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    
    public Boolean getPago() { return pago; }
    public void setPago(Boolean pago) { this.pago = pago; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}