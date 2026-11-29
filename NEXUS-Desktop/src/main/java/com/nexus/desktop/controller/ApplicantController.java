package com.nexus.desktop.controller;

import com.nexus.desktop.component.SearchBar;
import com.nexus.desktop.model.ApplicationDTO;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.service.ApplicationApiService;
import com.nexus.desktop.service.JobApiService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.CsvExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ApplicantController {
    @FXML private HBox searchContainer;
    @FXML private ComboBox<JobDTO> jobSelectorCombo;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private ComboBox<String> branchFilterCombo;
    @FXML private TableView<ApplicationDTO> applicantsTable;
    @FXML private TableColumn<ApplicationDTO, String> colAppId;
    @FXML private TableColumn<ApplicationDTO, String> colStudentName;
    @FXML private TableColumn<ApplicationDTO, String> colRoll;
    @FXML private TableColumn<ApplicationDTO, String> colEmail;
    @FXML private TableColumn<ApplicationDTO, String> colCgpa;
    @FXML private TableColumn<ApplicationDTO, String> colBranch;
    @FXML private TableColumn<ApplicationDTO, String> colCompany;
    @FXML private TableColumn<ApplicationDTO, String> colJobRole;
    @FXML private TableColumn<ApplicationDTO, String> colDate;
    @FXML private TableColumn<ApplicationDTO, String> colStatus;
    @FXML private Label countLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final ApplicationApiService appApiService = new ApplicationApiService();
    private final JobApiService jobApiService = new JobApiService();
    private final ObservableList<ApplicationDTO> masterData = FXCollections.observableArrayList();
    private FilteredList<ApplicationDTO> filteredData;
    private SearchBar searchBar;

    @FXML
    public void initialize() {
        setupSearchBar();
        setupFilters();
        setupTableColumns();
        loadJobsList();
    }

    private void setupSearchBar() {
        searchBar = new SearchBar("Search candidate, roll, email, or role...", term -> applyFilters());
        searchContainer.getChildren().add(0, searchBar);
    }

    private void setupFilters() {
        statusFilterCombo.getItems().addAll("All Statuses", "APPLIED", "SHORTLISTED", "INTERVIEW_SCHEDULED", "ACCEPTED", "REJECTED");
        statusFilterCombo.getSelectionModel().selectFirst();
        statusFilterCombo.setOnAction(e -> applyFilters());

        branchFilterCombo.getItems().addAll("All Branches", "Computer Science & Engineering", "Information Technology", "Electronics & Communication", "Mechanical Engineering", "Electrical Engineering");
        branchFilterCombo.getSelectionModel().selectFirst();
        branchFilterCombo.setOnAction(e -> applyFilters());

        filteredData = new FilteredList<>(masterData, p -> true);
        applicantsTable.setItems(filteredData);
    }

    private void setupTableColumns() {
        colAppId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colStudentName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentName()));
        colRoll.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentRollNumber()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentEmail()));
        colCgpa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCgpaFormatted()));
        colBranch.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentBranch()));
        colCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colJobRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobTitle()));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAppliedDateFormatted()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        applicantsTable.setPlaceholder(new Label("No student applicants found for the selected criteria."));
    }

    private void loadJobsList() {
        loadingIndicator.setVisible(true);
        Task<List<JobDTO>> task = new Task<>() {
            @Override
            protected List<JobDTO> call() {
                return jobApiService.getCampusJobs();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            List<JobDTO> jobs = task.getValue();
            jobSelectorCombo.getItems().clear();

            // Dummy all option
            JobDTO allOption = new JobDTO();
            allOption.setId(0);
            allOption.setTitle("All Placement Drives");
            jobSelectorCombo.getItems().add(allOption);
            jobSelectorCombo.getItems().addAll(jobs);
            jobSelectorCombo.getSelectionModel().selectFirst();

            jobSelectorCombo.setOnAction(ev -> loadApplicantsForSelectedJob());
            loadApplicantsForSelectedJob();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Network Error", "Could not load campus drives", task.getException().getMessage());
        });

        new Thread(task, "load-jobs-dropdown-thread").start();
    }

    @FXML
    public void loadApplicantsForSelectedJob() {
        JobDTO selectedJob = jobSelectorCombo.getSelectionModel().getSelectedItem();
        loadingIndicator.setVisible(true);

        Task<List<ApplicationDTO>> task = new Task<>() {
            @Override
            protected List<ApplicationDTO> call() {
                if (selectedJob == null || selectedJob.getId() == 0) {
                    // Fetch applicants across all drives
                    List<ApplicationDTO> allApps = new ArrayList<>();
                    for (JobDTO j : jobSelectorCombo.getItems()) {
                        if (j.getId() > 0) {
                            try {
                                allApps.addAll(appApiService.getJobApplicants(j.getId()));
                            } catch (Exception ignored) {}
                        }
                    }
                    return allApps;
                } else {
                    return appApiService.getJobApplicants(selectedJob.getId());
                }
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            masterData.setAll(task.getValue());
            applyFilters();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Failed to retrieve applicants", task.getException().getMessage());
        });

        new Thread(task, "load-applicants-thread").start();
    }

    private void applyFilters() {
        String query = searchBar != null ? searchBar.getText().toLowerCase() : "";
        String statusFilter = statusFilterCombo.getSelectionModel().getSelectedItem();
        String branchFilter = branchFilterCombo.getSelectionModel().getSelectedItem();

        filteredData.setPredicate(app -> {
            // Text search
            if (!query.isEmpty()) {
                boolean matchName = app.getStudentName() != null && app.getStudentName().toLowerCase().contains(query);
                boolean matchRoll = app.getStudentRollNumber() != null && app.getStudentRollNumber().toLowerCase().contains(query);
                boolean matchEmail = app.getStudentEmail() != null && app.getStudentEmail().toLowerCase().contains(query);
                boolean matchRole = app.getJobTitle() != null && app.getJobTitle().toLowerCase().contains(query);
                boolean matchCompany = app.getCompanyName() != null && app.getCompanyName().toLowerCase().contains(query);
                if (!matchName && !matchRoll && !matchEmail && !matchRole && !matchCompany) return false;
            }

            // Status filter
            if (statusFilter != null && !statusFilter.equals("All Statuses")) {
                if (!statusFilter.equalsIgnoreCase(app.getStatus())) return false;
            }

            // Branch filter
            if (branchFilter != null && !branchFilter.equals("All Branches")) {
                if (app.getStudentBranch() == null || !app.getStudentBranch().toLowerCase().contains(branchFilter.toLowerCase()))
                    return false;
            }

            return true;
        });

        countLabel.setText("Showing " + filteredData.size() + " of " + masterData.size() + " applicants");
    }

    @FXML
    private void handleShortlist() {
        updateSelectedStatus("SHORTLISTED");
    }

    @FXML
    private void handleAccept() {
        updateSelectedStatus("ACCEPTED");
    }

    @FXML
    private void handleReject() {
        updateSelectedStatus("REJECTED");
    }

    private void updateSelectedStatus(String newStatus) {
        ApplicationDTO selected = applicantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No applicant selected", "Please select an applicant from the table.");
            return;
        }

        boolean confirm = AlertHelper.showConfirmation("Status Update",
                "Update Applicant #" + selected.getId(),
                "Change status for " + selected.getStudentName() + " (" + selected.getJobTitle() + ") to '" + newStatus + "'?");
        if (!confirm) return;

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return appApiService.updateStatus(selected.getId(), newStatus);
            }
        };

        task.setOnSucceeded(e -> {
            selected.setStatus(newStatus);
            applicantsTable.refresh();
            AlertHelper.showInfo("Status Updated", "Application Updated",
                    selected.getStudentName() + "'s application status changed to " + newStatus);
        });

        task.setOnFailed(e -> {
            AlertHelper.showError("Update Failed", "Could not change status", task.getException().getMessage());
        });

        new Thread(task, "update-status-thread").start();
    }

    @FXML
    private void handleViewDetails() {
        ApplicationDTO selected = applicantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No applicant selected", "Please select an applicant from the table.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Applicant Name: ").append(selected.getStudentName()).append("\n");
        sb.append("Roll Number: ").append(selected.getStudentRollNumber()).append("\n");
        sb.append("Email: ").append(selected.getStudentEmail()).append("\n");
        sb.append("Branch: ").append(selected.getStudentBranch()).append("\n");
        sb.append("CGPA: ").append(selected.getCgpaFormatted()).append("\n\n");
        sb.append("Applied Role: ").append(selected.getJobTitle()).append("\n");
        sb.append("Company: ").append(selected.getCompanyName()).append("\n");
        sb.append("Application Date: ").append(selected.getAppliedDateFormatted()).append("\n");
        sb.append("Current Status: ").append(selected.getStatus()).append("\n");
        sb.append("Remarks: ").append(selected.getRemarks());

        AlertHelper.showInfo("Application Dossier #" + selected.getId(), selected.getStudentName(), sb.toString());
    }

    @FXML
    private void handleExportCsv() {
        if (filteredData.isEmpty()) {
            AlertHelper.showWarning("Empty List", "No applicants to export", "The filtered applicant list is empty.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Applicants CSV");
        chooser.setInitialFileName("nexus_applicants_report.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(applicantsTable.getScene().getWindow());

        if (file != null) {
            try {
                CsvExporter.exportApplicants(filteredData, file);
                AlertHelper.showInfo("Export Complete", "Applicants Exported",
                        "Successfully exported " + filteredData.size() + " applicant records to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                AlertHelper.showError("Export Failed", "Could not save CSV", ex.getMessage());
            }
        }
    }
}
