package com.immapa.management.repository;

import com.immapa.management.entity.OrganizationSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationSettingRepository extends JpaRepository<OrganizationSetting, Long> {
    Optional<OrganizationSetting> findBySettingKey(String settingKey);
}
