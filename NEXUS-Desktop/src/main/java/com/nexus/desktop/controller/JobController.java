package com.nexus.desktop.controller;

import com.nexus.desktop.component.SearchBar;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.service.JobApiService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.CsvExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class JobController {
    @FXML private HBox searchContainer;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private TableView<JobDTO> jobsTable;
    @FXML private TableColumn<JobDTO, String> colId;
    @FXML private TableColumn<JobDTO, String> colCompany;
    @FXML private TableColumn<JobDTO, String> colTitle;
    @FXML private TableColumn<JobDTO, String> colCategory;
    @FXML private TableColumn<JobDTO, String> colLocation;
    @FXML private TableColumn<JobDTO, String> colPackage;
    @FXML private TableColumn<JobDTO, String> colMinCgpa;
    @FXML private TableColumn<JobDTO, String> colBranches;
    @FXML private TableColumn<JobDTO, String> colVacancies;
    @FXML private TableColumn<JobDTO, String> colDeadline;
    @FXML private TableColumn<JobDTO, String> colStatus;
    @FXML private Label countLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final JobApiService jobApiService = new JobApiService();
    private final ObservableList<JobDTO> masterData = FXCollections.observableArrayList();
    private FilteredList<JobDTO> filteredData;
    private SearchBar searchBar;

    @FXML
    public void initialize() {
        setupSearchBar();
        setupFilters();
        setupTableColumns();
        loadJobs();
    }

    private void setupSearchBar() {
        searchBar = new SearchBar("Search by designation or company...", term -> applyFilters());
        searchContainer.getChildren().add(0, searchBar);
    }

    private void setupFilters() {
        statusFilterCombo.getItems().addAll("All Statuses", "ACTIVE", "EXPIRED", "CLOSED");
        statusFilterCombo.getSelectionModel().selectFirst();
        statusFilterCombo.setOnAction(e -> applyFilters());

        categoryFilterCombo.getItems().addAll("All Categories", "Full-time", "Internship", "Contract");
        categoryFilterCombo.getSelectionModel().selectFirst();
        categoryFilterCombo.setOnAction(e -> applyFilters());

        filteredData = new FilteredList<>(masterData, p -> true);
        jobsTable.setItems(filteredData);
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colTitle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        colCategory.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobType()));
        colLocation.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation()));
        colPackage.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPackageFormatted()));
        colMinCgpa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMinCgpa().toPlainString()));
        colBranches.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEligibleBranch()));
        colVacancies.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getVacancies())));
        colDeadline.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDeadlineFormatted()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        jobsTable.setPlaceholder(new Label("No campus placement drives currently available."));
    }

    @FXML
    public void loadJobs() {
        loadingIndicator.setVisible(true);
        Task<List<JobDTO>> task = new Task<>() {
            @Override
            protected List<JobDTO> call() {
                return jobApiService.getCampusJobs();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            masterData.setAll(task.getValue());
            applyFilters();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            Throwable err = task.getException();
            AlertHelper.showError("Network Error", "Could not load placement drives",
                    err != null ? err.getMessage() : "Check backend connection.");
        });

        new Thread(task, "nexus-jobs-loader").start();
    }

    private void applyFilters() {
        String query = searchBar != null ? searchBar.getText().toLowerCase() : "";
        String statusFilter = statusFilterCombo.getSelectionModel().getSelectedItem();
        String catFilter = categoryFilterCombo.getSelectionModel().getSelectedItem();

        filteredData.setPredicate(job -> {
            // Text search
            if (!query.isEmpty()) {
                boolean matchTitle = job.getTitle() != null && job.getTitle().toLowerCase().contains(query);
                boolean matchCompany = job.getCompanyName() != null && job.getCompanyName().toLowerCase().contains(query);
                boolean matchLoc = job.getLocation() != null && job.getLocation().toLowerCase().contains(query);
                if (!matchTitle && !matchCompany && !matchLoc) return false;
            }

            // Status filter
            if (statusFilter != null && !statusFilter.equals("All Statuses")) {
                if (!statusFilter.equalsIgnoreCase(job.getStatus())) return false;
            }

            // Category filter
            if (catFilter != null && !catFilter.equals("All Categories")) {
                if (!catFilter.equalsIgnoreCase(job.getJobType())) return false;
            }

            return true;
        });

        countLabel.setText("Showing " + filteredData.size() + " of " + masterData.size() + " drives");
    }

    @FXML
    private void handleAddDrive() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/add_job_modal.fxml"));
            Parent root = loader.load();

            AddJobModalController controller = loader.getController();
            controller.setOnJobCreated(this::loadJobs);

            Stage modalStage = new Stage();
            modalStage.setTitle("Post Placement Drive - NEXUS");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(jobsTable.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (Exception ex) {
            AlertHelper.showError("Dialog Error", "Could not open Add Drive dialog", ex.getMessage());
        }
    }

    @FXML
    private void handleViewDetails() {
        JobDTO selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No drive selected", "Please select a placement drive from the table.");
            return;
        }

        StringBuilder info = new StringBuilder();
        info.append("Designation: ").append(selected.getTitle()).append("\n");
        info.append("Company: ").append(selected.getCompanyName()).append("\n");
        info.append("Package: ").append(selected.getPackageFormatted()).append("\n");
        info.append("Min CGPA: ").append(selected.getMinCgpa()).append("\n");
        info.append("Eligible Branches: ").append(selected.getEligibleBranch()).append("\n");
        info.append("Location: ").append(selected.getLocation()).append("\n");
        info.append("Vacancies: ").append(selected.getVacancies()).append("\n");
        info.append("Deadline: ").append(selected.getDeadlineFormatted()).append("\n");
        info.append("Status: ").append(selected.getStatus()).append("\n\n");
        info.append("Job Description:\n").append(selected.getDescription() != null ? selected.getDescription() : "None provided");

        AlertHelper.showInfo("Job Drive Details #" + selected.getId(), selected.getTitle(), info.toString());
    }

    @FXML
    private void handleDeleteDrive() {
        JobDTO selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No drive selected", "Please select a placement drive to delete.");
            return;
        }

        boolean confirm = AlertHelper.showConfirmation("Confirm Deletion",
                "Delete Drive #" + selected.getId(),
                "Are you sure you want to delete '" + selected.getTitle() + "' at " + selected.getCompanyName() + "?");
        if (!confirm) return;

        Task<Boolean> deleteTask = new Task<>() {
            @Override
            protected Boolean call() {
                return jobApiService.deleteJob(selected.getId());
            }
        };

        deleteTask.setOnSucceeded(e -> {
            AlertHelper.showInfo("Deleted", "Drive Removed", "Placement drive #" + selected.getId() + " has been deleted.");
            loadJobs();
        });

        deleteTask.setOnFailed(e -> {
            Throwable err = deleteTask.getException();
            AlertHelper.showError("Deletion Failed", "Could not delete drive",
                    err != null ? err.getMessage() : "Check backend logs.");
        });

        new Thread(deleteTask, "delete-job-thread").start();
    }

    @FXML
    private void handleExportCsv() {
        if (filteredData.isEmpty()) {
            AlertHelper.showWarning("Empty List", "No records to export", "The filtered drive list has no records.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Placement Drives CSV");
        chooser.setInitialFileName("nexus_placement_drives.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(jobsTable.getScene().getWindow());

        if (file != null) {
            try {
                CsvExporter.exportJobs(filteredData, file);
                AlertHelper.showInfo("Export Complete", "Drives Exported",
                        "Successfully exported " + filteredData.size() + " drives to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                AlertHelper.showError("Export Failed", "Could not save CSV", ex.getMessage());
            }
        }
    }
}
