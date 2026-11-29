package com.nexus.desktop.controller;

import com.nexus.desktop.model.Application;
import com.nexus.desktop.model.ApplicationDTO;
import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.service.ApplicationService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.CsvExporter;
import com.nexus.desktop.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MyApplicationsController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private TableView<Application> applicationsTable;
    @FXML private TableColumn<Application, String> colId;
    @FXML private TableColumn<Application, String> colCompany;
    @FXML private TableColumn<Application, String> colRole;
    @FXML private TableColumn<Application, String> colPackage;
    @FXML private TableColumn<Application, String> colDate;
    @FXML private TableColumn<Application, String> colStatus;
    @FXML private TableColumn<Application, String> colRemarks;
    @FXML private Label countLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final ApplicationService appService = new ApplicationService();
    private final ObservableList<Application> masterData = FXCollections.observableArrayList();
    private FilteredList<Application> filteredData;

    @FXML
    public void initialize() {
        setupFilters();
        setupTableColumns();
        loadApplications();
    }

    private void setupFilters() {
        statusFilterCombo.getItems().addAll("All Statuses", "APPLIED", "SHORTLISTED", "ACCEPTED", "REJECTED");
        statusFilterCombo.getSelectionModel().selectFirst();
        statusFilterCombo.setOnAction(e -> applyFilters());

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        filteredData = new FilteredList<>(masterData, p -> true);
        applicationsTable.setItems(filteredData);
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobTitle()));
        colPackage.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSalaryPackage() != null ? d.getValue().getSalaryPackage() + " LPA" : "N/A"));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAppliedDateFormatted()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        colRemarks.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRemarks()));

        applicationsTable.setPlaceholder(new Label("No submitted job applications found."));
    }

    @FXML
    public void loadApplications() {
        loadingIndicator.setVisible(true);
        AuthUser user = SessionManager.getInstance().getCurrentUser();
        int studentId = user != null ? user.getStudentId() : 1;

        Task<List<Application>> task = new Task<>() {
            @Override
            protected List<Application> call() {
                return appService.getStudentApplications(studentId);
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            masterData.setAll(task.getValue());
            applyFilters();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Could not load applications", task.getException().getMessage());
        });

        new Thread(task, "load-my-apps-thread").start();
    }

    private void applyFilters() {
        String query = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
        String status = statusFilterCombo.getSelectionModel().getSelectedItem();

        filteredData.setPredicate(app -> {
            if (!query.isEmpty()) {
                boolean mComp = app.getCompanyName() != null && app.getCompanyName().toLowerCase().contains(query);
                boolean mRole = app.getJobTitle() != null && app.getJobTitle().toLowerCase().contains(query);
                if (!mComp && !mRole) return false;
            }

            if (status != null && !status.equals("All Statuses")) {
                if (!status.equalsIgnoreCase(app.getStatus())) return false;
            }
            return true;
        });

        countLabel.setText("Showing " + filteredData.size() + " of " + masterData.size() + " applications");
    }

    @FXML
    private void handleViewDetails() {
        Application selected = applicationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No application selected", "Please select an application record.");
            return;
        }

        AlertHelper.showInfo("Application Details #" + selected.getId(),
                selected.getJobTitle() + " at " + selected.getCompanyName(),
                "Candidate: " + selected.getStudentName() + " (" + selected.getStudentRollNumber() + ")\n" +
                "Applied Date: " + selected.getAppliedDateFormatted() + "\n" +
                "Current Stage: " + selected.getStatus() + "\n" +
                "Recruiter Remarks: " + (selected.getRemarks() != null && !selected.getRemarks().isEmpty() ? selected.getRemarks() : "Under review"));
    }

    @FXML
    private void handleExportCsv() {
        if (filteredData.isEmpty()) {
            AlertHelper.showWarning("Empty List", "No records", "You have no applications to export.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export My Applications");
        chooser.setInitialFileName("my_applications.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(applicationsTable.getScene().getWindow());

        if (file != null) {
            try {
                List<ApplicationDTO> dtos = new ArrayList<>(filteredData);
                CsvExporter.exportApplicants(dtos, file);
                AlertHelper.showInfo("Export Complete", "Applications Exported", "Saved to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                AlertHelper.showError("Export Failed", "Error writing file", ex.getMessage());
            }
        }
    }
}
