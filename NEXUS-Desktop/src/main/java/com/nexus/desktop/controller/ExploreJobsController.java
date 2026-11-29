package com.nexus.desktop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.desktop.model.NaukriJob;
import com.nexus.desktop.service.JobService;
import com.nexus.desktop.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExploreJobsController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> locationFilterCombo;
    @FXML private ComboBox<String> experienceFilterCombo;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private TableView<NaukriJob> jobsTable;
    @FXML private TableColumn<NaukriJob, String> colTitle;
    @FXML private TableColumn<NaukriJob, String> colCompany;
    @FXML private TableColumn<NaukriJob, String> colLocation;
    @FXML private TableColumn<NaukriJob, String> colSalary;
    @FXML private TableColumn<NaukriJob, String> colExperience;
    @FXML private TableColumn<NaukriJob, String> colSkills;
    @FXML private TableColumn<NaukriJob, String> colCategory;

    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageInfoLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final JobService jobService = new JobService();
    private final ObjectMapper mapper = new ObjectMapper();

    private int currentPage = 1;
    private int totalPages = 1;
    private int totalVacancies = 30000;
    private final int pageSize = 15;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadFilterOptions();
        loadJobs();
    }

    private void setupTableColumns() {
        colTitle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobTitle()));
        colCompany.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCompanyName()));
        colLocation.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation()));
        colSalary.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobSalary()));
        colExperience.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJobExperienceRequired()));
        colSkills.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKeySkills()));
        colCategory.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRoleCategory()));

        jobsTable.setPlaceholder(new Label("No market vacancies matching your filter criteria."));

        // Row double click
        jobsTable.setRowFactory(tv -> {
            TableRow<NaukriJob> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    showJobDetailDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void loadFilterOptions() {
        Task<Map<String, List<String>>> filterTask = new Task<>() {
            @Override
            protected Map<String, List<String>> call() {
                return jobService.getFilterOptions();
            }
        };

        filterTask.setOnSucceeded(e -> {
            Map<String, List<String>> opts = filterTask.getValue();
            if (opts != null) {
                if (opts.containsKey("locations")) {
                    locationFilterCombo.getItems().setAll("All Locations");
                    locationFilterCombo.getItems().addAll(opts.get("locations"));
                    locationFilterCombo.getSelectionModel().selectFirst();
                }
                if (opts.containsKey("experiences")) {
                    experienceFilterCombo.getItems().setAll("All Experience");
                    experienceFilterCombo.getItems().addAll(opts.get("experiences"));
                    experienceFilterCombo.getSelectionModel().selectFirst();
                }
                if (opts.containsKey("roleCategories")) {
                    categoryFilterCombo.getItems().setAll("All Categories");
                    categoryFilterCombo.getItems().addAll(opts.get("roleCategories"));
                    categoryFilterCombo.getSelectionModel().selectFirst();
                }
            }
        });

        new Thread(filterTask, "load-naukri-filters").start();
    }

    @FXML
    public void loadJobs() {
        loadingIndicator.setVisible(true);

        String search = searchField.getText() != null ? searchField.getText().trim() : "";
        String loc = locationFilterCombo.getSelectionModel().getSelectedItem();
        String exp = experienceFilterCombo.getSelectionModel().getSelectedItem();
        String cat = categoryFilterCombo.getSelectionModel().getSelectedItem();

        Task<Map<String, Object>> task = new Task<>() {
            @Override
            protected Map<String, Object> call() {
                return jobService.getNaukriJobs(search, loc, exp, cat, currentPage, pageSize);
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            Map<String, Object> resp = task.getValue();
            if (resp != null) {
                List<NaukriJob> jobs = new ArrayList<>();
                Object jobsObj = resp.get("jobs");
                if (jobsObj instanceof List<?> list) {
                    for (Object item : list) {
                        try {
                            jobs.add(mapper.convertValue(item, NaukriJob.class));
                        } catch (Exception ignored) {}
                    }
                }
                jobsTable.getItems().setAll(jobs);

                if (resp.get("totalPages") instanceof Number n) {
                    totalPages = Math.max(1, n.intValue());
                }
                if (resp.get("total") instanceof Number n) {
                    totalVacancies = n.intValue();
                }

                pageInfoLabel.setText(String.format("Page %d of %d (%s total vacancies)",
                        currentPage, totalPages, String.format("%,d", totalVacancies)));

                prevPageBtn.setDisable(currentPage <= 1);
                nextPageBtn.setDisable(currentPage >= totalPages);
            }
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Could not retrieve market job listings", task.getException().getMessage());
        });

        new Thread(task, "load-naukri-jobs").start();
    }

    @FXML
    private void handleSearch() {
        currentPage = 1;
        loadJobs();
    }

    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadJobs();
        }
    }

    @FXML
    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadJobs();
        }
    }

    @FXML
    private void handleViewDetails() {
        NaukriJob selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No job selected", "Please select a job listing from the table.");
            return;
        }
        showJobDetailDialog(selected);
    }

    private void showJobDetailDialog(NaukriJob job) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NaukriJobDetailDialog.fxml"));
            Parent root = loader.load();

            NaukriJobDetailDialogController ctrl = loader.getController();
            ctrl.setJob(job);

            Stage dialog = new Stage();
            dialog.setTitle(job.getJobTitle() + " - Details");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(jobsTable.getScene().getWindow());
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (Exception ex) {
            AlertHelper.showError("Dialog Error", "Could not open details view", ex.getMessage());
        }
    }
}
