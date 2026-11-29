package com.nexus.desktop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.nexus.desktop.model.Job;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.model.NaukriJob;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class JobService {
    private final ApiClient apiClient;

    public JobService() {
        this(new ApiClient());
    }

    public JobService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Retrieves paginated live market jobs from the 30,000 Naukri dataset via GET /api/jobs.
     */
    public Map<String, Object> getNaukriJobs(String search, String location, String experience,
                                            String roleCategory, int page, int size) {
        StringBuilder url = new StringBuilder("/api/jobs?page=").append(page).append("&size=").append(size);
        if (search != null && !search.trim().isEmpty()) {
            url.append("&search=").append(encode(search.trim()));
        }
        if (location != null && !location.trim().isEmpty() && !location.equalsIgnoreCase("All Locations")) {
            url.append("&location=").append(encode(location.trim()));
        }
        if (experience != null && !experience.trim().isEmpty() && !experience.equalsIgnoreCase("All Experience")) {
            url.append("&experience=").append(encode(experience.trim()));
        }
        if (roleCategory != null && !roleCategory.trim().isEmpty() && !roleCategory.equalsIgnoreCase("All Categories")) {
            url.append("&roleCategory=").append(encode(roleCategory.trim()));
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> response = apiClient.get(url.toString(), Map.class);
        return response != null ? response : Collections.emptyMap();
    }

    /**
     * Retrieves filter options for market jobs (locations, categories, experience).
     */
    public Map<String, List<String>> getFilterOptions() {
        try {
            return apiClient.getWithTypeRef("/api/jobs/filters", new TypeReference<Map<String, List<String>>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    /**
     * Retrieves all verified campus recruitment drives via GET /api/jobs/campus.
     */
    public List<Job> getCampusJobs() {
        List<JobDTO> dtos = apiClient.getList("/api/jobs/campus", JobDTO.class);
        List<Job> result = new ArrayList<>();
        if (dtos != null) {
            for (JobDTO d : dtos) {
                Job j = new Job();
                copyDto(d, j);
                result.add(j);
            }
        }
        return result;
    }

    /**
     * Retrieves eligible jobs for a student.
     */
    public List<Job> getEligibleJobs(int studentId) {
        if (studentId <= 0) return getCampusJobs();
        try {
            List<JobDTO> dtos = apiClient.getList("/api/jobs/eligible/" + studentId, JobDTO.class);
            List<Job> result = new ArrayList<>();
            if (dtos != null) {
                for (JobDTO d : dtos) {
                    Job j = new Job();
                    copyDto(d, j);
                    result.add(j);
                }
            }
            return result;
        } catch (Exception e) {
            // Fallback to all campus jobs
            return getCampusJobs();
        }
    }

    /**
     * Retrieves a single job by either integer ID or 32-character hex Naukri ID.
     */
    public Object getJobById(String idOrUniqId) {
        if (idOrUniqId == null) return null;
        if (idOrUniqId.matches("^\\d+$")) {
            return apiClient.get("/api/jobs/" + idOrUniqId, Job.class);
        } else {
            return apiClient.get("/api/jobs/" + idOrUniqId, NaukriJob.class);
        }
    }

    public Job createJob(Job job) {
        JobDTO dto = apiClient.post("/api/jobs", job, JobDTO.class);
        Job res = new Job();
        copyDto(dto, res);
        return res;
    }

    public Job updateJob(int id, Job job) {
        JobDTO dto = apiClient.put("/api/jobs/" + id, job, JobDTO.class);
        Job res = new Job();
        copyDto(dto, res);
        return res;
    }

    public boolean deleteJob(int id) {
        apiClient.delete("/api/jobs/" + id, Void.class);
        return true;
    }

    private String encode(String val) {
        return URLEncoder.encode(val, StandardCharsets.UTF_8);
    }

    private void copyDto(JobDTO src, Job dest) {
        dest.setId(src.getId());
        dest.setCompanyId(src.getCompanyId());
        dest.setCompanyName(src.getCompanyName());
        dest.setTitle(src.getTitle());
        dest.setDescription(src.getDescription());
        dest.setJobType(src.getJobType());
        dest.setSalaryPackage(src.getSalaryPackage());
        dest.setEligibleBranch(src.getEligibleBranch());
        dest.setMinCgpa(src.getMinCgpa());
        dest.setLocation(src.getLocation());
        dest.setVacancies(src.getVacancies());
        dest.setDeadline(src.getDeadline());
        dest.setStatus(src.getStatus());
        dest.setApplicantCount(src.getApplicantCount());
    }
}
