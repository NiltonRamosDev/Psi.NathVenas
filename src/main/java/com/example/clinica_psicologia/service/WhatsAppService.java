package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.model.Agendamento;
import com.example.clinica_psicologia.model.Paciente;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

@Service
public class WhatsAppService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppSettingService appSettingService;

    public WhatsAppService(AppSettingService appSettingService) {
        this.appSettingService = appSettingService;
    }

    public String buildConfirmationLink(Agendamento agendamento) {
        if (agendamento == null || agendamento.getPaciente() == null || agendamento.getDataHora() == null) {
            return null;
        }

        String normalizedPhone = normalizePhone(agendamento.getPaciente());
        if (normalizedPhone == null) {
            return null;
        }

        String template = appSettingService.getWhatsappConfirmationTemplate();
        String message = applyTemplate(template, agendamento);
        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);

        return "https://api.whatsapp.com/send/?phone=" + normalizedPhone
                + "&text=" + encodedMessage
                + "&type=phone_number&app_absent=0";
    }

    public String normalizePhone(Paciente paciente) {
        if (paciente == null || paciente.getTelefone() == null) {
            return null;
        }

        String digits = paciente.getTelefone().replaceAll("\\D", "");
        if (digits.isBlank()) {
            return null;
        }

        if (!digits.startsWith("55")) {
            digits = "55" + digits;
        }

        if (digits.length() < 12 || digits.length() > 13) {
            return null;
        }

        return digits;
    }

    private String applyTemplate(String template, Agendamento agendamento) {
        String pacienteNome = agendamento.getPaciente() != null ? agendamento.getPaciente().getNome() : "";
        String psicologoNome = agendamento.getPsicologo() != null ? agendamento.getPsicologo().getNome() : "";
        String data = agendamento.getDataHora().format(DATE_FORMAT);
        String hora = agendamento.getDataHora().format(TIME_FORMAT);
        String dataHora = agendamento.getDataHora().format(DATE_TIME_FORMAT);

        return template
                .replace("{paciente_nome}", pacienteNome)
                .replace("{psicologo_nome}", psicologoNome)
                .replace("{data}", data)
                .replace("{hora}", hora)
                .replace("{data_hora}", dataHora);
    }
}

