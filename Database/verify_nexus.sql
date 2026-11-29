-- ============================================================
-- NEXUS: read-only checks to run on YOUR MySQL (SELECT / SHOW only, nothing is changed).
-- mysql -u root -p < Database/verify_nexus.sql
-- ============================================================

-- 1. Naukri dataset: is it there, and how big?
USE naukri_jobs;
SHOW TABLES;
DESCRIBE jobs;
SELECT COUNT(*) AS naukri_rows FROM jobs;
SELECT COUNT(DISTINCT uniq_id) AS naukri_distinct_ids FROM jobs;
SELECT COUNT(*) AS rows_missing_title FROM jobs WHERE job_title IS NULL OR TRIM(job_title) = '';
SELECT COUNT(*) AS rows_missing_location FROM jobs WHERE location IS NULL OR TRIM(location) = '';
SELECT uniq_id, job_title, location, job_experience_required, LEFT(key_skills, 60) AS key_skills FROM jobs LIMIT 5;
SHOW INDEX FROM jobs;

-- 2. Keyword searches the app will run (should return counts > 0)
SELECT COUNT(*) AS java_matches FROM jobs WHERE LOWER(job_title) LIKE '%java%' OR LOWER(key_skills) LIKE '%java%';
SELECT COUNT(*) AS python_matches FROM jobs WHERE LOWER(job_title) LIKE '%python%' OR LOWER(key_skills) LIKE '%python%';
SELECT COUNT(*) AS data_analyst_matches FROM jobs WHERE LOWER(job_title) LIKE '%data analyst%';

-- 3. Application database
USE placement_management;
SHOW TABLES;
SELECT COUNT(*) AS users FROM users;
SELECT COUNT(*) AS students FROM students;
SELECT COUNT(*) AS companies FROM companies;
SELECT COUNT(*) AS campus_jobs FROM jobs;
SELECT COUNT(*) AS applications FROM applications;
SELECT role, COUNT(*) FROM users GROUP BY role;

-- 4. Passwords must be BCrypt hashes ($2a$/$2b$/$2y$ prefix, 60 chars). Any row listed here is a problem.
SELECT id, email FROM users WHERE password NOT LIKE '$2%' OR CHAR_LENGTH(password) <> 60;

-- 5. Students must have a user row, and vice versa
SELECT s.id FROM students s LEFT JOIN users u ON u.id = s.user_id WHERE u.id IS NULL;

-- 6. CGPA eligibility spot check: how many campus jobs each student qualifies for by CGPA
SELECT s.id AS student_id, s.cgpa, COUNT(j.id) AS jobs_meeting_min_cgpa
FROM students s LEFT JOIN jobs j ON j.min_cgpa <= s.cgpa AND j.deadline >= CURDATE()
GROUP BY s.id, s.cgpa;

-- 7. New tables created by the backend on first start
SELECT COUNT(*) AS resumes FROM student_resumes;
SELECT COUNT(*) AS live_jobs FROM external_jobs WHERE active = 1;
SELECT source, started_at, fetched, inserted, status, message FROM external_job_sync_log ORDER BY id DESC LIMIT 5;
