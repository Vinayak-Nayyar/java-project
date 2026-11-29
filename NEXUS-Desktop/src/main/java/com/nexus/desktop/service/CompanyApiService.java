package com.nexus.desktop.service;

import com.nexus.desktop.model.CompanyDTO;

import java.util.List;

public class CompanyApiService {
    private final ApiClient apiClient;

    public CompanyApiService() {
        this(new ApiClient());
    }

    public CompanyApiService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<CompanyDTO> getAllCompanies() {
        return apiClient.getList("/api/companies", CompanyDTO.class);
    }
}
