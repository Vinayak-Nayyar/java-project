package com.nexus.desktop.controller;

import com.nexus.desktop.model.ApplicationDTO;
import com.nexus.desktop.model.DashboardStatsDTO;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.model.StudentDTO;
import com.nexus.desktop.service.ApplicationApiService;
import com.nexus.desktop.service.DashboardApiService;
import com.nexus.desktop.service.JobApiService;
import com.nexus.desktop.service.StudentApiService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.CsvExporter;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ReportController {
    @FXML private Label totalStudentsLabel;
    @FXML private Label totalDrivesLabel;
    @FXML private Label totalOffersLabel;
    @FXML private Label avgPackageLabel;
    @FXML private Label placementRateLabel;
    @FXML private Label totalAppsLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final DashboardApiService dashboardApiService = new DashboardApiService();
    private final JobApiService jobApiService = new JobApiService();
    private final StudentApiService studentApiService = new StudentApiService();
    private final ApplicationApiService applicationApiService = new ApplicationApiService();

    private DashboardStatsDTO cachedStats;

    @FXML
    public void initialize() {
        loadReportMetrics();
    }

    @FXML
    public void loadReportMetrics() {
        loadingIndicator.setVisible(true);
        Task<DashboardStatsDTO> task = new Task<>() {
            @Override
            protected DashboardStatsDTO call() {
                return dashboardApiService.getStats();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            cachedStats = task.getValue();
            if (cachedStats != null) {
                totalStudentsLabel.setText(String.valueOf(cachedStats.getTotalStudents()));
                totalDrivesLabel.setText(String.valueOf(cachedStats.getTotalJobs()));
                totalOffersLabel.setText(String.valueOf(cachedStats.getAcceptedOffers()));
                avgPackageLabel.setText(cachedStats.getAveragePackage() + " LPA");
                placementRateLabel.setText(cachedStats.getPlacementPercentage() + "%");
                totalAppsLabel.setText(String.valueOf(cachedStats.getTotalApplications()));
            }
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Failed to retrieve report data", task.getException().getMessage());
        });

        new Thread(task, "load-reports-thread").start();
    }

    @FXML
    private void handleExportDrives() {
        Task<List<JobDTO>> task = new Task<>() {
            @Override
            protected List<JobDTO> call() {
                return jobApiService.getCampusJobs();
            }
        };
        task.setOnSucceeded(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Campus Placement Drives");
            chooser.setInitialFileName("nexus_campus_drives_report.csv");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
            File file = chooser.showSaveDialog(totalStudentsLabel.getScene().getWindow());
            if (file != null) {
                try {
                    CsvExporter.exportJobs(task.getValue(), file);
                    AlertHelper.showInfo("Export Complete", "Drives Report Saved", "Saved to " + file.getAbsolutePath());
                } catch (Exception ex) {
                    AlertHelper.showError("Export Failed", "Error writing file", ex.getMessage());
                }
            }
        });
        new Thread(task, "export-drives-thread").start();
    }

    @FXML
    private void handleExportStudents() {
        Task<List<StudentDTO>> task = new Task<>() {
            @Override
            protected List<StudentDTO> call() {
                return studentApiService.getAllStudents();
            }
        };
        task.setOnSucceeded(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Student Register");
            chooser.setInitialFileName("nexus_student_register_report.csv");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
            File file = chooser.showSaveDialog(totalStudentsLabel.getScene().getWindow());
            if (file != null) {
                try {
                    CsvExporter.exportStudents(task.getValue(), file);
                    AlertHelper.showInfo("Export Complete", "Student Register Saved", "Saved to " + file.getAbsolutePath());
                } catch (Exception ex) {
                    AlertHelper.showError("Export Failed", "Error writing file", ex.getMessage());
                }
            }
        });
        new Thread(task, "export-students-thread").start();
    }

    @FXML
    private void handleExportApplications() {
        Task<List<ApplicationDTO>> task = new Task<>() {
            @Override
            protected List<ApplicationDTO> call() {
                List<JobDTO> jobs = jobApiService.getCampusJobs();
                List<ApplicationDTO> all = new ArrayList<>();
                for (JobDTO j : jobs) {
                    try {
                        all.addAll(applicationApiService.getJobApplicants(j.getId()));
                    } catch (Exception ignored) {}
                }
                return all;
            }
        };
        task.setOnSucceeded(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Application Pipeline Report");
            chooser.setInitialFileName("nexus_applications_pipeline_report.csv");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
            File file = chooser.showSaveDialog(totalStudentsLabel.getScene().getWindow());
            if (file != null) {
                try {
                    CsvExporter.exportApplicants(task.getValue(), file);
                    AlertHelper.showInfo("Export Complete", "Applications Report Saved", "Saved to " + file.getAbsolutePath());
                } catch (Exception ex) {
                    AlertHelper.showError("Export Failed", "Error writing file", ex.getMessage());
                }
            }
        });
        new Thread(task, "export-applications-thread").start();
    }
}
