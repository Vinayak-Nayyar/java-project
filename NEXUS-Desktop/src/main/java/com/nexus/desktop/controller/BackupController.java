package com.nexus.desktop.controller;

import com.nexus.desktop.model.*;
import com.nexus.desktop.service.ApplicationApiService;
import com.nexus.desktop.service.CompanyApiService;
import com.nexus.desktop.service.JobApiService;
import com.nexus.desktop.service.StudentApiService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.BinaryBackup;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BackupController {
    @FXML private Label statusLabel;
    @FXML private TextArea logArea;
    @FXML private ProgressIndicator progressIndicator;

    private final JobApiService jobApiService = new JobApiService();
    private final StudentApiService studentApiService = new StudentApiService();
    private final CompanyApiService companyApiService = new CompanyApiService();
    private final ApplicationApiService applicationApiService = new ApplicationApiService();

    @FXML
    public void initialize() {
        progressIndicator.setVisible(false);
        logArea.setText("NEXUS Java Binary Object Serialization Subsystem Ready.\n" +
                "Uses java.io.Serializable, ObjectOutputStream, and ObjectInputStream.\n" +
                "Snapshots include SHA-256 integrity checksums and full entity graphs.\n");
    }

    @FXML
    private void handleCreateBackup() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Binary Application Snapshot");
        chooser.setInitialFileName("nexus_snapshot_" + System.currentTimeMillis() + ".nexus");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("NEXUS Serialized Files (*.nexus)", "*.nexus"));
        File targetFile = chooser.showSaveDialog(logArea.getScene().getWindow());

        if (targetFile == null) return;

        progressIndicator.setVisible(true);
        statusLabel.setText("Retrieving entities and compiling snapshot...");
        appendLog("Initiating binary backup serialization...");

        Task<BackupSnapshot> task = new Task<>() {
            @Override
            protected BackupSnapshot call() throws Exception {
                List<JobDTO> jobs = jobApiService.getCampusJobs();
                List<StudentDTO> students = studentApiService.getAllStudents();
                List<CompanyDTO> companies = companyApiService.getAllCompanies();

                List<ApplicationDTO> allApps = new ArrayList<>();
                for (JobDTO j : jobs) {
                    try {
                        allApps.addAll(applicationApiService.getJobApplicants(j.getId()));
                    } catch (Exception ignored) {}
                }

                String adminUser = UserSession.getInstance().getName() + " (" + UserSession.getInstance().getEmail() + ")";
                BackupSnapshot snapshot = new BackupSnapshot(
                        adminUser,
                        "Full administrative state snapshot",
                        jobs, allApps, students, companies
                );

                BinaryBackup.createBackup(snapshot, targetFile);
                return snapshot;
            }
        };

        task.setOnSucceeded(e -> {
            progressIndicator.setVisible(false);
            BackupSnapshot snap = task.getValue();
            statusLabel.setText("Backup completed successfully!");
            appendLog("✓ Serialized " + snap.getJobs().size() + " jobs, " +
                    snap.getApplications().size() + " applications, " +
                    snap.getStudents().size() + " students, " +
                    snap.getCompanies().size() + " companies.");
            appendLog("✓ Checksum (SHA-256): " + snap.getChecksum());
            appendLog("✓ Saved to: " + targetFile.getAbsolutePath());

            AlertHelper.showInfo("Backup Created", "Snapshot Saved Successfully",
                    "Application snapshot written to:\n" + targetFile.getAbsolutePath() +
                            "\n\nChecksum: " + snap.getChecksum());
        });

        task.setOnFailed(e -> {
            progressIndicator.setVisible(false);
            Throwable err = task.getException();
            statusLabel.setText("Backup failed: " + err.getMessage());
            appendLog("✗ Error during serialization: " + err.getMessage());
            AlertHelper.showError("Backup Error", "Failed to create binary backup", err.getMessage());
        });

        new Thread(task, "create-backup-thread").start();
    }

    @FXML
    private void handleInspectBackup() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select NEXUS Serialized Snapshot");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("NEXUS Serialized Files (*.nexus)", "*.nexus"));
        File file = chooser.showOpenDialog(logArea.getScene().getWindow());

        if (file == null) return;

        progressIndicator.setVisible(true);
        statusLabel.setText("Deserializing binary snapshot from disk...");
        appendLog("Reading binary file with ObjectInputStream: " + file.getName());

        Task<BackupSnapshot> task = new Task<>() {
            @Override
            protected BackupSnapshot call() throws Exception {
                return BinaryBackup.readBackup(file);
            }
        };

        task.setOnSucceeded(e -> {
            progressIndicator.setVisible(false);
            BackupSnapshot snap = task.getValue();
            boolean valid = BinaryBackup.validateBackup(snap);

            statusLabel.setText(valid ? "Snapshot verified valid!" : "Integrity check failed!");
            appendLog("==========================================");
            appendLog("SNAPSHOT INSPECTION REPORT: " + file.getName());
            appendLog("Version: " + snap.getVersion());
            appendLog("Created: " + snap.getCreatedAt());
            appendLog("Author: " + snap.getAdminUser());
            appendLog("Jobs Count: " + snap.getJobs().size());
            appendLog("Applications Count: " + snap.getApplications().size());
            appendLog("Students Count: " + snap.getStudents().size());
            appendLog("Companies Count: " + snap.getCompanies().size());
            appendLog("Checksum: " + snap.getChecksum());
            appendLog("Integrity Verified: " + (valid ? "PASS ✓" : "FAIL ✗"));
            appendLog("==========================================");

            AlertHelper.showInfo("Snapshot Inspected", "Integrity Check: " + (valid ? "PASSED" : "FAILED"),
                    "File: " + file.getName() +
                            "\nCreated By: " + snap.getAdminUser() +
                            "\nTimestamp: " + snap.getCreatedAt() +
                            "\nJobs: " + snap.getJobs().size() +
                            ", Applications: " + snap.getApplications().size() +
                            ", Students: " + snap.getStudents().size() +
                            "\nChecksum: " + snap.getChecksum());
        });

        task.setOnFailed(e -> {
            progressIndicator.setVisible(false);
            Throwable err = task.getException();
            statusLabel.setText("Deserialization failed: " + err.getMessage());
            appendLog("✗ Error during deserialization: " + err.getMessage());
            AlertHelper.showError("Inspection Error", "Could not read binary snapshot", err.getMessage());
        });

        new Thread(task, "inspect-backup-thread").start();
    }

    private void appendLog(String line) {
        logArea.appendText(line + "\n");
    }
}
