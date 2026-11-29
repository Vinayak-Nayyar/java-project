package com.nexus.desktop.controller;

import com.nexus.desktop.component.SearchBar;
import com.nexus.desktop.model.StudentDTO;
import com.nexus.desktop.service.StudentApiService;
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
import java.math.BigDecimal;
import java.util.List;

public class StudentController {
    @FXML private HBox searchContainer;
    @FXML private ComboBox<String> branchFilterCombo;
    @FXML private ComboBox<String> cgpaFilterCombo;
    @FXML private TableView<StudentDTO> studentsTable;
    @FXML private TableColumn<StudentDTO, String> colId;
    @FXML private TableColumn<StudentDTO, String> colName;
    @FXML private TableColumn<StudentDTO, String> colRoll;
    @FXML private TableColumn<StudentDTO, String> colEmail;
    @FXML private TableColumn<StudentDTO, String> colBranch;
    @FXML private TableColumn<StudentDTO, String> colCgpa;
    @FXML private TableColumn<StudentDTO, String> colGradYear;
    @FXML private TableColumn<StudentDTO, String> colPhone;
    @FXML private TableColumn<StudentDTO, String> colStatus;
    @FXML private Label countLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final StudentApiService studentApiService = new StudentApiService();
    private final ObservableList<StudentDTO> masterData = FXCollections.observableArrayList();
    private FilteredList<StudentDTO> filteredData;
    private SearchBar searchBar;

    @FXML
    public void initialize() {
        setupSearchBar();
        setupFilters();
        setupTableColumns();
        loadStudents();
    }

    private void setupSearchBar() {
        searchBar = new SearchBar("Search by student name or roll number...", term -> applyFilters());
        searchContainer.getChildren().add(0, searchBar);
    }

    private void setupFilters() {
        branchFilterCombo.getItems().addAll("All Branches", "Computer Science & Engineering", "Information Technology", "Electronics & Communication", "Mechanical Engineering", "Electrical Engineering");
        branchFilterCombo.getSelectionModel().selectFirst();
        branchFilterCombo.setOnAction(e -> applyFilters());

        cgpaFilterCombo.getItems().addAll("Any CGPA", "≥ 9.0 CGPA", "≥ 8.0 CGPA", "≥ 7.0 CGPA", "≥ 6.0 CGPA");
        cgpaFilterCombo.getSelectionModel().selectFirst();
        cgpaFilterCombo.setOnAction(e -> applyFilters());

        filteredData = new FilteredList<>(masterData, p -> true);
        studentsTable.setItems(filteredData);
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colRoll.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRollNumber()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colBranch.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBranch()));
        colCgpa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCgpaFormatted()));
        colGradYear.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getGraduationYear())));
        colPhone.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlacementStatus()));

        studentsTable.setPlaceholder(new Label("No registered student profiles found in MySQL database."));
    }

    @FXML
    public void loadStudents() {
        loadingIndicator.setVisible(true);
        Task<List<StudentDTO>> task = new Task<>() {
            @Override
            protected List<StudentDTO> call() {
                return studentApiService.getAllStudents();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            masterData.setAll(task.getValue());
            applyFilters();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Failed to retrieve student directory", task.getException().getMessage());
        });

        new Thread(task, "load-students-thread").start();
    }

    private void applyFilters() {
        String query = searchBar != null ? searchBar.getText().toLowerCase() : "";
        String branchFilter = branchFilterCombo.getSelectionModel().getSelectedItem();
        String cgpaOption = cgpaFilterCombo.getSelectionModel().getSelectedItem();

        BigDecimal minCgpa = BigDecimal.ZERO;
        if (cgpaOption != null && cgpaOption.startsWith("≥ ")) {
            try {
                minCgpa = new BigDecimal(cgpaOption.replace("≥ ", "").replace(" CGPA", ""));
            } catch (Exception ignored) {}
        }

        final BigDecimal threshold = minCgpa;

        filteredData.setPredicate(student -> {
            // Text search
            if (!query.isEmpty()) {
                boolean matchName = student.getName() != null && student.getName().toLowerCase().contains(query);
                boolean matchRoll = student.getRollNumber() != null && student.getRollNumber().toLowerCase().contains(query);
                boolean matchEmail = student.getEmail() != null && student.getEmail().toLowerCase().contains(query);
                if (!matchName && !matchRoll && !matchEmail) return false;
            }

            // Branch filter
            if (branchFilter != null && !branchFilter.equals("All Branches")) {
                if (student.getBranch() == null || !student.getBranch().toLowerCase().contains(branchFilter.toLowerCase()))
                    return false;
            }

            // CGPA filter
            if (threshold.compareTo(BigDecimal.ZERO) > 0) {
                if (student.getCgpa() == null || student.getCgpa().compareTo(threshold) < 0)
                    return false;
            }

            return true;
        });

        countLabel.setText("Showing " + filteredData.size() + " of " + masterData.size() + " students");
    }

    @FXML
    private void handleViewProfile() {
        StudentDTO selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No student selected", "Please select a student record from the table.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Full Name: ").append(selected.getName()).append("\n");
        sb.append("Roll Number: ").append(selected.getRollNumber()).append("\n");
        sb.append("Institutional Email: ").append(selected.getEmail()).append("\n");
        sb.append("Contact Phone: ").append(selected.getPhone()).append("\n");
        sb.append("Department/Branch: ").append(selected.getBranch()).append("\n");
        sb.append("Cumulative CGPA: ").append(selected.getCgpaFormatted()).append("\n");
        sb.append("Graduation Year: ").append(selected.getGraduationYear()).append("\n");
        sb.append("Placement Status: ").append(selected.getPlacementStatus()).append("\n");
        sb.append("Resume Link: ").append(selected.getResumeUrl() != null ? selected.getResumeUrl() : "Not uploaded");

        AlertHelper.showInfo("Student Academic Profile #" + selected.getId(), selected.getName(), sb.toString());
    }

    @FXML
    private void handleExportCsv() {
        if (filteredData.isEmpty()) {
            AlertHelper.showWarning("Empty List", "No students to export", "The filtered student directory is empty.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Student Records CSV");
        chooser.setInitialFileName("nexus_students_directory.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(studentsTable.getScene().getWindow());

        if (file != null) {
            try {
                CsvExporter.exportStudents(filteredData, file);
                AlertHelper.showInfo("Export Complete", "Student Directory Exported",
                        "Successfully exported " + filteredData.size() + " student records to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                AlertHelper.showError("Export Failed", "Could not save CSV", ex.getMessage());
            }
        }
    }
}
