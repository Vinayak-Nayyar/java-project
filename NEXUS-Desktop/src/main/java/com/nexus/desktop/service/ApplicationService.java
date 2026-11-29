package com.nexus.desktop.service;

import com.nexus.desktop.model.Application;
import com.nexus.desktop.model.ApplicationDTO;

import java.util.*;

public class ApplicationService {
    private final ApiClient apiClient;

    public ApplicationService() {
        this(new ApiClient());
    }

    public ApplicationService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Submits a student application via POST /api/applications/apply.
     */
    public boolean apply(int studentId, int jobId, int userId) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("studentId", studentId);
        req.put("jobId", jobId);
        req.put("userId", userId);

        @SuppressWarnings("unchecked")
        Map<String, Object> resp = apiClient.post("/api/applications/apply", req, Map.class);
        return resp != null && Boolean.TRUE.equals(resp.get("success"));
    }

    /**
     * Retrieves all applications submitted by a student.
     */
    public List<Application> getStudentApplications(int studentId) {
        if (studentId <= 0) return Collections.emptyList();
        List<ApplicationDTO> dtos = apiClient.getList("/api/applications/student/" + studentId, ApplicationDTO.class);
        List<Application> result = new ArrayList<>();
        if (dtos != null) {
            for (ApplicationDTO d : dtos) {
                Application a = new Application();
                copyDto(d, a);
                result.add(a);
            }
        }
        return result;
    }

    /**
     * Retrieves all applicants for a specific job drive.
     */
    public List<Application> getJobApplicants(int jobId) {
        if (jobId <= 0) return Collections.emptyList();
        List<ApplicationDTO> dtos = apiClient.getList("/api/applications/job/" + jobId, ApplicationDTO.class);
        List<Application> result = new ArrayList<>();
        if (dtos != null) {
            for (ApplicationDTO d : dtos) {
                Application a = new Application();
                copyDto(d, a);
                result.add(a);
            }
        }
        return result;
    }

    /**
     * Updates an application status (SHORTLISTED, ACCEPTED, REJECTED).
     */
    public boolean updateStatus(int applicationId, String newStatus) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("status", newStatus);
        apiClient.put("/api/applications/" + applicationId + "/status", payload, Void.class);
        return true;
    }

    private void copyDto(ApplicationDTO src, Application dest) {
        dest.setId(src.getId());
        dest.setStudentId(src.getStudentId());
        dest.setJobId(src.getJobId());
        dest.setAppliedDate(src.getAppliedDate());
        dest.setStatus(src.getStatus());
        dest.setRemarks(src.getRemarks());
        dest.setJobTitle(src.getJobTitle());
        dest.setCompanyName(src.getCompanyName());
        dest.setSalaryPackage(src.getSalaryPackage());
        dest.setStudentName(src.getStudentName());
        dest.setStudentEmail(src.getStudentEmail());
        dest.setStudentCgpa(src.getStudentCgpa());
        dest.setStudentBranch(src.getStudentBranch());
        dest.setStudentRollNumber(src.getStudentRollNumber());
    }
}
