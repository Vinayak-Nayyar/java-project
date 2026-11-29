package com.nexus.desktop.controller;

import com.nexus.desktop.model.Company;
import com.nexus.desktop.service.CompanyService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.CsvExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class ManageCompaniesController {
    @FXML private TextField searchField;
    @FXML private TableView<Company> companiesTable;
    @FXML private TableColumn<Company, String> colId;
    @FXML private TableColumn<Company, String> colName;
    @FXML private TableColumn<Company, String> colIndustry;
    @FXML private TableColumn<Company, String> colLocation;
    @FXML private TableColumn<Company, String> colWebsite;
    @FXML private TableColumn<Company, String> colEmail;
    @FXML private TableColumn<Company, String> colDescription;
    @FXML private Label countLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private final CompanyService companyService = new CompanyService();
    private final ObservableList<Company> masterData = FXCollections.observableArrayList();
    private FilteredList<Company> filteredData;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupFilters();
        loadCompanies();
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colIndustry.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIndustry()));
        colLocation.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation()));
        colWebsite.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWebsite()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getContactEmail()));
        colDescription.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));

        companiesTable.setPlaceholder(new Label("No hiring partner companies found."));
    }

    private void setupFilters() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        filteredData = new FilteredList<>(masterData, p -> true);
        companiesTable.setItems(filteredData);
    }

    @FXML
    public void loadCompanies() {
        loadingIndicator.setVisible(true);

        Task<List<Company>> task = new Task<>() {
            @Override
            protected List<Company> call() {
                return companyService.getCompanies();
            }
        };

        task.setOnSucceeded(e -> {
            loadingIndicator.setVisible(false);
            masterData.setAll(task.getValue());
            applyFilters();
        });

        task.setOnFailed(e -> {
            loadingIndicator.setVisible(false);
            AlertHelper.showError("Load Error", "Could not load companies", task.getException().getMessage());
        });

        new Thread(task, "load-companies-thread").start();
    }

    private void applyFilters() {
        String query = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
        filteredData.setPredicate(comp -> {
            if (!query.isEmpty()) {
                boolean mName = comp.getName() != null && comp.getName().toLowerCase().contains(query);
                boolean mInd = comp.getIndustry() != null && comp.getIndustry().toLowerCase().contains(query);
                boolean mLoc = comp.getLocation() != null && comp.getLocation().toLowerCase().contains(query);
                if (!mName && !mInd && !mLoc) return false;
            }
            return true;
        });
        countLabel.setText("Showing " + filteredData.size() + " of " + masterData.size() + " companies");
    }

    @FXML
    private void handleAddCompany() {
        Dialog<Company> dialog = new Dialog<>();
        dialog.setTitle("Register New Hiring Partner");
        dialog.setHeaderText("Add an approved corporate placement partner.");

        ButtonType saveBtnType = new ButtonType("Add Partner", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameInput = new TextField();
        nameInput.setPromptText("Company Name, e.g. Acme Systems");
        TextField indInput = new TextField();
        indInput.setPromptText("Industry, e.g. Cloud & AI Infrastructure");
        TextField locInput = new TextField();
        locInput.setPromptText("Location, e.g. Bengaluru, Karnataka");
        TextField webInput = new TextField();
        webInput.setPromptText("https://acme.io");
        TextField emailInput = new TextField();
        emailInput.setPromptText("campus@acme.io");
        TextArea descInput = new TextArea();
        descInput.setPromptText("Brief organization profile...");
        descInput.setPrefRowCount(2);

        grid.add(new Label("Company Name *:"), 0, 0);
        grid.add(nameInput, 1, 0);
        grid.add(new Label("Industry Sector:"), 0, 1);
        grid.add(indInput, 1, 1);
        grid.add(new Label("Location:"), 0, 2);
        grid.add(locInput, 1, 2);
        grid.add(new Label("Website:"), 0, 3);
        grid.add(webInput, 1, 3);
        grid.add(new Label("Recruiter Email:"), 0, 4);
        grid.add(emailInput, 1, 4);
        grid.add(new Label("Description:"), 0, 5);
        grid.add(descInput, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveBtnType) {
                if (nameInput.getText().trim().isEmpty()) {
                    AlertHelper.showWarning("Required", "Validation", "Company name is required.");
                    return null;
                }
                Company c = new Company();
                c.setName(nameInput.getText().trim());
                c.setIndustry(indInput.getText().trim());
                c.setLocation(locInput.getText().trim());
                c.setWebsite(webInput.getText().trim());
                c.setContactEmail(emailInput.getText().trim());
                c.setDescription(descInput.getText().trim());
                return c;
            }
            return null;
        });

        Optional<Company> result = dialog.showAndWait();
        result.ifPresent(newComp -> {
            Task<Company> task = new Task<>() {
                @Override
                protected Company call() {
                    return companyService.createCompany(newComp);
                }
            };
            task.setOnSucceeded(e -> {
                AlertHelper.showInfo("Partner Registered", "Company Added", "New partner company registered successfully.");
                loadCompanies();
            });
            task.setOnFailed(e -> AlertHelper.showError("Save Error", "Could not register company", task.getException().getMessage()));
            new Thread(task, "create-company-thread").start();
        });
    }

    @FXML
    private void handleDeleteCompany() {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Selection Required", "No company selected", "Please select a partner company to delete.");
            return;
        }

        boolean ok = AlertHelper.showConfirmation("Confirm Removal", "Delete Partner #" + selected.getId(),
                "Are you sure you want to remove " + selected.getName() + " from the partner directory?");
        if (!ok) return;

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return companyService.deleteCompany(selected.getId());
            }
        };

        task.setOnSucceeded(e -> {
            AlertHelper.showInfo("Deleted", "Partner Removed", selected.getName() + " was deleted.");
            loadCompanies();
        });

        task.setOnFailed(e -> AlertHelper.showError("Delete Error", "Could not remove company", task.getException().getMessage()));
        new Thread(task, "delete-company-thread").start();
    }

    @FXML
    private void handleExportCsv() {
        if (filteredData.isEmpty()) {
            AlertHelper.showWarning("Empty List", "No companies", "The company table is empty.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Partner Companies");
        chooser.setInitialFileName("nexus_partner_companies.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(companiesTable.getScene().getWindow());

        if (file != null) {
            try {
                // Export simple CSV
                java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter(file));
                w.write("ID,Company Name,Industry,Location,Website,Contact Email\n");
                for (Company c : filteredData) {
                    w.write(String.format("%d,%s,%s,%s,%s,%s\n",
                            c.getId(),
                            CsvExporter.escape(c.getName()),
                            CsvExporter.escape(c.getIndustry()),
                            CsvExporter.escape(c.getLocation()),
                            CsvExporter.escape(c.getWebsite()),
                            CsvExporter.escape(c.getContactEmail())));
                }
                w.close();
                AlertHelper.showInfo("Export Complete", "Companies Exported", "Saved to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                AlertHelper.showError("Export Failed", "Error writing file", ex.getMessage());
            }
        }
    }
}
