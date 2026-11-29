package com.nexus.desktop.model;

import java.io.Serializable;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Dedicated serializable snapshot model representing an application-level backup of NEXUS data.
 * Includes data lists, creation metadata, and an SHA-256 integrity checksum.
 */
public class BackupSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String version = "NEXUS-1.0";
    private String createdAt;
    private String adminUser;
    private String description;
    private Map<String, Object> metadata = new LinkedHashMap<>();

    private List<JobDTO> jobs = new ArrayList<>();
    private List<ApplicationDTO> applications = new ArrayList<>();
    private List<StudentDTO> students = new ArrayList<>();
    private List<CompanyDTO> companies = new ArrayList<>();

    private String checksum;

    public BackupSnapshot() {
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public BackupSnapshot(String adminUser, String description,
                          List<JobDTO> jobs, List<ApplicationDTO> applications,
                          List<StudentDTO> students, List<CompanyDTO> companies) {
        this();
        this.adminUser = adminUser;
        this.description = description;
        if (jobs != null) this.jobs.addAll(jobs);
        if (applications != null) this.applications.addAll(applications);
        if (students != null) this.students.addAll(students);
        if (companies != null) this.companies.addAll(companies);

        metadata.put("totalJobs", this.jobs.size());
        metadata.put("totalApplications", this.applications.size());
        metadata.put("totalStudents", this.students.size());
        metadata.put("totalCompanies", this.companies.size());
        metadata.put("os", System.getProperty("os.name"));
        metadata.put("javaVersion", System.getProperty("java.version"));

        this.checksum = calculateChecksum();
    }

    public String calculateChecksum() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String data = version + "|" + createdAt + "|" + (adminUser != null ? adminUser : "") + "|"
                    + jobs.size() + "|" + applications.size() + "|" + students.size() + "|" + companies.size();
            byte[] hash = digest.digest(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString();
        }
    }

    public boolean verifyIntegrity() {
        if (checksum == null) return false;
        return checksum.equalsIgnoreCase(calculateChecksum());
    }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getAdminUser() { return adminUser; }
    public void setAdminUser(String adminUser) { this.adminUser = adminUser; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    public List<JobDTO> getJobs() { return jobs; }
    public void setJobs(List<JobDTO> jobs) { this.jobs = jobs; }

    public List<ApplicationDTO> getApplications() { return applications; }
    public void setApplications(List<ApplicationDTO> applications) { this.applications = applications; }

    public List<StudentDTO> getStudents() { return students; }
    public void setStudents(List<StudentDTO> students) { this.students = students; }

    public List<CompanyDTO> getCompanies() { return companies; }
    public void setCompanies(List<CompanyDTO> companies) { this.companies = companies; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }
}
