package com.nexus.desktop.controller;

import com.nexus.desktop.service.AuthService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.NavigationManager;
import com.nexus.desktop.util.ValidationUtil;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;

public class RegisterController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField rollField;
    @FXML private ComboBox<String> branchCombo;
    @FXML private TextField cgpaField;
    @FXML private TextField gradYearField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private Button registerButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        if (progressIndicator != null) progressIndicator.setVisible(false);

        branchCombo.getItems().addAll(
                "Computer Science & Engineering",
                "Information Technology",
                "Electronics & Communication",
                "Mechanical Engineering",
                "Electrical Engineering",
                "Civil Engineering"
        );
        branchCombo.getSelectionModel().selectFirst();

        roleCombo.getItems().addAll("STUDENT", "ADMIN");
        roleCombo.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleRegister() {
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String pass = passwordField.getText() != null ? passwordField.getText() : "";
        String confirmPass = confirmPasswordField.getText() != null ? confirmPasswordField.getText() : "";
        String roll = rollField.getText() != null ? rollField.getText().trim() : "";
        String branch = branchCombo.getSelectionModel().getSelectedItem();
        String cgpaStr = cgpaField.getText() != null ? cgpaField.getText().trim() : "";
        String gradStr = gradYearField.getText() != null ? gradYearField.getText().trim() : "";
        String phone = phoneField.getText() != null ? phoneField.getText().trim() : "";
        String role = roleCombo.getSelectionModel().getSelectedItem();

        // Validations
        if (name.isEmpty()) {
            statusLabel.setText("Full name is required.");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            statusLabel.setText("Please enter a valid institutional email.");
            return;
        }
        if (!ValidationUtil.isValidPassword(pass)) {
            statusLabel.setText("Password must be at least 6 characters.");
            return;
        }
        if (!pass.equals(confirmPass)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }
        if ("STUDENT".equalsIgnoreCase(role)) {
            if (!ValidationUtil.isValidRollNumber(roll)) {
                statusLabel.setText("A valid roll number is required.");
                return;
            }
            if (!ValidationUtil.isValidCgpa(cgpaStr)) {
                statusLabel.setText("CGPA must be between 0.0 and 10.0.");
                return;
            }
        }

        BigDecimal cgpa = BigDecimal.ZERO;
        try {
            cgpa = new BigDecimal(cgpaStr);
        } catch (Exception ignored) {}

        Integer gradYear = 2027;
        try {
            gradYear = Integer.parseInt(gradStr);
        } catch (Exception ignored) {}

        registerButton.setDisable(true);
        if (progressIndicator != null) progressIndicator.setVisible(true);
        statusLabel.setText("Submitting candidate registration to Spring Boot...");

        final BigDecimal finalCgpa = cgpa;
        final Integer finalGradYear = gradYear;

        Task<Boolean> registerTask = new Task<>() {
            @Override
            protected Boolean call() {
                return authService.register(name, email, pass, role, phone, branch, finalCgpa, finalGradYear, roll, null);
            }
        };

        registerTask.setOnSucceeded(e -> {
            registerButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            boolean ok = registerTask.getValue();
            if (ok) {
                AlertHelper.showInfo("Registration Complete", "Account Registered Successfully",
                        "Welcome to NEXUS, " + name + "! Your profile has been created.");
                NavigationManager.getInstance().showMainShell(null);
            } else {
                statusLabel.setText("Registration rejected by backend. Check if email/roll already exists.");
            }
        });

        registerTask.setOnFailed(e -> {
            registerButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            Throwable err = registerTask.getException();
            statusLabel.setText("Registration error: " + (err != null ? err.getMessage() : "Unknown"));
            AlertHelper.showError("Registration Failed", "Could not register account",
                    err != null ? err.getMessage() : "Check Spring Boot logs.");
        });

        new Thread(registerTask, "auth-register-thread").start();
    }

    @FXML
    private void handleBackToLogin() {
        NavigationManager.getInstance().showLogin();
    }
}
