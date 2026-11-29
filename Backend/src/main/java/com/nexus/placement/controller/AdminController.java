package com.nexus.placement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Real dashboard numbers for administrators, read straight from MySQL.
 * Access is restricted to the ADMIN role by AuthInterceptor (/api/admin/**).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JdbcTemplate jdbc;

    @Autowired
    public AdminController(@Qualifier("existingJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalStudents", count("SELECT COUNT(*) FROM students"));
        out.put("totalCompanies", count("SELECT COUNT(*) FROM companies"));
        out.put("totalJobs", count("SELECT COUNT(*) FROM jobs"));
        out.put("totalApplications", count("SELECT COUNT(*) FROM applications"));
        out.put("shortlistedCount", count("SELECT COUNT(*) FROM applications WHERE status = 'SHORTLISTED'"));
        out.put("acceptedOffers", count("SELECT COUNT(*) FROM applications WHERE status = 'ACCEPTED'"));
        Double avg = jdbc.queryForObject("SELECT AVG(salary_package) FROM jobs", Double.class);
        out.put("averagePackage", avg == null ? null : Math.round(avg * 100.0) / 100.0);

        List<Map<String, Object>> companies = jdbc.queryForList(
                "SELECT id, name, industry, location FROM companies ORDER BY id DESC LIMIT 6");
        out.put("recentCompanies", companies);

        List<Map<String, Object>> apps = jdbc.queryForList(
                "SELECT a.id, u.name AS studentName, j.title AS jobTitle, c.name AS companyName, " +
                "a.status AS status, a.applied_date AS appliedDate " +
                "FROM applications a " +
                "JOIN students s ON s.id = a.student_id " +
                "JOIN users u ON u.id = s.user_id " +
                "JOIN jobs j ON j.id = a.job_id " +
                "JOIN companies c ON c.id = j.company_id " +
                "ORDER BY a.applied_date DESC LIMIT 10");
        out.put("recentApplications", apps);
        return ResponseEntity.ok(out);
    }

    private long count(@org.springframework.lang.NonNull String sql) {
        Long n = jdbc.queryForObject(sql, Long.class);
        return n == null ? 0 : n;
    }
}
