package com.nexus.desktop.controller;

import com.nexus.desktop.model.Job;
import com.nexus.desktop.service.JobService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.SessionManager;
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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class CampusJobsController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> branchFilterCombo;
    @FXML private TableView<Job> campusJobsTable;
    @FXML private TableColumn<Job, String> colId;
    @FXML private TableColumn<Job, String> colCompany;
    @FXML private TableColumn<Job, String> colTitle;
    @FXML private TableColumn<Job, String> colPackage;
    @FXML private TableColumn<Job, String> colMinCgpa;
    @FXML private TableColumn<Job, String> colBranches;
    @FXML private TableColumn<Job, String> colLocation;
    @FXML private TableColumn<Job, String> colVacancies;
    @FXML private TableColumn<Job, String> colDeadline;
    @FXML private Label countLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final JobService jobService = new JobService();
    private final ObservableList<Job> masterData = FXCollections.observableArrayList();
    private FilteredList<Job> filteredData;

    @FXML
    public void initialize() {
        setupFilters();
        setupTableColumns();
        loadCampusJobs();
    }

    private void setupFilters() {
        branchFilterCombo.getItems().addAll("All Branches", "CSE", "IT", "ECE", "ME", "EE");
        branchFilterCombo.getSelectionModel().selectFirst();
        branchFilterCombo.setOnAction(e -> applyFilters());

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        filteredData = new FilteredList<>(masterData, p -> true);
        campusJobsTable.setItems(filteredData);
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colTitle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        colPackage.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPackageFormatted()));
        colMinCgpa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMinCgpa().toPlainString()));
        colBranches.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEligibleBranch()));
        colLocation.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation()));
        colVacancies.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getVacancies())));
        colDeadline.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDeadlineFormatted()));

        campusJobsTable.setPlaceholder(new Label("No campus placement drives currently open."));
    }

    @FXML
    public void loadCampusJobs() {
        loadingIndicator.setVisible(true);

        Task<List<Job>> task = new Task<>() {
            @Override
            protected List<Job> call() {
                return jobService.getCampusJobs();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            masterData.setAll(task.getValue());
            applyFilters();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Could not load campus drives", task.getException().getMessage());
        });

        new Thread(task, "load-campus-jobs-thread").start();
    }

    private void applyFilters() {
        String query = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
        String branch = branchFilterCombo.getSelectionModel().getSelectedItem();

        filteredData.setPredicate(job -> {
            if (!query.isEmpty()) {
                boolean mTitle = job.getTitle() != null && job.getTitle().toLowerCase().contains(query);
                boolean mCompany = job.getCompanyName() != null && job.getCompanyName().toLowerCase().contains(query);
                if (!mTitle && !mCompany) return false;
            }

            if (branch != null && !branch.equals("All Branches")) {
                if (job.getEligibleBranch() == null ||
                        (!job.getEligibleBranch().equalsIgnoreCase("ALL") &&
                                !job.getEligibleBranch().toLowerCase().contains(branch.toLowerCase()))) {
                    return false;
                }
            }
            return true;
        });

        countLabel.setText("Showing " + filteredData.size() + " of " + masterData.size() + " drives");
    }

    @FXML
    private void handleApply() {
        Job selected = campusJobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No drive selected", "Please select a campus placement drive to apply.");
            return;
        }

        if (SessionManager.getInstance().isAdmin()) {
            AlertHelper.showWarning("Role Restriction", "Admin Account", "Placement administrators cannot apply to campus jobs.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/JobApplicationDialog.fxml"));
            Parent root = loader.load();

            JobApplicationDialogController ctrl = loader.getController();
            ctrl.setJob(selected);

            Stage stage = new Stage();
            stage.setTitle("Apply - " + selected.getTitle());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(campusJobsTable.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception ex) {
            AlertHelper.showError("Dialog Error", "Could not open application dialog", ex.getMessage());
        }
    }

    @FXML
    private void handleViewDetails() {
        Job selected = campusJobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No drive selected", "Please select a drive from the table.");
            return;
        }

        AlertHelper.showInfo("Drive Details #" + selected.getId(),
                selected.getTitle() + " (" + selected.getCompanyName() + ")",
                "Package: " + selected.getPackageFormatted() + "\n" +
                "Location: " + selected.getLocation() + "\n" +
                "Min CGPA: " + selected.getMinCgpa() + "\n" +
                "Eligible Branches: " + selected.getEligibleBranch() + "\n" +
                "Available Vacancies: " + selected.getVacancies() + "\n" +
                "Deadline: " + selected.getDeadlineFormatted() + "\n\n" +
                "Job Description:\n" + selected.getDescription());
    }
}
