package com.nexus.desktop.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Reusable Metric Card displaying an administrative KPI.
 */
public class DashboardCard extends VBox {
    private final Label titleLabel;
    private final Label valueLabel;
    private final Label descLabel;

    public DashboardCard(String title, String initialValue, String description) {
        getStyleClass().add("card");
        setSpacing(6);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(16, 20, 16, 20));
        setPrefWidth(200);
        setMaxWidth(Double.MAX_VALUE);

        titleLabel = new Label(title.toUpperCase());
        titleLabel.getStyleClass().add("card-title");

        valueLabel = new Label(initialValue);
        valueLabel.getStyleClass().add("card-value");

        descLabel = new Label(description);
        descLabel.getStyleClass().add("card-desc");

        getChildren().addAll(titleLabel, valueLabel, descLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setDescription(String desc) {
        descLabel.setText(desc);
    }
}
