package com.nexus.desktop.util;

import com.nexus.desktop.controller.MainShellController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationManager {
    private static volatile NavigationManager instance;

    private Stage primaryStage;
    private MainShellController shellController;

    private NavigationManager() {}

    public static NavigationManager getInstance() {
        if (instance == null) {
            synchronized (NavigationManager.class) {
                if (instance == null) {
                    instance = new NavigationManager();
                }
            }
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void showLogin() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
                Parent root = loader.load();
                Scene scene = new Scene(root, 650, 720);
                primaryStage.setScene(scene);
                primaryStage.setTitle("NEXUS — Sign In");
                primaryStage.centerOnScreen();
                primaryStage.show();
            } catch (IOException e) {
                AlertHelper.showError("Navigation Error", "Could not load Login view", e.getMessage());
            }
        });
    }

    public void showRegister() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Register.fxml"));
                Parent root = loader.load();
                Scene scene = new Scene(root, 700, 780);
                primaryStage.setScene(scene);
                primaryStage.setTitle("NEXUS — Candidate Registration");
                primaryStage.centerOnScreen();
                primaryStage.show();
            } catch (IOException e) {
                AlertHelper.showError("Navigation Error", "Could not load Register view", e.getMessage());
            }
        });
    }

    public void showMainShell(String initialView) {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainShell.fxml"));
                Parent root = loader.load();
                shellController = loader.getController();

                Scene scene = new Scene(root, 1240, 800);
                primaryStage.setScene(scene);
                primaryStage.setTitle("NEXUS — Smart Placement & Job Management System");
                primaryStage.centerOnScreen();
                primaryStage.show();

                if (initialView != null) {
                    shellController.navigateTo(initialView);
                } else if (SessionManager.getInstance().isAdmin()) {
                    shellController.navigateTo("admin-dashboard");
                } else {
                    shellController.navigateTo("student-dashboard");
                }
            } catch (IOException e) {
                AlertHelper.showError("Navigation Error", "Could not load Main Shell", e.getMessage());
            }
        });
    }

    public void navigateTo(String viewId) {
        if (shellController != null) {
            Platform.runLater(() -> shellController.navigateTo(viewId));
        }
    }
}
