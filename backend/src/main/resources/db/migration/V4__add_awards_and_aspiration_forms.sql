-- ============================================================================
-- IMMAPA Management System - Awards & Aspiration Forms
-- ============================================================================

CREATE TABLE awards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    award_type VARCHAR(20) NOT NULL,
    quarter VARCHAR(10) NULL,
    member_id BIGINT NULL,
    division_id BIGINT NULL,
    score DECIMAL(5, 2) NOT NULL,
    rank_position INT NOT NULL,
    notes TEXT NULL,
    awarded_by_user_id BIGINT NULL,
    awarded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_awards_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_awards_member FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE RESTRICT,
    CONSTRAINT fk_awards_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_awards_user FOREIGN KEY (awarded_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_awards_period_type (cabinet_period_id, award_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE aspiration_forms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NULL,
    public_token VARCHAR(64) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    allow_anonymous TINYINT(1) NOT NULL DEFAULT 1,
    created_by_user_id BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_af_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_af_user FOREIGN KEY (created_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_af_period_status (cabinet_period_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE aspirations
    ADD COLUMN aspiration_form_id BIGINT NULL AFTER cabinet_period_id,
    ADD COLUMN member_id BIGINT NULL AFTER sender_name,
    ADD CONSTRAINT fk_aspirations_form FOREIGN KEY (aspiration_form_id) REFERENCES aspiration_forms (id) ON DELETE SET NULL,
    ADD CONSTRAINT fk_aspirations_member FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE SET NULL;
