package com.nexus.desktop.util;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class AlertHelper {

    public static void showInfo(String title, String header, String content) {
        runOnFx(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    public static void showWarning(String title, String header, String content) {
        runOnFx(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    public static void showError(String title, String header, String content) {
        runOnFx(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    public static boolean showConfirmation(String title, String header, String content) {
        if (!Platform.isFxApplicationThread()) {
            final boolean[] result = new boolean[1];
            // If called from background, wait on FX thread
            javafx.concurrent.Task<Boolean> task = new javafx.concurrent.Task<>() {
                @Override
                protected Boolean call() {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle(title);
                    alert.setHeaderText(header);
                    alert.setContentText(content);
                    Optional<ButtonType> opt = alert.showAndWait();
                    return opt.isPresent() && opt.get() == ButtonType.OK;
                }
            };
            Platform.runLater(task);
            try {
                return task.get();
            } catch (Exception e) {
                return false;
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            Optional<ButtonType> opt = alert.showAndWait();
            return opt.isPresent() && opt.get() == ButtonType.OK;
        }
    }

    private static void runOnFx(Runnable r) {
        if (Platform.isFxApplicationThread()) {
            r.run();
        } else {
            Platform.runLater(r);
        }
    }
}
