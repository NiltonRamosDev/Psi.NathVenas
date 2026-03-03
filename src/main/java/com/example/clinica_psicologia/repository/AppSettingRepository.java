package com.example.clinica_psicologia.repository;

import com.example.clinica_psicologia.model.AppSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppSettingRepository extends JpaRepository<AppSetting, Long> {
    Optional<AppSetting> findByKeyName(String keyName);
}

