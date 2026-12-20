-- ============================================================================
-- IMMAPA Management System - Initial Schema (V1)
-- ============================================================================

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(80) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(30) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cabinet_periods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    start_year INT NOT NULL,
    end_year INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    owner_user_id BIGINT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_cabinet_periods_name UNIQUE (name),
    CONSTRAINT fk_cabinet_periods_owner FOREIGN KEY (owner_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_cabinet_periods_owner (owner_user_id),
    INDEX idx_cabinet_periods_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE divisions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    head_name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_divisions_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    INDEX idx_divisions_period (cabinet_period_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    division_id BIGINT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    nim VARCHAR(50) NOT NULL,
    role_title VARCHAR(100) NOT NULL,
    batch_year VARCHAR(20) NOT NULL,
    join_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    email VARCHAR(150) NULL,
    phone VARCHAR(30) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_members_period_nim UNIQUE (cabinet_period_id, nim),
    CONSTRAINT fk_members_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_members_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT,
    INDEX idx_members_period (cabinet_period_id),
    INDEX idx_members_division (division_id),
    INDEX idx_members_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE member_status_histories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    previous_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    reason TEXT NULL,
    changed_by_user_id BIGINT NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msh_member FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE,
    CONSTRAINT fk_msh_user FOREIGN KEY (changed_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_msh_member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_programs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    division_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    lead_name VARCHAR(150) NOT NULL,
    lead_member_id BIGINT NULL,
    scheduled_date DATE NOT NULL,
    scheduled_time TIME NOT NULL,
    location VARCHAR(200) NOT NULL,
    description TEXT NULL,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_wp_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_wp_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_wp_lead_member FOREIGN KEY (lead_member_id) REFERENCES members (id) ON DELETE SET NULL,
    INDEX idx_wp_period (cabinet_period_id),
    INDEX idx_wp_division (division_id),
    INDEX idx_wp_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_program_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_program_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    task_role VARCHAR(120) NOT NULL,
    task_description TEXT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_wpm_wp_member UNIQUE (work_program_id, member_id),
    CONSTRAINT fk_wpm_wp FOREIGN KEY (work_program_id) REFERENCES work_programs (id) ON DELETE CASCADE,
    CONSTRAINT fk_wpm_member FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE program_monitorings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_program_id BIGINT NOT NULL,
    division_id BIGINT NOT NULL,
    lead_name VARCHAR(150) NOT NULL,
    execution_datetime DATETIME NOT NULL,
    location VARCHAR(200) NOT NULL,
    monitoring_date DATE NOT NULL,
    supervisor_name VARCHAR(150) NOT NULL,
    supervisor_user_id BIGINT NULL,
    total_score INT NOT NULL,
    category VARCHAR(30) NOT NULL,
    strengths TEXT NULL,
    weaknesses TEXT NULL,
    recommendations TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pm_wp FOREIGN KEY (work_program_id) REFERENCES work_programs (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pm_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pm_supervisor FOREIGN KEY (supervisor_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_pm_wp (work_program_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE monitoring_indicators (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    max_score INT NOT NULL DEFAULT 20,
    order_index INT NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uk_mi_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO monitoring_indicators (code, name, description, max_score, order_index, active) VALUES
('IND_1', 'Target peserta tercapai', 'Kesesuaian jumlah dan sasaran peserta dengan target kegiatan', 20, 1, 1),
('IND_2', 'Tepat waktu', 'Ketepatan waktu mulai, pelaksanaan, dan penutupan kegiatan', 20, 2, 1),
('IND_3', 'Keterlibatan anggota', 'Partisipasi aktif dan koordinasi panitia/anggota dalam kegiatan', 20, 3, 1),
('IND_4', 'Kualitas pelaksanaan kegiatan', 'Kualitas teknis, alur acara, dan kesiapan perlengkapan kegiatan', 20, 4, 1),
('IND_5', 'Tujuan kegiatan tercapai', 'Ketercapaian output dan tujuan utama program kerja', 20, 5, 1);

CREATE TABLE program_monitoring_scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    program_monitoring_id BIGINT NOT NULL,
    indicator_id BIGINT NOT NULL,
    score INT NOT NULL,
    evaluation_note TEXT NULL,
    CONSTRAINT uk_pms_monitoring_indicator UNIQUE (program_monitoring_id, indicator_id),
    CONSTRAINT fk_pms_monitoring FOREIGN KEY (program_monitoring_id) REFERENCES program_monitorings (id) ON DELETE CASCADE,
    CONSTRAINT fk_pms_indicator FOREIGN KEY (indicator_id) REFERENCES monitoring_indicators (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE member_evaluations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    work_program_id BIGINT NOT NULL,
    attendance_score INT NOT NULL,
    participation_score INT NOT NULL,
    responsibility_score INT NOT NULL,
    contribution_score INT NOT NULL,
    final_score DECIMAL(5, 2) NOT NULL,
    evaluator_note TEXT NULL,
    quarter VARCHAR(10) NOT NULL,
    evaluated_by_user_id BIGINT NULL,
    evaluated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_me_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_me_member FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE RESTRICT,
    CONSTRAINT fk_me_wp FOREIGN KEY (work_program_id) REFERENCES work_programs (id) ON DELETE RESTRICT,
    CONSTRAINT fk_me_evaluator FOREIGN KEY (evaluated_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_me_period_quarter (cabinet_period_id, quarter)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE best_staff_awards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    quarter VARCHAR(10) NOT NULL,
    member_id BIGINT NOT NULL,
    division_id BIGINT NOT NULL,
    final_score DECIMAL(5, 2) NOT NULL,
    rank_position INT NOT NULL,
    notes TEXT NULL,
    awarded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bsa_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bsa_member FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bsa_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE best_division_awards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    division_id BIGINT NOT NULL,
    average_score DECIMAL(5, 2) NOT NULL,
    rank_position INT NOT NULL,
    notes TEXT NULL,
    awarded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bda_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bda_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE aspirations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    is_anonymous TINYINT(1) NOT NULL DEFAULT 1,
    sender_name VARCHAR(150) NULL,
    division_id BIGINT NULL,
    category VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    body TEXT NOT NULL,
    suggestion TEXT NULL,
    status VARCHAR(30) NOT NULL,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_asp_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_asp_division FOREIGN KEY (division_id) REFERENCES divisions (id) ON DELETE SET NULL,
    INDEX idx_asp_period_status (cabinet_period_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE aspiration_status_histories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aspiration_id BIGINT NOT NULL,
    previous_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    internal_note TEXT NULL,
    changed_by_user_id BIGINT NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ash_aspiration FOREIGN KEY (aspiration_id) REFERENCES aspirations (id) ON DELETE CASCADE,
    CONSTRAINT fk_ash_user FOREIGN KEY (changed_by_user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE period_access_grants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cabinet_period_id BIGINT NOT NULL,
    grantee_identifier VARCHAR(150) NOT NULL,
    grantee_user_id BIGINT NULL,
    permission_level VARCHAR(20) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    granted_by_user_id BIGINT NULL,
    granted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at DATETIME NULL,
    CONSTRAINT fk_pag_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pag_grantee FOREIGN KEY (grantee_user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_pag_grantor FOREIGN KEY (granted_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_pag_lookup (cabinet_period_id, grantee_user_id, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE access_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    period_access_grant_id BIGINT NULL,
    cabinet_period_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL,
    actor_user_id BIGINT NULL,
    target_identifier VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aal_grant FOREIGN KEY (period_access_grant_id) REFERENCES period_access_grants (id) ON DELETE SET NULL,
    CONSTRAINT fk_aal_period FOREIGN KEY (cabinet_period_id) REFERENCES cabinet_periods (id) ON DELETE RESTRICT,
    CONSTRAINT fk_aal_actor FOREIGN KEY (actor_user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_aal_period (cabinet_period_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE organization_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL,
    setting_value TEXT NOT NULL,
    description VARCHAR(255) NULL,
    updated_by_user_id BIGINT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_os_key UNIQUE (setting_key),
    CONSTRAINT fk_os_user FOREIGN KEY (updated_by_user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
