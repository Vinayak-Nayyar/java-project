package com.nexus.desktop;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Convenience entrypoint alias.
 */
public class NexusAdminApp extends Application {
    private final NexusDesktopApplication delegate = new NexusDesktopApplication();

    @Override
    public void start(Stage stage) {
        delegate.start(stage);
    }

    public static void main(String[] args) {
        NexusDesktopApplication.main(args);
    }
}
