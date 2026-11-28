package com.nexus.placement.service;

import com.nexus.placement.dao.ApplicationDAO;
import com.nexus.placement.dao.ApplicationDAOImpl;
import com.nexus.placement.dao.JobDAO;
import com.nexus.placement.dao.JobDAOImpl;
import com.nexus.placement.dao.StudentDAO;
import com.nexus.placement.dao.StudentDAOImpl;
import com.nexus.placement.model.Application;
import com.nexus.placement.model.Job;
import com.nexus.placement.model.Student;
import com.nexus.placement.util.AppLogger;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service managing job applications, eligibility validation,
 * ACID database transactions with vacancy decrement, and admin status updates.
 */
@Service
public class ApplicationService {
    private final ApplicationDAO applicationDAO = new ApplicationDAOImpl();
    private final JobDAO jobDAO = new JobDAOImpl();
    private final StudentDAO studentDAO = new StudentDAOImpl();
    private final JobService jobService = new JobService();

    /**
     * Submits an application for a student to a job.
     * Before accepting an application, verifies:
     * 1. Whether the student exists.
     * 2. Whether the student meets the minimum CGPA requirement.
     * 3. Whether the student's branch is eligible.
     * 4. Whether the application deadline has passed.
     * 5. Whether vacancies are available.
     * 6. Whether the student has already applied.
     *
     * Performs atomic transaction: inserts application & decrements vacancies.
     */
    public Map<String, Object> apply(int studentId, int jobId) {
        return apply(studentId, jobId, 0);
    }

    /**
     * Submits an application for a student to a job with optional explicit userId.
     */
    public Map<String, Object> apply(int studentId, int jobId, int userId) {
        Map<String, Object> result = new LinkedHashMap<>();

        // 1. Check whether student exists (prioritize explicit userId, then studentId)
        Student student = null;
        if (userId > 0) {
            student = studentDAO.findByUserId(userId);
        }
        if (student == null && studentId > 0) {
            student = studentDAO.findById(studentId);
            if (student == null) {
                // If not found by studentId as primary key, check if studentId was actually user_id
                student = studentDAO.findByUserId(studentId);
            }
        }

        if (student == null) {
            AppLogger.warning("[ApplicationService] Application rejected: Student not found with studentId=" + studentId + ", userId=" + userId);
            result.put("success", false);
            result.put("reason", "STUDENT_NOT_FOUND");
            result.put("message", "Student record does not exist.");
            return result;
        }

        // Authoritative studentId from resolved student entity
        int authoritativeStudentId = student.getStudentId();

        // Check job existence
        Job job = jobDAO.findById(jobId);
        if (job == null) {
            AppLogger.warning("[ApplicationService] Application rejected: Job not found with ID " + jobId);
            result.put("success", false);
            result.put("reason", "JOB_NOT_FOUND");
            result.put("message", "Job posting does not exist or has been removed.");
            return result;
        }

        // 6. Check whether student has already applied
        if (applicationDAO.existsByStudentAndJob(authoritativeStudentId, jobId)) {
            AppLogger.warning("[ApplicationService] Application rejected: Duplicate application by Student " + studentId + " for Job " + jobId);
            result.put("success", false);
            result.put("reason", "ALREADY_APPLIED");
            result.put("message", "You have already applied for this position.");
            return result;
        }

        // 5. Check whether vacancies are available
        if (job.getVacancies() <= 0) {
            AppLogger.warning("[ApplicationService] Application rejected: No vacancies remaining for Job " + jobId);
            result.put("success", false);
            result.put("reason", "NO_VACANCIES");
            result.put("message", "No vacancies available for this position.");
            return result;
        }

        // 4. Check whether application deadline has passed
        LocalDate today = LocalDate.now();
        if (job.getDeadline() != null && job.getDeadline().toLocalDate().isBefore(today)) {
            AppLogger.warning("[ApplicationService] Application rejected: Deadline expired for Job " + jobId);
            result.put("success", false);
            result.put("reason", "DEADLINE_EXPIRED");
            result.put("message", "The application deadline for this position has passed.");
            return result;
        }

        // 2. Check whether student meets the minimum CGPA requirement
        if (job.getMinCgpa() != null && student.getCgpa() != null) {
            if (student.getCgpa().compareTo(job.getMinCgpa()) < 0) {
                AppLogger.warning("[ApplicationService] Application rejected: CGPA (" + student.getCgpa() + ") below minimum required (" + job.getMinCgpa() + ")");
                result.put("success", false);
                result.put("reason", "CGPA_INELIGIBLE");
                result.put("message", "Your CGPA (" + student.getCgpa() + ") does not meet the minimum required (" + job.getMinCgpa() + ") for this position.");
                return result;
            }
        }

        // 3. Check whether student's branch is eligible
        if (!jobService.isBranchEligible(student.getBranch(), job.getEligibleBranch())) {
            AppLogger.warning("[ApplicationService] Application rejected: Branch (" + student.getBranch() + ") not in eligible branches (" + job.getEligibleBranch() + ")");
            result.put("success", false);
            result.put("reason", "BRANCH_INELIGIBLE");
            result.put("message", "Your branch (" + student.getBranch() + ") is not eligible for this position (Eligible: " + job.getEligibleBranch() + ").");
            return result;
        }

        // All checks passed -> Execute ACID Transaction
        boolean transactionSuccess = applicationDAO.applyWithTransaction(authoritativeStudentId, jobId);

        if (transactionSuccess) {
            AppLogger.info("[ApplicationService] Application successfully submitted and committed for Student " + authoritativeStudentId + " -> Job " + jobId);
            result.put("success", true);
            result.put("message", "Application submitted successfully! Your application status is APPLIED.");
            result.put("studentId", authoritativeStudentId);
            result.put("jobId", jobId);
            return result;
        } else {
            AppLogger.severe("[ApplicationService] Database transaction failed during application submission.", null);
            result.put("success", false);
            result.put("reason", "TRANSACTION_FAILED");
            result.put("message", "Unable to submit application due to a database transaction conflict. Please try again.");
            return result;
        }
    }

