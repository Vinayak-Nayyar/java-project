package com.nexus.placement.config;

import com.nexus.placement.util.AppLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Creates the NEXUS tables added after the original schema (resumes, ATS history, external jobs)
 * if they do not exist yet. Only CREATE TABLE IF NOT EXISTS is used: existing tables and data are
 * never altered or dropped. The same DDL is kept in Database/migration_resume_ats_external_jobs.sql.
 */
@Component
public class SchemaInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    @Autowired
    public SchemaInitializer(@Qualifier("existingJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            jdbc.execute("CREATE TABLE IF NOT EXISTS student_resumes (" +
                    "student_id INT NOT NULL PRIMARY KEY, " +
                    "file_name VARCHAR(255) NOT NULL, " +
                    "size_bytes INT NOT NULL, " +
                    "file_data LONGBLOB NOT NULL, " +
                    "extracted_text LONGTEXT, " +
                    "uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "CONSTRAINT fk_resume_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            jdbc.execute("CREATE TABLE IF NOT EXISTS resume_analyses (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "student_id INT NOT NULL, " +
                    "target_label VARCHAR(255), " +
                    "score INT NOT NULL, " +
                    "engine VARCHAR(50) NOT NULL, " +
                    "result_json LONGTEXT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "INDEX idx_analysis_student (student_id), " +
                    "CONSTRAINT fk_analysis_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            jdbc.execute("CREATE TABLE IF NOT EXISTS external_jobs (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "source VARCHAR(30) NOT NULL, " +
                    "source_job_id VARCHAR(100) NOT NULL, " +
                    "title VARCHAR(255) NOT NULL, " +
                    "company VARCHAR(255), " +
                    "location VARCHAR(255), " +
                    "job_type VARCHAR(100), " +
                    "category VARCHAR(150), " +
                    "tags VARCHAR(1000), " +
                    "salary_text VARCHAR(255), " +
                    "description MEDIUMTEXT, " +
                    "apply_url VARCHAR(1000) NOT NULL, " +
                    "published_at DATETIME, " +
                    "fetched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "last_seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "active TINYINT(1) NOT NULL DEFAULT 1, " +
                    "UNIQUE KEY uq_external_source_job (source, source_job_id), " +
                    "INDEX idx_external_active_pub (active, published_at)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            jdbc.execute("CREATE TABLE IF NOT EXISTS external_job_sync_log (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "source VARCHAR(30) NOT NULL, " +
                    "started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "fetched INT NOT NULL DEFAULT 0, " +
                    "inserted INT NOT NULL DEFAULT 0, " +
                    "updated INT NOT NULL DEFAULT 0, " +
                    "deactivated INT NOT NULL DEFAULT 0, " +
                    "status VARCHAR(20) NOT NULL, " +
                    "message VARCHAR(500)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            AppLogger.info("[SchemaInitializer] Resume, ATS and external-jobs tables are ready.");
        } catch (Exception e) {
            AppLogger.severe("[SchemaInitializer] Could not create supporting tables. Is MySQL running and is the "
                    + "placement_management database present?", e);
        }
    }
}
