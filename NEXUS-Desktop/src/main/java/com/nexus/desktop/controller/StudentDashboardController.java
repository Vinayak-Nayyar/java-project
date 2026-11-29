package com.nexus.desktop.controller;

import com.nexus.desktop.component.DashboardCard;
import com.nexus.desktop.model.Application;
import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.model.Job;
import com.nexus.desktop.service.ApplicationService;
import com.nexus.desktop.service.JobService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.NavigationManager;
import com.nexus.desktop.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

import java.util.List;

public class StudentDashboardController {
    @FXML private Label welcomeHeaderLabel;
    @FXML private Label studentInfoLabel;
    @FXML private FlowPane kpiContainer;
    @FXML private TableView<Application> recentAppsTable;
    @FXML private TableColumn<Application, String> colCompany;
    @FXML private TableColumn<Application, String> colRole;
    @FXML private TableColumn<Application, String> colDate;
    @FXML private TableColumn<Application, String> colStatus;

    @FXML private TableView<Job> eligibleJobsTable;
    @FXML private TableColumn<Job, String> colDriveCompany;
    @FXML private TableColumn<Job, String> colDriveTitle;
    @FXML private TableColumn<Job, String> colDrivePackage;
    @FXML private TableColumn<Job, String> colDriveDeadline;
    @FXML private TableColumn<Job, String> colDriveAction;

    private final ApplicationService applicationService = new ApplicationService();
    private final JobService jobService = new JobService();

    private DashboardCard cardApplied;
    private DashboardCard cardShortlisted;
    private DashboardCard cardAccepted;
    private DashboardCard cardEligible;

    @FXML
    public void initialize() {
        setupStudentHeader();
        setupCards();
        setupTables();
        loadStudentData();
    }

    private void setupStudentHeader() {
        AuthUser u = SessionManager.getInstance().getCurrentUser();
        if (u != null) {
            welcomeHeaderLabel.setText("Welcome back, " + u.getName() + "! 👋");
            studentInfoLabel.setText("Roll No: " + u.getRollNumber() + " | Branch: " + u.getBranch() + " | Cumulative CGPA: " + u.getCgpaFormatted());
        }
    }

    private void setupCards() {
        cardApplied = new DashboardCard("Applications Submitted", "0", "Across campus partner drives");
        cardShortlisted = new DashboardCard("Shortlisted Stages", "0", "Awaiting technical interview");
        cardAccepted = new DashboardCard("Job Offers Received", "0", "Verified placement offers");
        cardEligible = new DashboardCard("Eligible Opportunities", "0", "Matching branch & CGPA rules");

        kpiContainer.getChildren().addAll(cardApplied, cardShortlisted, cardAccepted, cardEligible);
    }

    private void setupTables() {
        // Recent applications
        colCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobTitle()));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAppliedDateFormatted()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        recentAppsTable.setPlaceholder(new Label("You haven't submitted any job applications yet."));

        // Eligible jobs
        colDriveCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colDriveTitle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        colDrivePackage.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPackageFormatted()));
        colDriveDeadline.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDeadlineFormatted()));
        colDriveAction.setCellValueFactory(d -> new SimpleStringProperty("Open for Applications"));
        eligibleJobsTable.setPlaceholder(new Label("No eligible drives currently active."));
    }

    public void loadStudentData() {
        AuthUser user = SessionManager.getInstance().getCurrentUser();
        int studentId = user != null ? user.getStudentId() : 1;

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                List<Application> apps = applicationService.getStudentApplications(studentId);
                List<Job> jobs = jobService.getEligibleJobs(studentId);

                long shortlisted = apps.stream().filter(a -> "SHORTLISTED".equalsIgnoreCase(a.getStatus())).count();
                long accepted = apps.stream().filter(a -> "ACCEPTED".equalsIgnoreCase(a.getStatus())).count();

                javafx.application.Platform.runLater(() -> {
                    cardApplied.setValue(String.valueOf(apps.size()));
                    cardShortlisted.setValue(String.valueOf(shortlisted));
                    cardAccepted.setValue(String.valueOf(accepted));
                    cardEligible.setValue(String.valueOf(jobs.size()));

                    recentAppsTable.getItems().setAll(apps.stream().limit(5).toList());
                    eligibleJobsTable.getItems().setAll(jobs.stream().limit(5).toList());
                });
                return null;
            }
        };

        task.setOnFailed(e -> {
            AlertHelper.showError("Data Error", "Could not load student dashboard", task.getException().getMessage());
        });

        new Thread(task, "load-student-dashboard-thread").start();
    }

    @FXML
    private void handleBrowseCampusJobs() {
        NavigationManager.getInstance().navigateTo("campus-jobs");
    }

    @FXML
    private void handleExploreMarketJobs() {
        NavigationManager.getInstance().navigateTo("explore-jobs");
    }

    @FXML
    private void handleCareerIntelligence() {
        NavigationManager.getInstance().navigateTo("career-intelligence");
    }

    @FXML
    private void handleViewAllApplications() {
        NavigationManager.getInstance().navigateTo("my-applications");
    }
}
