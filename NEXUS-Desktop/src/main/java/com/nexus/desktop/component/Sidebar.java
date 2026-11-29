package com.nexus.desktop.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Fixed left navigation sidebar for the NEXUS Desktop Administration Application.
 */
public class Sidebar extends VBox {
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final Consumer<String> onNavigate;
    private String currentView = "dashboard";

    public Sidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        getStyleClass().add("sidebar");
        setSpacing(6);
        setPrefWidth(240);
        setMaxWidth(240);

        // Header Brand
        VBox brandBox = new VBox(2);
        brandBox.setPadding(new Insets(0, 8, 20, 8));

        Label brandTitle = new Label("NEXUS");
        brandTitle.getStyleClass().add("sidebar-brand-title");

        Label brandSubtitle = new Label("ADMIN CONSOLE");
        brandSubtitle.getStyleClass().add("sidebar-brand-subtitle");

        brandBox.getChildren().addAll(brandTitle, brandSubtitle);
        getChildren().add(brandBox);

        // Navigation Items
        addNavItem("dashboard", "📊  Dashboard");
        addNavItem("jobs", "💼  Job Drives");
        addNavItem("applicants", "👥  Applicants");
        addNavItem("students", "🎓  Students");
        addNavItem("reports", "📈  Reports & Analytics");
        addNavItem("backup", "💾  Backup & Restore");
        addNavItem("settings", "⚙️  Settings");

        // Spacer
        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().add(spacer);

        // Version Info
        VBox footerBox = new VBox(4);
        footerBox.setAlignment(Pos.CENTER_LEFT);
        footerBox.setPadding(new Insets(10, 8, 0, 8));

        Label vLabel = new Label("NEXUS Desktop v1.0.0");
        vLabel.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11px;");

        Label hostLabel = new Label("Connected: localhost:8080");
        hostLabel.setStyle("-fx-text-fill: #6EE7B7; -fx-font-size: 10px;");

        footerBox.getChildren().addAll(vLabel, hostLabel);
        getChildren().add(footerBox);

        // Select dashboard initially
        selectView("dashboard");
    }

    private void addNavItem(String viewId, String labelText) {
        Button btn = new Button(labelText);
        btn.getStyleClass().add("sidebar-nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);

        btn.setOnAction(e -> {
            selectView(viewId);
            if (onNavigate != null) {
                onNavigate.accept(viewId);
            }
        });

        navButtons.put(viewId, btn);
        getChildren().add(btn);
    }

    public void selectView(String viewId) {
        this.currentView = viewId;
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(viewId)) {
                if (!entry.getValue().getStyleClass().contains("sidebar-nav-button-active")) {
                    entry.getValue().getStyleClass().add("sidebar-nav-button-active");
                }
            } else {
                entry.getValue().getStyleClass().remove("sidebar-nav-button-active");
            }
        }
    }

    public String getCurrentView() {
        return currentView;
    }
}
