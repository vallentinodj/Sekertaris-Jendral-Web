package com.immapa.management.repository;

import com.immapa.management.entity.AspirationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AspirationStatusHistoryRepository extends JpaRepository<AspirationStatusHistory, Long> {
    List<AspirationStatusHistory> findByAspirationIdOrderByChangedAtDesc(Long aspirationId);
}
