package com.nexus.desktop.service;

import com.nexus.desktop.model.JobDTO;

import java.util.List;

public class JobApiService {
    private final ApiClient apiClient;

    public JobApiService() {
        this(new ApiClient());
    }

    public JobApiService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<JobDTO> getCampusJobs() {
        return apiClient.getList("/api/jobs/campus", JobDTO.class);
    }

    public JobDTO createJob(JobDTO job) {
        return apiClient.post("/api/jobs", job, JobDTO.class);
    }

    public JobDTO updateJob(int id, JobDTO job) {
        return apiClient.put("/api/jobs/" + id, job, JobDTO.class);
    }

    public boolean deleteJob(int id) {
        apiClient.delete("/api/jobs/" + id, Void.class);
        return true;
    }
}
