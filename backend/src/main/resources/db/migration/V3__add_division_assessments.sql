-- ============================================================================
-- IMMAPA Management System - Division Assessments Table
-- ============================================================================

CREATE TABLE division_assessments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    division_id BIGINT NOT NULL,
    quarter VARCHAR(10) NOT NULL,
    program_monitoring_avg DECIMAL(5, 2) NOT NULL,
    member_attendance_avg DECIMAL(5, 2) NOT NULL,
    member_contribution_avg DECIMAL(5, 2) NOT NULL,
    monitoring_weight DECIMAL(5, 2) NOT NULL,
    attendance_weight DECIMAL(5, 2) NOT NULL,
    contribution_weight DECIMAL(5, 2) NOT NULL,
    final_score DECIMAL(5, 2) NOT NULL,
    evaluator_note TEXT NULL,
    evaluated_by_user_id BIGINT NULL,
    evaluated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_da_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_da_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_da_evaluator FOREIGN KEY (evaluated_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    UNIQUE KEY uk_da_period_division_quarter (cabinet_period_id, division_id, quarter),
    INDEX idx_da_period_quarter (cabinet_period_id, quarter)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
