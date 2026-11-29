package com.nexus.desktop.controller;

import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.NavigationManager;
import com.nexus.desktop.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainShellController {
    @FXML private BorderPane rootPane;
    @FXML private StackPane contentArea;
    @FXML private VBox navButtonsBox;
    @FXML private Label viewTitleLabel;
    @FXML private Label viewSubtitleLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userSubLabel;

    private final Map<String, Node> viewCache = new HashMap<>();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private String activeView = "";

    @FXML
    public void initialize() {
        buildDynamicSidebar();
        updateUserHeader();
    }

    public void updateUserHeader() {
        AuthUser u = SessionManager.getInstance().getCurrentUser();
        if (u != null) {
            userNameLabel.setText(u.getName());
            if (u.isAdmin()) {
                userSubLabel.setText("ADMINISTRATOR • " + u.getEmail());
            } else {
                userSubLabel.setText(u.getRollNumber() + " • " + u.getBranch());
            }
        }
    }

    private void buildDynamicSidebar() {
        navButtonsBox.getChildren().clear();
        navButtons.clear();

        boolean isAdmin = SessionManager.getInstance().isAdmin();

        if (isAdmin) {
            addNavButton("admin-dashboard", "📊  Executive Overview");
            addNavButton("campus-jobs", "💼  Campus Placement Drives");
            addNavButton("admin-applicants", "👥  Candidate Review Pipeline");
            addNavButton("manage-companies", "🏢  Partner Companies");
            addNavButton("students-directory", "🎓  Student Register");
            addNavButton("reports", "📈  Reports & Analytics");
            addNavButton("backup", "💾  Binary Data Backup");
        } else {
            addNavButton("student-dashboard", "📊  Student Dashboard");
            addNavButton("explore-jobs", "🌐  Explore 30k Market Jobs");
            addNavButton("campus-jobs", "💼  Campus Openings");
            addNavButton("my-applications", "📝  My Applications");
            addNavButton("profile", "👤  Candidate Profile");
            addNavButton("career-intelligence", "✨  Career Intelligence");
        }
    }

    private void addNavButton(String viewId, String labelText) {
        Button btn = new Button(labelText);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #E2E8F0; -fx-font-weight: 600; -fx-padding: 9 14 9 14; -fx-background-radius: 8px; -fx-cursor: hand;");

        btn.setOnAction(e -> navigateTo(viewId));
        btn.setOnMouseEntered(e -> {
            if (!viewId.equals(activeView)) {
                btn.setStyle("-fx-background-color: rgba(255,255,255,0.12); -fx-text-fill: #FFFFFF; -fx-font-weight: 600; -fx-padding: 9 14 9 14; -fx-background-radius: 8px; -fx-cursor: hand;");
            }
        });
        btn.setOnMouseExited(e -> {
            if (!viewId.equals(activeView)) {
                btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #E2E8F0; -fx-font-weight: 600; -fx-padding: 9 14 9 14; -fx-background-radius: 8px; -fx-cursor: hand;");
            }
        });

        navButtons.put(viewId, btn);
        navButtonsBox.getChildren().add(btn);
    }

    public void navigateTo(String viewId) {
        this.activeView = viewId;

        // Highlight active button
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(viewId)) {
                entry.getValue().setStyle("-fx-background-color: #FEE054; -fx-text-fill: #0F4A37; -fx-font-weight: bold; -fx-padding: 9 14 9 14; -fx-background-radius: 8px; -fx-cursor: hand;");
            } else {
                entry.getValue().setStyle("-fx-background-color: transparent; -fx-text-fill: #E2E8F0; -fx-font-weight: 600; -fx-padding: 9 14 9 14; -fx-background-radius: 8px; -fx-cursor: hand;");
            }
        }

        // Set Header Titles
        updateHeaderTitles(viewId);

        // Load / Swap View
        Node view = viewCache.get(viewId);
        if (view == null) {
            view = loadView(viewId);
            if (view != null) {
                viewCache.put(viewId, view);
            }
        }

        if (view != null) {
            contentArea.getChildren().setAll(view);
        }
    }

    private void updateHeaderTitles(String viewId) {
        switch (viewId.toLowerCase()) {
            case "student-dashboard" -> {
                viewTitleLabel.setText("Student Placement Portal");
                viewSubtitleLabel.setText("Track active applications, eligible drives, and career readiness.");
            }
            case "admin-dashboard" -> {
                viewTitleLabel.setText("Placement Executive Overview");
                viewSubtitleLabel.setText("Institutional KPI analytics, recent applicant submissions, and audit reports.");
            }
            case "explore-jobs" -> {
                viewTitleLabel.setText("Explore 30,000+ Market Jobs");
                viewSubtitleLabel.setText("Pan-India industry openings retrieved directly from live MySQL naukri_jobs dataset.");
            }
            case "campus-jobs" -> {
                viewTitleLabel.setText("Campus Placement Opportunities");
                viewSubtitleLabel.setText("Verified partner drives, eligibility criteria, and direct campus submissions.");
            }
            case "my-applications" -> {
                viewTitleLabel.setText("My Application History");
                viewSubtitleLabel.setText("Review recruitment stages, feedback remarks, and shortlisting notifications.");
            }
            case "profile" -> {
                viewTitleLabel.setText("Candidate Academic Profile");
                viewSubtitleLabel.setText("Manage academic information, technical skills catalogue, and resume link.");
            }
            case "career-intelligence" -> {
                viewTitleLabel.setText("AI & ATS Career Intelligence");
                viewSubtitleLabel.setText("Resume analyzer, live cut-off readiness, and roadmap preparation.");
            }
            case "admin-applicants" -> {
                viewTitleLabel.setText("Candidate Review & Pipeline");
                viewSubtitleLabel.setText("Verify candidate CGPA cut-offs and update applicant stages.");
            }
            case "manage-companies" -> {
                viewTitleLabel.setText("Partner Companies Directory");
                viewSubtitleLabel.setText("Manage hiring partner records, industrial sectors, and official recruiters.");
            }
            case "students-directory" -> {
                viewTitleLabel.setText("Enrolled Student Register");
                viewSubtitleLabel.setText("Search student directory, CGPA filter, and accreditation exports.");
            }
            case "reports" -> {
                viewTitleLabel.setText("Accreditation Reports & Analytics");
                viewSubtitleLabel.setText("Download official audit-ready CSV spreadsheets.");
            }
            case "backup" -> {
                viewTitleLabel.setText("Binary Data Backup Subsystem");
                viewSubtitleLabel.setText("Java object serialization and SHA-256 snapshot verification.");
            }
        }
    }

    private Node loadView(String viewId) {
        String fxmlPath = switch (viewId.toLowerCase()) {
            case "student-dashboard" -> "/fxml/StudentDashboard.fxml";
            case "admin-dashboard" -> "/fxml/AdminDashboard.fxml";
            case "explore-jobs" -> "/fxml/ExploreJobs.fxml";
            case "campus-jobs" -> "/fxml/CampusJobs.fxml";
            case "my-applications" -> "/fxml/MyApplications.fxml";
            case "profile" -> "/fxml/Profile.fxml";
            case "career-intelligence" -> "/fxml/CareerIntelligence.fxml";
            case "admin-applicants" -> "/fxml/ApplicationManagement.fxml";
            case "manage-companies" -> "/fxml/ManageCompanies.fxml";
            case "students-directory" -> "/gui/students.fxml";
            case "reports" -> "/gui/reports.fxml";
            case "backup" -> "/gui/backup.fxml";
            default -> "/fxml/StudentDashboard.fxml";
        };

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            return loader.load();
        } catch (IOException e) {
            AlertHelper.showError("View Error", "Could not load view: " + viewId, e.getMessage());
            return null;
        }
    }

    @FXML
    private void handleLogout() {
        boolean ok = AlertHelper.showConfirmation("Sign Out", "Confirm Logout",
                "Are you sure you want to sign out of the NEXUS portal?");
        if (ok) {
            SessionManager.getInstance().logout();
            NavigationManager.getInstance().showLogin();
        }
    }
}
