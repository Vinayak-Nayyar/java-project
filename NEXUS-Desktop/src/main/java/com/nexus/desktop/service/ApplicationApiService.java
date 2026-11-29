package com.nexus.desktop.service;

import com.nexus.desktop.model.ApplicationDTO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApplicationApiService {
    private final ApiClient apiClient;

    public ApplicationApiService() {
        this(new ApiClient());
    }

    public ApplicationApiService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<ApplicationDTO> getJobApplicants(int jobId) {
        if (jobId <= 0) return Collections.emptyList();
        return apiClient.getList("/api/applications/job/" + jobId, ApplicationDTO.class);
    }

    public boolean updateStatus(int applicationId, String newStatus) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("status", newStatus);
        apiClient.put("/api/applications/" + applicationId + "/status", payload, Void.class);
        return true;
    }
}