    /**
     * Retrieves all applications submitted by a specific student.
     */
    public List<Application> getStudentApplications(int studentId) {
        // Resolve student table ID if user_id was passed
        Student s = studentDAO.findById(studentId);
        if (s == null) {
            s = studentDAO.findByUserId(studentId);
            if (s != null) {
                studentId = s.getStudentId();
            }
        }
        return applicationDAO.findByStudentId(studentId);
    }

    /**
     * Retrieves all applicants for a given job (for admin review).
     */
    public List<Application> getJobApplicants(int jobId) {
        return applicationDAO.findByJobId(jobId);
    }

    /**
     * Allows administrators to update application status to SHORTLISTED or REJECTED.
     */
    public Map<String, Object> updateStatus(int applicationId, String newStatus) {
        Map<String, Object> response = new LinkedHashMap<>();

        if (newStatus == null) {
            response.put("success", false);
            response.put("message", "Status cannot be empty.");
            return response;
        }

        String normalizedStatus = newStatus.trim().toUpperCase();
        if (!normalizedStatus.equals("SHORTLISTED") &&
            !normalizedStatus.equals("REJECTED") &&
            !normalizedStatus.equals("ACCEPTED") &&
            !normalizedStatus.equals("APPLIED")) {
            response.put("success", false);
            response.put("message", "Invalid status: " + newStatus + ". Allowed values: SHORTLISTED, REJECTED, ACCEPTED, APPLIED.");
            return response;
        }

        Application existing = applicationDAO.findById(applicationId);
        if (existing == null) {
            response.put("success", false);
            response.put("message", "Application not found with ID: " + applicationId);
            return response;
        }

        boolean updated = applicationDAO.updateStatus(applicationId, normalizedStatus);
        if (updated) {
            AppLogger.info("[ApplicationService] Application " + applicationId + " updated to " + normalizedStatus);
            response.put("success", true);
            response.put("message", "Application status updated to " + normalizedStatus + ".");
            response.put("applicationId", applicationId);
            response.put("status", normalizedStatus);
            return response;
        } else {
            response.put("success", false);
            response.put("message", "Failed to update status in database.");
            return response;
        }
    }
}
