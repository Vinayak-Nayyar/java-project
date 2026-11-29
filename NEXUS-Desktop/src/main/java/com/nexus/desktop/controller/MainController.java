package com.nexus.desktop.controller;

import com.nexus.desktop.component.Sidebar;
import com.nexus.desktop.model.UserSession;
import com.nexus.desktop.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MainController {
    @FXML private BorderPane rootPane;
    @FXML private StackPane contentArea;
    @FXML private Label pageTitleLabel;
    @FXML private Label pageSubtitleLabel;
    @FXML private Label adminNameLabel;
    @FXML private Label adminRoleLabel;

    private Sidebar sidebar;
    private final Map<String, Node> viewCache = new HashMap<>();
    private final Map<String, Object> controllerCache = new HashMap<>();
    private Runnable onLogout;

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    @FXML
    public void initialize() {
        // Setup Left Sidebar
        sidebar = new Sidebar(this::navigateTo);
        rootPane.setLeft(sidebar);

        // Populate User Info
        updateAdminInfo();

        // Navigate to Dashboard initially
        navigateTo("dashboard");
    }

    public void updateAdminInfo() {
        UserSession session = UserSession.getInstance();
        adminNameLabel.setText(session.getName());
        adminRoleLabel.setText(session.getRole() + " • " + session.getEmail());
    }

    public void navigateTo(String viewId) {
        sidebar.selectView(viewId);

        switch (viewId.toLowerCase()) {
            case "dashboard":
                pageTitleLabel.setText("Recruitment Overview");
                pageSubtitleLabel.setText("Real-time campus placement performance and key metrics.");
                break;
            case "jobs":
                pageTitleLabel.setText("Campus Placement Drives");
                pageSubtitleLabel.setText("Manage institutional job openings, requirements, and deadlines.");
                break;
            case "applicants":
                pageTitleLabel.setText("Applicant Pipeline");
                pageSubtitleLabel.setText("Review student candidates and manage review stages.");
                break;
            case "students":
                pageTitleLabel.setText("Student Directory");
                pageSubtitleLabel.setText("Search and filter registered students and academic profiles.");
                break;
            case "reports":
                pageTitleLabel.setText("Reports & Analytics");
                pageSubtitleLabel.setText("Accreditation metrics and one-click CSV report exports.");
                break;
            case "backup":
                pageTitleLabel.setText("Backup & Snapshots");
                pageSubtitleLabel.setText("Binary object serialization and snapshot integrity verification.");
                break;
            case "settings":
                pageTitleLabel.setText("Console Settings");
                pageSubtitleLabel.setText("Backend API configurations and environment diagnostic info.");
                break;
        }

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

    private Node loadView(String viewId) {
        String fxmlFile = switch (viewId.toLowerCase()) {
            case "dashboard" -> "/gui/dashboard.fxml";
            case "jobs" -> "/gui/jobs.fxml";
            case "applicants" -> "/gui/applicants.fxml";
            case "students" -> "/gui/students.fxml";
            case "reports" -> "/gui/reports.fxml";
            case "backup" -> "/gui/backup.fxml";
            case "settings" -> "/gui/reports.fxml"; // fallback
            default -> "/gui/dashboard.fxml";
        };

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent node = loader.load();
            Object controller = loader.getController();
            controllerCache.put(viewId, controller);

            // Wire cross-module navigation if supported
            if (controller instanceof DashboardController dashCtrl) {
                dashCtrl.setNavigationHandler(this::navigateTo);
            }

            return node;
        } catch (IOException e) {
            AlertHelper.showError("UI Loading Error", "Could not load view: " + viewId, e.getMessage());
            return null;
        }
    }

    @FXML
    private void handleLogout() {
        boolean confirm = AlertHelper.showConfirmation("Sign Out", "Confirm Logout",
                "Are you sure you want to sign out of the NEXUS desktop console?");
        if (confirm) {
            UserSession.getInstance().clear();
            if (onLogout != null) {
                onLogout.run();
            }
        }
    }
}
