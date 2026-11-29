package com.nexus.desktop.controller;

import com.nexus.desktop.model.NaukriJob;
import com.nexus.desktop.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.net.URI;

public class NaukriJobDetailDialogController {
    @FXML private Label titleLabel;
    @FXML private Label companyLabel;
    @FXML private Label locationLabel;
    @FXML private Label salaryLabel;
    @FXML private Label experienceLabel;
    @FXML private Label categoryLabel;
    @FXML private FlowPane skillsPane;
    @FXML private HBox externalNoticeBox;
    @FXML private Label externalNoticeText;
    @FXML private Button applyExternalButton;

    private NaukriJob job;
    private String externalUrl;

    @FXML
    public void initialize() {
    }

    public void setJob(NaukriJob job) {
        this.job = job;

        titleLabel.setText(job.getJobTitle());
        companyLabel.setText(job.getCompanyName());
        locationLabel.setText(job.getLocation());
        salaryLabel.setText(job.getJobSalary());
        experienceLabel.setText(job.getJobExperienceRequired());
        categoryLabel.setText(job.getRoleCategory());

        // Parse Skills
        skillsPane.getChildren().clear();
        if (job.getKeySkills() != null) {
            String[] skills = job.getKeySkills().split("[,|•]");
            for (String s : skills) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) {
                    Label chip = new Label(trimmed);
                    chip.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #1E293B; -fx-padding: 3 8 3 8; -fx-background-radius: 12px; -fx-font-size: 11px;");
                    skillsPane.getChildren().add(chip);
                }
            }
        }

        // Check if valid URL exists in any field
        this.externalUrl = findUrl(job);
        if (externalUrl != null && !externalUrl.isEmpty()) {
            externalNoticeBox.setStyle("-fx-background-color: #ECFDF5; -fx-padding: 10 14 10 14; -fx-background-radius: 6;");
            externalNoticeText.setText("Direct online application endpoint verified. Click below to apply on the company portal.");
            externalNoticeText.setStyle("-fx-text-fill: #065F46; -fx-font-size: 11px;");
            applyExternalButton.setDisable(false);
        } else {
            externalNoticeBox.setStyle("-fx-background-color: #FEF3C7; -fx-padding: 10 14 10 14; -fx-background-radius: 6;");
            externalNoticeText.setText("An application link is not available for this listing. This opening was compiled from public market listings where direct online application endpoints were not provided.");
            externalNoticeText.setStyle("-fx-text-fill: #92400E; -fx-font-size: 11px;");
            applyExternalButton.setDisable(true);
        }
    }

    private String findUrl(NaukriJob j) {
        if (j == null) return null;
        for (String f : new String[]{j.getRoleCategory(), j.getIndustry(), j.getFunctionalArea()}) {
            if (f != null && (f.contains("http://") || f.contains("https://") || f.contains("www."))) {
                for (String word : f.split("\\s+")) {
                    if (word.startsWith("http://") || word.startsWith("https://")) {
                        return word;
                    }
                }
            }
        }
        return null;
    }

    @FXML
    private void handleApplyExternal() {
        if (externalUrl != null) {
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(externalUrl));
                } else {
                    AlertHelper.showInfo("External Portal", "Application Link", "Open in browser: " + externalUrl);
                }
            } catch (Exception ex) {
                AlertHelper.showError("Browser Error", "Could not open external URL", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        if (stage != null) stage.close();
    }
}
