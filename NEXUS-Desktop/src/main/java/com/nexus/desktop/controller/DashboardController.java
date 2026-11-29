package com.nexus.desktop.controller;

import com.nexus.desktop.component.DashboardCard;
import com.nexus.desktop.model.DashboardStatsDTO;
import com.nexus.desktop.service.DashboardApiService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.CsvExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Map;
import java.util.function.Consumer;

public class DashboardController {
    @FXML private FlowPane metricsContainer;
    @FXML private TableView<Map<String, Object>> recentAppsTable;
    @FXML private TableColumn<Map<String, Object>, String> colId;
    @FXML private TableColumn<Map<String, Object>, String> colStudent;
    @FXML private TableColumn<Map<String, Object>, String> colJob;
    @FXML private TableColumn<Map<String, Object>, String> colCompany;
    @FXML private TableColumn<Map<String, Object>, String> colStatus;
    @FXML private TableColumn<Map<String, Object>, String> colDate;
    @FXML private Label statusSummaryLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final DashboardApiService dashboardService = new DashboardApiService();
    private DashboardStatsDTO currentStats;
    private Consumer<String> navigationHandler;

    private DashboardCard cardStudents;
    private DashboardCard cardJobs;
    private DashboardCard cardApps;
    private DashboardCard cardPlaced;
    private DashboardCard cardPending;
    private DashboardCard cardRate;

    public void setNavigationHandler(Consumer<String> navigationHandler) {
        this.navigationHandler = navigationHandler;
    }

    @FXML
    public void initialize() {
        setupMetricCards();
        setupTableColumns();
        loadDashboardData();
    }

    private void setupMetricCards() {
        cardStudents = new DashboardCard("Registered Students", "...", "Eligible Candidates");
        cardJobs = new DashboardCard("Placement Drives", "...", "Active Campus Openings");
        cardApps = new DashboardCard("Total Applications", "...", "Submitted by Students");
        cardPlaced = new DashboardCard("Students Placed", "...", "Accepted Job Offers");
        cardPending = new DashboardCard("Pending Review", "...", "Awaiting Review/Interview");
        cardRate = new DashboardCard("Placement Rate", "...", "Calculated from Offers");

        metricsContainer.getChildren().addAll(
                cardStudents, cardJobs, cardApps, cardPlaced, cardPending, cardRate
        );
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getOrDefault("id", ""))));
        colStudent.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getOrDefault("studentName", "N/A"))));
        colJob.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getOrDefault("jobTitle", "N/A"))));
        colCompany.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getOrDefault("companyName", "N/A"))));
        colStatus.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getOrDefault("status", "APPLIED"))));
        colDate.setCellValueFactory(data -> {
            Object d = data.getValue().getOrDefault("appliedDate", "");
            String str = d != null ? d.toString() : "";
            return new SimpleStringProperty(str.length() > 19 ? str.substring(0, 19) : str);
        });

        recentAppsTable.setPlaceholder(new Label("No recent student applications found."));
    }

    @FXML
    public void loadDashboardData() {
        loadingIndicator.setVisible(true);
        statusSummaryLabel.setText("Fetching real-time metrics from MySQL via Spring Boot...");

        Task<DashboardStatsDTO> task = new Task<>() {
            @Override
            protected DashboardStatsDTO call() {
                return dashboardService.getStats();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            currentStats = task.getValue();
            if (currentStats != null) {
                cardStudents.setValue(String.valueOf(currentStats.getTotalStudents()));
                cardJobs.setValue(String.valueOf(currentStats.getTotalJobs()));
                cardApps.setValue(String.valueOf(currentStats.getTotalApplications()));
                cardPlaced.setValue(String.valueOf(currentStats.getAcceptedOffers()));
                cardPending.setValue(String.valueOf(currentStats.getPendingApplications()));
                cardRate.setValue(currentStats.getPlacementPercentage() + "%");

                recentAppsTable.getItems().setAll(currentStats.getRecentApplications());
                statusSummaryLabel.setText(String.format("Live MySQL Data • Avg Package: %.2f LPA • %d Partner Companies",
                        currentStats.getAveragePackage(), currentStats.getTotalCompanies()));
            }
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            Throwable err = task.getException();
            statusSummaryLabel.setText("Error loading statistics: " + (err != null ? err.getMessage() : "Check backend"));
            AlertHelper.showError("Dashboard Error", "Failed to retrieve live statistics",
                    err != null ? err.getMessage() : "Ensure backend is running at http://localhost:8080.");
        });

        new Thread(task, "nexus-dashboard-loader").start();
    }

    @FXML
    private void handlePostDrive() {
        if (navigationHandler != null) {
            navigationHandler.accept("jobs");
        }
    }

    @FXML
    private void handleReviewApplicants() {
        if (navigationHandler != null) {
            navigationHandler.accept("applicants");
        }
    }

    @FXML
    private void handleExportSummary() {
        if (currentStats == null) {
            AlertHelper.showWarning("No Data", "Dashboard data not loaded", "Please wait for stats to load.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Placement Metrics CSV");
        fileChooser.setInitialFileName("nexus_placement_metrics.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = fileChooser.showSaveDialog(metricsContainer.getScene().getWindow());

        if (file != null) {
            try {
                CsvExporter.exportStatistics(currentStats, file);
                AlertHelper.showInfo("Export Complete", "Placement Metrics Exported",
                        "Summary successfully written to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                AlertHelper.showError("Export Failed", "Could not write CSV file", ex.getMessage());
            }
        }
    }
}
