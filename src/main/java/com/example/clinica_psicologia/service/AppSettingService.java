package com.example.clinica_psicologia.service;

import com.example.clinica_psicologia.model.AppSetting;
import com.example.clinica_psicologia.repository.AppSettingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppSettingService {

    public static final String KEY_WHATSAPP_TEMPLATE = "whatsapp.confirmation.template";
    public static final String KEY_WHATSAPP_SEND_ON_CONFIRM = "whatsapp.send.on.confirm";
    public static final String KEY_CLINIC_NAME = "clinic.name";
    public static final String KEY_CLINIC_LOGO_URL = "clinic.logo.url";

    private final AppSettingRepository appSettingRepository;

    @Value("${app.whatsapp.send-on-confirm:false}")
    private boolean defaultSendOnConfirm;

    @Value("${app.whatsapp.confirmation-template:Ola {paciente_nome}, seu agendamento com {psicologo_nome} foi confirmado para {data} as {hora}.}")
    private String defaultConfirmationTemplate;

    public AppSettingService(AppSettingRepository appSettingRepository) {
        this.appSettingRepository = appSettingRepository;
    }

    public String getValue(String key, String defaultValue) {
        return appSettingRepository.findByKeyName(key)
                .map(AppSetting::getValueText)
                .filter(value -> value != null && !value.isBlank())
                .orElse(defaultValue);
    }

    public void setValue(String key, String value) {
        AppSetting setting = appSettingRepository.findByKeyName(key)
                .orElseGet(() -> {
                    AppSetting created = new AppSetting();
                    created.setKeyName(key);
                    return created;
                });
        setting.setValueText(value);
        appSettingRepository.save(setting);
    }

    public boolean isWhatsappSendOnConfirmEnabled() {
        String value = getValue(KEY_WHATSAPP_SEND_ON_CONFIRM, String.valueOf(defaultSendOnConfirm));
        return Boolean.parseBoolean(value);
    }

    public void setWhatsappSendOnConfirmEnabled(boolean enabled) {
        setValue(KEY_WHATSAPP_SEND_ON_CONFIRM, String.valueOf(enabled));
    }

    public String getWhatsappConfirmationTemplate() {
        return getValue(KEY_WHATSAPP_TEMPLATE, defaultConfirmationTemplate);
    }

    public void setWhatsappConfirmationTemplate(String template) {
        setValue(KEY_WHATSAPP_TEMPLATE, template);
    }

    public String getNomeClinica() {
        return getValue(KEY_CLINIC_NAME, "Clínica de Psicologia");
    }

    public void setNomeClinica(String nomeClinica) {
        setValue(KEY_CLINIC_NAME, nomeClinica);
    }

    public String getLogoClinica() {
        return getValue(KEY_CLINIC_LOGO_URL, "/images/logo_psinathvenas.png");
    }

    public void setLogoClinica(String logoClinica) {
        setValue(KEY_CLINIC_LOGO_URL, logoClinica);
    }
}
