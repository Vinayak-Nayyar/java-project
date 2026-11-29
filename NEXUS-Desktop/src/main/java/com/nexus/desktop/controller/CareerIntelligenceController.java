package com.nexus.desktop.controller;

import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.model.CareerIntelligenceDTO;
import com.nexus.desktop.service.CareerIntelligenceService;
import com.nexus.desktop.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class CareerIntelligenceController {
    @FXML private Label atsScoreLabel;
    @FXML private Label atsRatingLabel;
    @FXML private Label readinessLabel;
    @FXML private FlowPane matchedSkillsPane;
    @FXML private FlowPane missingSkillsPane;
    @FXML private VBox recommendationsBox;
    @FXML private VBox roadmapBox;

    private final CareerIntelligenceService intelligenceService = new CareerIntelligenceService();

    @FXML
    public void initialize() {
        loadIntelligence();
    }

    public void loadIntelligence() {
        AuthUser user = SessionManager.getInstance().getCurrentUser();
        int studentId = user != null ? user.getStudentId() : 1;

        CareerIntelligenceDTO dto = intelligenceService.getCandidateIntelligence(studentId);

        atsScoreLabel.setText(dto.getAtsScore() + " / 100");
        atsRatingLabel.setText(dto.getAtsRating());
        readinessLabel.setText(dto.getReadinessPercentage() + "%");

        // Matched Skills
        matchedSkillsPane.getChildren().clear();
        for (String skill : dto.getMatchedSkills()) {
            Label chip = new Label("✓ " + skill);
            chip.setStyle("-fx-background-color: #DEF7EC; -fx-text-fill: #03543F; -fx-font-weight: bold; -fx-padding: 4 8 4 8; -fx-background-radius: 12px;");
            matchedSkillsPane.getChildren().add(chip);
        }

        // Missing Skills
        missingSkillsPane.getChildren().clear();
        for (String skill : dto.getMissingSkills()) {
            Label chip = new Label("⚠ " + skill);
            chip.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-padding: 4 8 4 8; -fx-background-radius: 12px;");
            missingSkillsPane.getChildren().add(chip);
        }

        // Recommendations
        recommendationsBox.getChildren().clear();
        for (String rec : dto.getImprovementRecommendations()) {
            Label lbl = new Label("•  " + rec);
            lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
            lbl.setWrapText(true);
            recommendationsBox.getChildren().add(lbl);
        }

        // Roadmap
        roadmapBox.getChildren().clear();
        for (String mile : dto.getRoadmapMilestones()) {
            Label lbl = new Label("🎯 " + mile);
            lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #0F4A37; -fx-background-color: #F8FAFC; -fx-padding: 8; -fx-background-radius: 6;");
            lbl.setWrapText(true);
            roadmapBox.getChildren().add(lbl);
        }
    }
}
