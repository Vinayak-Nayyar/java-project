package com.nexus.desktop.controller;

import com.nexus.desktop.service.AuthService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.NavigationManager;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Button quickFillStudentButton;
    @FXML private Button quickFillAdminButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;

    private final AuthService authService = new AuthService();
    private Runnable onLoginSuccess;

    @FXML
    public void initialize() {
        if (progressIndicator != null) progressIndicator.setVisible(false);

        if (quickFillStudentButton != null) {
            quickFillStudentButton.setOnAction(e -> {
                emailField.setText("aarav.sharma@nexus.edu");
                passwordField.setText("password123");
            });
        }

        if (quickFillAdminButton != null) {
            quickFillAdminButton.setOnAction(e -> {
                emailField.setText("admin.placement@nexus.edu");
                passwordField.setText("admin123");
            });
        }
    }

    public void setOnLoginSuccess(Runnable callback) {
        this.onLoginSuccess = callback;
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }

        loginButton.setDisable(true);
        if (progressIndicator != null) progressIndicator.setVisible(true);
        statusLabel.setText("Authenticating with Spring Boot backend...");

        Task<Boolean> loginTask = new Task<>() {
            @Override
            protected Boolean call() {
                return authService.login(email, password);
            }
        };

        loginTask.setOnSucceeded(e -> {
            loginButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            boolean success = loginTask.getValue();
            if (success) {
                statusLabel.setText("Authentication successful!");
                if (onLoginSuccess != null) {
                    onLoginSuccess.run();
                } else {
                    NavigationManager.getInstance().showMainShell(null);
                }
            } else {
                statusLabel.setText("Login failed: Invalid credentials or account not found.");
            }
        });

        loginTask.setOnFailed(e -> {
            loginButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            Throwable err = loginTask.getException();
            statusLabel.setText("Error: " + (err != null ? err.getMessage() : "Unknown error"));
            AlertHelper.showError("Authentication Failed", "Could not complete login",
                    err != null ? err.getMessage() : "Verify Spring Boot is running on port 8080.");
        });

        new Thread(loginTask, "auth-login-thread").start();
    }

    @FXML
    private void handleGoToRegister() {
        NavigationManager.getInstance().showRegister();
    }
}
