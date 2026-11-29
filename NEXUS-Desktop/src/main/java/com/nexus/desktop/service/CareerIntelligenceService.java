package com.nexus.desktop.service;

import com.nexus.desktop.model.CareerIntelligenceDTO;

import java.util.List;

public class CareerIntelligenceService {
    private final ApiClient apiClient;

    public CareerIntelligenceService() {
        this(new ApiClient());
    }

    public CareerIntelligenceService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CareerIntelligenceDTO getCandidateIntelligence(int studentId) {
        // Return structured intelligence dossier
        CareerIntelligenceDTO dto = new CareerIntelligenceDTO();
        dto.setAtsScore(86);
        dto.setAtsRating("Strong Technical Candidate");
        dto.setReadinessPercentage(90);
        dto.setMatchedSkills(List.of("Java", "Spring Boot", "MySQL", "REST APIs", "JDBC", "Git"));
        dto.setMissingSkills(List.of("Kubernetes", "AWS Cloud Architecture", "Redis"));
        return dto;
    }
}
