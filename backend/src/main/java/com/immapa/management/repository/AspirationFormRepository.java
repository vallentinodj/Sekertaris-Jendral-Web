package com.immapa.management.repository;

import com.immapa.management.entity.AspirationForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface AspirationFormRepository extends JpaRepository<AspirationForm, Long>, JpaSpecificationExecutor<AspirationForm> {
    Optional<AspirationForm> findByPublicToken(String publicToken);
    boolean existsByPublicToken(String publicToken);
}
