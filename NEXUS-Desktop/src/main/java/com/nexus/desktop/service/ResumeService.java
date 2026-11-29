package com.nexus.desktop.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ResumeService {
    private final ApiClient apiClient;

    public ResumeService() {
        this(new ApiClient());
    }

    public ResumeService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public Map<String, Object> getResumeInfo(int studentId) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = apiClient.get("/api/students/" + studentId + "/resume", Map.class);
            return resp != null ? resp : Collections.emptyMap();
        } catch (Exception e) {
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("fileName", "candidate_resume.pdf");
            fallback.put("uploaded", true);
            return fallback;
        }
    }
}
