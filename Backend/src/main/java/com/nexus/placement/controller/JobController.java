package com.nexus.placement.controller;

import com.nexus.placement.model.Job;
import com.nexus.placement.model.NaukriJob;
import com.nexus.placement.service.JobService;
import com.nexus.placement.service.NaukriJobService;
import com.nexus.placement.util.AppLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for Job management operations.
 * Connects both:
 * 1. Naukri.com 30,000 live market job listings (from naukri_jobs database)
 * 2. NEXUS campus placement drive opportunities (from placement_management database)
 */
@RestController
@RequestMapping("/api")
public class JobController {

    private final JobService jobService;
    private final NaukriJobService naukriJobService;

    @Autowired
    public JobController(JobService jobService, NaukriJobService naukriJobService) {
        this.jobService = jobService;
        this.naukriJobService = naukriJobService;
    }

    /**
     * GET /api/jobs - Retrieve job listings.
     * Supports pagination, search by title/keywords, and filters by location, experience, and role category.
     * Defaults to the live Naukri 30,000 dataset.
     * When source="campus" or branch is filtered without page, returns campus placement jobs.
     */
    @GetMapping("/jobs")
    public ResponseEntity<?> getJobs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String roleCategory,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false, defaultValue = "false") boolean filterExpired,
            @RequestParam(required = false) String source) {

        // Check if caller explicitly requested campus placement jobs
        if ("campus".equalsIgnoreCase(source) || "placement".equalsIgnoreCase(source) ||
                (branch != null && !branch.trim().isEmpty() && page == null && location == null && experience == null && roleCategory == null)) {
            List<Job> campusJobs;
            if ((search != null && !search.trim().isEmpty()) ||
                    (branch != null && !branch.trim().isEmpty() && !branch.equalsIgnoreCase("ALL")) ||
                    (category != null && !category.trim().isEmpty())) {
                campusJobs = jobService.getJobsByFilters(search, branch, category, sortBy);
            } else {
                campusJobs = jobService.getAllJobs(filterExpired, sortBy);
            }
            return ResponseEntity.ok(campusJobs);
        }

        // Live Naukri jobs dataset (default)
        int targetPage = (page != null && page > 0) ? page : 1;
        int targetSize = (size != null && size > 0) ? size : 12;
        String effRoleCategory = (roleCategory != null && !roleCategory.trim().isEmpty()) ? roleCategory : category;

        Map<String, Object> pageData = naukriJobService.getJobs(search, location, experience, effRoleCategory, targetPage, targetSize);
        return ResponseEntity.ok(pageData);
    }

    /**
     * GET /api/jobs/filters - Returns distinct filter values (locations, role categories, experiences)
     * for the explore jobs search filters.
     */
    @GetMapping("/jobs/filters")
    public ResponseEntity<Map<String, List<String>>> getJobFilterOptions() {
        return ResponseEntity.ok(naukriJobService.getFilterOptions());
    }

    /**
     * GET /api/jobs/campus - Explicit endpoint to retrieve campus placement jobs.
     */
    @GetMapping("/jobs/campus")
    public ResponseEntity<List<Job>> getCampusJobs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "false") boolean filterExpired) {

        List<Job> jobs = jobService.getJobsByFilters(search, branch, category, sortBy);
        return ResponseEntity.ok(jobs);
    }

    /**
     * GET /api/jobs/eligible/{studentId} - Return campus jobs for which student satisfies eligibility criteria.
     */
    @GetMapping("/jobs/eligible/{studentId}")
    public ResponseEntity<List<Job>> getEligibleJobs(@PathVariable int studentId) {
        List<Job> eligibleJobs = jobService.getEligibleJobsForStudent(studentId);
        return ResponseEntity.ok(eligibleJobs);
    }

    /**
     * GET /api/jobs/{idOrUniqId} - Retrieve job details by unique ID (Naukri 32-char hex ID or campus integer ID).
     */
    @GetMapping("/jobs/{idOrUniqId}")
    public ResponseEntity<?> getJobById(@PathVariable String idOrUniqId) {
        if (idOrUniqId == null || idOrUniqId.trim().isEmpty()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status", "BAD_REQUEST");
            error.put("message", "Invalid job ID provided.");
            return ResponseEntity.badRequest().body(error);
        }

        // 1. Check if it matches a Naukri job by uniq_id
        NaukriJob naukriJob = naukriJobService.getJobByUniqId(idOrUniqId);
        if (naukriJob != null) {
            return ResponseEntity.ok(naukriJob);
        }

        // 2. Check if numeric for campus job
        try {
            int numericId = Integer.parseInt(idOrUniqId);
            Job campusJob = jobService.getJobById(numericId);
            if (campusJob != null) {
                return ResponseEntity.ok(campusJob);
            }
        } catch (NumberFormatException ignored) {
            // Not a numeric ID
        }

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("status", "NOT_FOUND");
        error.put("message", "Job opportunity not found with ID: " + idOrUniqId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * POST /api/jobs/{id}/apply - Directly applies for a job by path ID.
     */
    @PostMapping("/jobs/{id}/apply")
    public ResponseEntity<Map<String, Object>> applyForJob(
            @PathVariable int id,
            @RequestBody(required = false) Map<String, Object> body,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        Map<String, Object> req = body != null ? new LinkedHashMap<>(body) : new LinkedHashMap<>();
        req.put("jobId", id);
        ApplicationController appController = new ApplicationController();
        return appController.applyJob(req, httpRequest);
    }

    /**
     * GET /api/companies/{companyId}/jobs - Retrieve campus jobs by company.
     */
    @GetMapping("/companies/{companyId}/jobs")
    public ResponseEntity<List<Job>> getJobsByCompany(@PathVariable int companyId) {
        List<Job> jobs = jobService.getJobsByCompany(companyId);
        return ResponseEntity.ok(jobs);
    }

    /**
     * POST /api/jobs - Create a new campus placement job opportunity.
     */
    @PostMapping("/jobs")
    public ResponseEntity<?> createJob(@RequestBody Job job) {
        Map<String, Object> resp = new LinkedHashMap<>();

        // Validation
        if (job.getTitle() == null || job.getTitle().trim().isEmpty()) {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", "Job title is required.");
            return ResponseEntity.badRequest().body(resp);
        }
        if (job.getCompanyId() <= 0) {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", "Valid company ID is required.");
            return ResponseEntity.badRequest().body(resp);
        }
        if (job.getSalaryPackage() == null || job.getSalaryPackage().compareTo(BigDecimal.ZERO) <= 0) {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", "Valid salary package (LPA) is required.");
            return ResponseEntity.badRequest().body(resp);
        }
        if (job.getLocation() == null || job.getLocation().trim().isEmpty()) {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", "Location is required.");
            return ResponseEntity.badRequest().body(resp);
        }
        if (job.getDeadline() == null) {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", "Application deadline is required.");
            return ResponseEntity.badRequest().body(resp);
        }

        int generatedId = jobService.createJob(job);
        if (generatedId > 0) {
            job.setId(generatedId);
            AppLogger.info("[JobController] Created job: " + job.getTitle() + " (ID: " + generatedId + ")");
            return ResponseEntity.status(HttpStatus.CREATED).body(job);
        } else {
            resp.put("status", "DATABASE_ERROR");
            resp.put("message", "Failed to create job posting. Ensure associated company exists.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
        }
    }

    /**
     * PUT /api/jobs/{id} - Update campus job details.
     */
    @PutMapping("/jobs/{id}")
    public ResponseEntity<?> updateJob(@PathVariable int id, @RequestBody Job job) {
        Map<String, Object> resp = new LinkedHashMap<>();

        if (id <= 0) {
            resp.put("status", "BAD_REQUEST");
            resp.put("message", "Invalid job ID: " + id);
            return ResponseEntity.badRequest().body(resp);
        }

        if (job.getTitle() == null || job.getTitle().trim().isEmpty()) {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", "Job title is required.");
            return ResponseEntity.badRequest().body(resp);
        }

        boolean updated = jobService.updateJob(id, job);
        if (updated) {
            job.setId(id);
            AppLogger.info("[JobController] Updated job ID " + id);
            return ResponseEntity.ok(job);
        } else {
            resp.put("status", "NOT_FOUND");
            resp.put("message", "Job with ID " + id + " not found or update failed.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
        }
    }

    /**
     * DELETE /api/jobs/{id} - Delete a campus job posting.
     */
    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable int id) {
        Map<String, Object> resp = new LinkedHashMap<>();

        if (id <= 0) {
            resp.put("status", "BAD_REQUEST");
            resp.put("message", "Invalid job ID: " + id);
            return ResponseEntity.badRequest().body(resp);
        }

        boolean deleted = jobService.deleteJob(id);
        if (deleted) {
            resp.put("status", "SUCCESS");
            resp.put("message", "Job deleted successfully.");
            resp.put("id", id);
            AppLogger.info("[JobController] Deleted job ID: " + id);
            return ResponseEntity.ok(resp);
        } else {
            resp.put("status", "NOT_FOUND");
            resp.put("message", "Job with ID " + id + " not found or could not be deleted.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
        }
    }
}
