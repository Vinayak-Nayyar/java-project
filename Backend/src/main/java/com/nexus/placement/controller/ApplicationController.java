package com.nexus.placement.controller;

import com.nexus.placement.model.Application;
import com.nexus.placement.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for Application lifecycle: Submissions, Student History,
 * Admin Applicant Reviews, and Status Updates (Shortlisting/Rejection).
 * Maps to /api/applications.
 */
@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService applicationService = new ApplicationService();

    /**
     * POST /api/applications or /api/applications/apply
     * Student applies for a job with full eligibility and transaction checks.
     */
    @PostMapping({"", "/", "/apply"})
    public ResponseEntity<Map<String, Object>> applyJob(@RequestBody Map<String, Object> request,
                                                       jakarta.servlet.http.HttpServletRequest httpRequest) {
        Map<String, Object> resp = new LinkedHashMap<>();

        int studentId = 0;
        int userId = 0;
        int jobId = 0;

        try {
            if (request.get("userId") != null) {
                userId = ((Number) request.get("userId")).intValue();
            }
            if (request.get("studentId") != null) {
                studentId = ((Number) request.get("studentId")).intValue();
            }
            if (request.get("jobId") != null) {
                jobId = ((Number) request.get("jobId")).intValue();
            } else if (request.get("id") != null) {
                jobId = ((Number) request.get("id")).intValue();
            }
        } catch (Exception e) {
            resp.put("success", false);
            resp.put("message", "Invalid parameter format for studentId, userId, or jobId.");
            return ResponseEntity.badRequest().body(resp);
        }

        // Identity comes from the verified token, never from the request body.
        com.nexus.placement.security.TokenService.Claims claims =
                com.nexus.placement.security.AuthInterceptor.claims(httpRequest);
        if (claims != null && claims.isStudent()) {
            userId = claims.userId();
            studentId = claims.studentId();
        } else if (claims != null && claims.isAdmin()) {
            resp.put("success", false);
            resp.put("message", "Administrators cannot apply to jobs.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(resp);
        }
        if (jobId <= 0) {
            resp.put("success", false);
            resp.put("reason", "JOB_NOT_FOUND");
            resp.put("message", "Valid jobId is required.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
        }

        if (studentId <= 0 && userId <= 0) {
            resp.put("success", false);
            resp.put("reason", "STUDENT_NOT_FOUND");
            resp.put("message", "Valid studentId or userId is required.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
        }

        Map<String, Object> result = applicationService.apply(studentId, jobId, userId);

        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } else {
            String reason = (String) result.get("reason");
            if ("ALREADY_APPLIED".equals(reason)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
            } else if ("CGPA_INELIGIBLE".equals(reason) || "BRANCH_INELIGIBLE".equals(reason)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
            } else if ("NO_VACANCIES".equals(reason) || "DEADLINE_EXPIRED".equals(reason)) {
                return ResponseEntity.status(HttpStatus.GONE).body(result);
            } else if ("JOB_NOT_FOUND".equals(reason) || "STUDENT_NOT_FOUND".equals(reason)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
        }
    }

    /**
     * GET /api/applications/student/{studentId} - View applications submitted by a student.
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Application>> getStudentApplications(@PathVariable int studentId) {
        List<Application> applications = applicationService.getStudentApplications(studentId);
        return ResponseEntity.ok(applications);
    }

    /**
     * GET /api/applications/job/{jobId} - Admin view applicants for a particular job.
     */
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> getJobApplicants(@PathVariable int jobId) {
        List<Application> applicants = applicationService.getJobApplicants(jobId);
        return ResponseEntity.ok(applicants);
    }

    /**
     * PUT /api/applications/{id}/status - Allows administrators to update status (SHORTLISTED, REJECTED).
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable int id,
            @RequestBody Map<String, Object> request) {

        String status = request.get("status") != null ? request.get("status").toString() : null;
        if (status == null || status.trim().isEmpty()) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success", false);
            err.put("message", "Status value is required.");
            return ResponseEntity.badRequest().body(err);
        }

        Map<String, Object> result = applicationService.updateStatus(id, status);

        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}
