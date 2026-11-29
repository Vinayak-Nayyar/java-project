-- ============================================================
-- NEXUS: resume storage, ATS history and external (live) jobs
-- The backend creates these automatically on startup (CREATE TABLE IF NOT EXISTS),
-- so running this file is optional. It never drops or alters existing tables.
-- ============================================================
USE placement_management;

CREATE TABLE IF NOT EXISTS student_resumes (
    student_id INT NOT NULL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    size_bytes INT NOT NULL,
    file_data LONGBLOB NOT NULL,
    extracted_text LONGTEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resume_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS resume_analyses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    target_label VARCHAR(255),
    score INT NOT NULL,
    engine VARCHAR(50) NOT NULL,
    result_json LONGTEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_analysis_student (student_id),
    CONSTRAINT fk_analysis_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS external_jobs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    source VARCHAR(30) NOT NULL,
    source_job_id VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    company VARCHAR(255),
    location VARCHAR(255),
    job_type VARCHAR(100),
    category VARCHAR(150),
    tags VARCHAR(1000),
    salary_text VARCHAR(255),
    description MEDIUMTEXT,
    apply_url VARCHAR(1000) NOT NULL,
    published_at DATETIME,
    fetched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    active TINYINT(1) NOT NULL DEFAULT 1,
    UNIQUE KEY uq_external_source_job (source, source_job_id),
    INDEX idx_external_active_pub (active, published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS external_job_sync_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    source VARCHAR(30) NOT NULL,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fetched INT NOT NULL DEFAULT 0,
    inserted INT NOT NULL DEFAULT 0,
    updated INT NOT NULL DEFAULT 0,
    deactivated INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    message VARCHAR(500)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
