package com.nexus.desktop.controller;

import com.nexus.desktop.model.CompanyDTO;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.service.CompanyApiService;
import com.nexus.desktop.service.JobApiService;
import com.nexus.desktop.util.AlertHelper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class AddJobModalController {
    @FXML private ComboBox<CompanyDTO> companyComboBox;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> jobTypeComboBox;
    @FXML private TextField salaryField;
    @FXML private TextField locationField;
    @FXML private TextField minCgpaField;
    @FXML private TextField branchField;
    @FXML private TextField vacanciesField;
    @FXML private DatePicker deadlinePicker;
    @FXML private Button submitButton;
    @FXML private Button cancelButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;

    private final JobApiService jobApiService = new JobApiService();
    private final CompanyApiService companyApiService = new CompanyApiService();
    private Runnable onJobCreated;

    @FXML
    public void initialize() {
        progressIndicator.setVisible(false);
        jobTypeComboBox.getItems().addAll("Full-time", "Internship", "Contract");
        jobTypeComboBox.getSelectionModel().selectFirst();
        deadlinePicker.setValue(LocalDate.now().plusMonths(1));

        loadCompanies();
    }

    public void setOnJobCreated(Runnable callback) {
        this.onJobCreated = callback;
    }

    private void loadCompanies() {
        progressIndicator.setVisible(true);
        Task<List<CompanyDTO>> task = new Task<>() {
            @Override
            protected List<CompanyDTO> call() {
                return companyApiService.getAllCompanies();
            }
        };

        task.setOnSucceeded(e -> {
            progressIndicator.setVisible(false);
            companyComboBox.getItems().setAll(task.getValue());
            if (!companyComboBox.getItems().isEmpty()) {
                companyComboBox.getSelectionModel().selectFirst();
            }
        });

        task.setOnFailed(e -> {
            progressIndicator.setVisible(false);
            statusLabel.setText("Could not load partner companies list.");
        });

        new Thread(task, "load-companies-thread").start();
    }

    @FXML
    private void handleSubmit() {
        CompanyDTO selectedCompany = companyComboBox.getSelectionModel().getSelectedItem();
        String title = titleField.getText() != null ? titleField.getText().trim() : "";
        String desc = descriptionArea.getText() != null ? descriptionArea.getText().trim() : "";
        String type = jobTypeComboBox.getSelectionModel().getSelectedItem();
        String loc = locationField.getText() != null ? locationField.getText().trim() : "";
        String branches = branchField.getText() != null ? branchField.getText().trim() : "ALL";
        LocalDate deadlineDate = deadlinePicker.getValue();

        // Validations
        if (selectedCompany == null) {
            statusLabel.setText("Please select a hiring company.");
            return;
        }
        if (title.isEmpty()) {
            statusLabel.setText("Job designation/title is required.");
            return;
        }
        if (loc.isEmpty()) {
            statusLabel.setText("Job location is required.");
            return;
        }
        if (deadlineDate == null) {
            statusLabel.setText("Application deadline date is required.");
            return;
        }

        BigDecimal salary;
        try {
            salary = new BigDecimal(salaryField.getText().trim());
            if (salary.compareTo(BigDecimal.ZERO) <= 0) throw new Exception();
        } catch (Exception ex) {
            statusLabel.setText("Please enter a valid positive salary package (LPA).");
            return;
        }

        BigDecimal minCgpa;
        try {
            minCgpa = new BigDecimal(minCgpaField.getText().trim());
            if (minCgpa.compareTo(BigDecimal.ZERO) < 0 || minCgpa.compareTo(new BigDecimal("10.0")) > 0)
                throw new Exception();
        } catch (Exception ex) {
            statusLabel.setText("Minimum CGPA must be between 0.0 and 10.0.");
            return;
        }

        int vacancies;
        try {
            vacancies = Integer.parseInt(vacanciesField.getText().trim());
            if (vacancies <= 0) throw new Exception();
        } catch (Exception ex) {
            statusLabel.setText("Vacancies count must be at least 1.");
            return;
        }

        JobDTO newJob = new JobDTO();
        newJob.setCompanyId(selectedCompany.getId());
        newJob.setCompanyName(selectedCompany.getName());
        newJob.setTitle(title);
        newJob.setDescription(desc);
        newJob.setJobType(type);
        newJob.setLocation(loc);
        newJob.setSalaryPackage(salary);
        newJob.setMinCgpa(minCgpa);
        newJob.setEligibleBranch(branches);
        newJob.setVacancies(vacancies);
        newJob.setDeadline(Date.valueOf(deadlineDate));
        newJob.setStatus("ACTIVE");

        submitButton.setDisable(true);
        progressIndicator.setVisible(true);
        statusLabel.setText("Submitting drive to Spring Boot backend...");

        Task<JobDTO> submitTask = new Task<>() {
            @Override
            protected JobDTO call() {
                return jobApiService.createJob(newJob);
            }
        };

        submitTask.setOnSucceeded(e -> {
            submitButton.setDisable(false);
            progressIndicator.setVisible(false);
            AlertHelper.showInfo("Drive Created", "Placement Drive Published",
                    "Drive ID #" + submitTask.getValue().getId() + " published successfully.");
            if (onJobCreated != null) {
                onJobCreated.run();
            }
            closeModal();
        });

        submitTask.setOnFailed(e -> {
            submitButton.setDisable(false);
            progressIndicator.setVisible(false);
            Throwable err = submitTask.getException();
            statusLabel.setText("Creation failed: " + (err != null ? err.getMessage() : "Unknown error"));
            AlertHelper.showError("Submission Failed", "Could not create job drive",
                    err != null ? err.getMessage() : "Check backend logs.");
        });

        new Thread(submitTask, "create-job-thread").start();
    }

    @FXML
    private void handleCancel() {
        closeModal();
    }

    private void closeModal() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }
}
