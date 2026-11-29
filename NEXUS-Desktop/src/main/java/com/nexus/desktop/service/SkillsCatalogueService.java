package com.nexus.desktop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.nexus.desktop.model.Skill;

import java.util.*;

public class SkillsCatalogueService {
    private final ApiClient apiClient;

    public SkillsCatalogueService() {
        this(new ApiClient());
    }

    public SkillsCatalogueService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<Skill> getSkillsCatalogue() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = apiClient.get("/api/skills", Map.class);
            if (resp != null && resp.containsKey("skills")) {
                return apiClient.getObjectMapper().convertValue(
                        resp.get("skills"),
                        new TypeReference<List<Skill>>() {}
                );
            }
        } catch (Exception ignored) {}

        // Fallback default skills catalogue
        return List.of(
                new Skill(1, "Java", "Backend"),
                new Skill(2, "Spring Boot", "Backend"),
                new Skill(3, "MySQL", "Database"),
                new Skill(4, "React", "Frontend"),
                new Skill(5, "Python", "Data Science"),
                new Skill(6, "Docker", "DevOps"),
                new Skill(7, "AWS", "Cloud"),
                new Skill(8, "Kubernetes", "DevOps"),
                new Skill(9, "Git & GitHub", "Tools"),
                new Skill(10, "Data Structures", "Core")
        );
    }
}
