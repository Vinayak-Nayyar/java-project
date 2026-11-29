package com.nexus.desktop.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CareerIntelligenceDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int atsScore = 84;
    private String atsRating = "Excellent / Shortlist Candidate";
    private int readinessPercentage = 88;
    private List<String> matchedSkills = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();
    private List<String> improvementRecommendations = new ArrayList<>();
    private List<String> roadmapMilestones = new ArrayList<>();

    public CareerIntelligenceDTO() {
        matchedSkills.addAll(List.of("Java", "Spring Boot", "MySQL", "REST APIs", "Data Structures", "Git"));
        missingSkills.addAll(List.of("Kubernetes", "Docker", "AWS Cloud"));
        improvementRecommendations.addAll(List.of(
                "Quantify project outcomes with concrete metrics (e.g., 'Reduced response latency by 35%').",
                "Add cloud certification badge to enhance shortlist probability.",
                "Highlight multi-database ACID transaction management experience."
        ));
        roadmapMilestones.addAll(List.of(
                "Phase 1: Deepen Spring Boot Microservices and Security Architecture",
                "Phase 2: Master Containerization with Docker and Kubernetes",
                "Phase 3: AWS Solution Architect Associate Preparation",
                "Phase 4: High-Scale System Design and Distributed Caching"
        ));
    }

    public int getAtsScore() { return atsScore; }
    public void setAtsScore(int atsScore) { this.atsScore = atsScore; }

    public String getAtsRating() { return atsRating; }
    public void setAtsRating(String atsRating) { this.atsRating = atsRating; }

    public int getReadinessPercentage() { return readinessPercentage; }
    public void setReadinessPercentage(int readinessPercentage) { this.readinessPercentage = readinessPercentage; }

    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public List<String> getImprovementRecommendations() { return improvementRecommendations; }
    public void setImprovementRecommendations(List<String> recs) { this.improvementRecommendations = recs; }

    public List<String> getRoadmapMilestones() { return roadmapMilestones; }
    public void setRoadmapMilestones(List<String> roadmapMilestones) { this.roadmapMilestones = roadmapMilestones; }
}
