package com.nexus.desktop;

import com.nexus.desktop.util.NavigationManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Main JavaFX Application Bootstrap for the complete NEXUS Desktop System.
 * Serves both Students and Placement Officers with full role-based portal experiences.
 */
public class NexusDesktopApplication extends Application {

    @Override
    public void start(Stage stage) {
        NavigationManager.getInstance().setPrimaryStage(stage);
        NavigationManager.getInstance().showLogin();
    }

    @Override
    public void stop() {
        Platform.exit();
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
