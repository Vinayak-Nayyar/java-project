package com.nexus.desktop.component;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

/**
 * Reusable search bar input with real-time text listener and clear button.
 */
public class SearchBar extends HBox {
    private final TextField searchField;
    private final Button clearBtn;

    public SearchBar(String placeholder, Consumer<String> onSearch) {
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(6);

        searchField = new TextField();
        searchField.setPromptText(placeholder);
        searchField.setPrefWidth(280);

        clearBtn = new Button("✕");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> {
            searchField.clear();
            if (onSearch != null) onSearch.accept("");
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (onSearch != null) onSearch.accept(newVal != null ? newVal.trim() : "");
        });

        getChildren().addAll(searchField, clearBtn);
    }

    public String getText() {
        return searchField.getText() != null ? searchField.getText().trim() : "";
    }

    public void clear() {
        searchField.clear();
    }
}
