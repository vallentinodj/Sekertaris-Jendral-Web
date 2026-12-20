package com.immapa.management.repository;

import com.immapa.management.entity.MonitoringIndicator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitoringIndicatorRepository extends JpaRepository<MonitoringIndicator, Long> {
    List<MonitoringIndicator> findByActiveTrueOrderByOrderIndexAsc();
    Optional<MonitoringIndicator> findByCode(String code);
}
