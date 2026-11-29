package com.nexus.desktop.controller;

import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.model.Job;
import com.nexus.desktop.service.ApplicationService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.SessionManager;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class JobApplicationDialogController {
    @FXML private Label dialogTitleLabel;
    @FXML private Label companyRoleLabel;
    @FXML private Label candidateNameLabel;
    @FXML private Label candidateRollLabel;
    @FXML private Label candidateBranchLabel;
    @FXML private Label candidateCgpaLabel;
    @FXML private HBox eligibilityBox;
    @FXML private Label eligibilityTextLabel;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Button submitButton;

    private final ApplicationService appService = new ApplicationService();
    private Job job;
    private boolean isEligible = true;

    @FXML
    public void initialize() {
        if (progressIndicator != null) progressIndicator.setVisible(false);
    }

    public void setJob(Job job) {
        this.job = job;
        dialogTitleLabel.setText("Apply for " + job.getTitle());
        companyRoleLabel.setText(job.getTitle() + " at " + job.getCompanyName() + " • " + job.getPackageFormatted());

        AuthUser user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            candidateNameLabel.setText(user.getName());
            candidateRollLabel.setText(user.getRollNumber());
            candidateBranchLabel.setText(user.getBranch());
            candidateCgpaLabel.setText(user.getCgpaFormatted());

            // Check CGPA eligibility
            boolean cgpaOk = job.getMinCgpa() == null || user.getCgpa().compareTo(job.getMinCgpa()) >= 0;
            boolean branchOk = job.getEligibleBranch() == null ||
                    job.getEligibleBranch().equalsIgnoreCase("ALL") ||
                    job.getEligibleBranch().toLowerCase().contains(user.getBranch().toLowerCase());

            if (!cgpaOk) {
                isEligible = false;
                eligibilityBox.setStyle("-fx-background-color: #FEF2F2; -fx-padding: 10 14 10 14; -fx-background-radius: 6;");
                eligibilityTextLabel.setText("Ineligible: Your CGPA (" + user.getCgpaFormatted() +
                        ") is below the drive cut-off (" + job.getMinCgpa() + ").");
                eligibilityTextLabel.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");
                submitButton.setDisable(true);
            } else if (!branchOk) {
                isEligible = false;
                eligibilityBox.setStyle("-fx-background-color: #FEF2F2; -fx-padding: 10 14 10 14; -fx-background-radius: 6;");
                eligibilityTextLabel.setText("Ineligible: Your branch is not listed among eligible branches (" + job.getEligibleBranch() + ").");
                eligibilityTextLabel.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");
                submitButton.setDisable(true);
            } else {
                isEligible = true;
                eligibilityBox.setStyle("-fx-background-color: #ECFDF5; -fx-padding: 10 14 10 14; -fx-background-radius: 6;");
                eligibilityTextLabel.setText("✓ Verified Eligible: Meets CGPA cut-off (" + job.getMinCgpa() + ") and branch criteria.");
                eligibilityTextLabel.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold;");
                submitButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleSubmit() {
        if (!isEligible || job == null) return;

        AuthUser user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            statusLabel.setText("Student session expired. Please log in again.");
            return;
        }

        submitButton.setDisable(true);
        if (progressIndicator != null) progressIndicator.setVisible(true);
        statusLabel.setText("Executing atomic transaction application submission...");

        int studentId = user.getStudentId();
        int jobId = job.getId();
        int userId = user.getId();

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return appService.apply(studentId, jobId, userId);
            }
        };

        task.setOnSucceeded(e -> {
            submitButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            boolean ok = task.getValue();
            if (ok) {
                AlertHelper.showInfo("Application Submitted", "Successfully Applied 🚀",
                        "Your application for " + job.getTitle() + " at " + job.getCompanyName() +
                                " was recorded and placed in the review pipeline.");
                closeDialog();
            } else {
                statusLabel.setText("Application submission was rejected by the backend.");
            }
        });

        task.setOnFailed(e -> {
            submitButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            Throwable err = task.getException();
            statusLabel.setText("Error: " + (err != null ? err.getMessage() : "Failed to apply"));
            AlertHelper.showError("Application Notice", "Submission Status",
                    err != null ? err.getMessage() : "Unable to submit application.");
        });

        new Thread(task, "submit-application-thread").start();
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) submitButton.getScene().getWindow();
        if (stage != null) stage.close();
    }
}
