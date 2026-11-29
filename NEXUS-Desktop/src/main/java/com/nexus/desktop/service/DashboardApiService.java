package com.nexus.desktop.service;

import com.nexus.desktop.model.DashboardStatsDTO;

public class DashboardApiService {
    private final ApiClient apiClient;

    public DashboardApiService() {
        this(new ApiClient());
    }

    public DashboardApiService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public DashboardStatsDTO getStats() {
        return apiClient.get("/api/admin/stats", DashboardStatsDTO.class);
    }
}
