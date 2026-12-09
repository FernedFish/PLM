package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Shared placeholder layout for feature screens. */
final class ScreenTemplate {

    private ScreenTemplate() {}

    static Parent create(String titleText, List<String> sections, Runnable onBack) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 22px;");
        content.getChildren().add(title);

        for (String section : sections) {
            content.getChildren().add(createWireframeBox(section));
        }

        Button backButton = new Button("← BACK TO DASHBOARD");
        backButton.setPrefHeight(40);
        backButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: black;" +
                "-fx-font-size: 13px;"
        );
        if (onBack != null) {
            backButton.setOnAction(event -> onBack.run());
        }
        content.getChildren().add(backButton);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }

    private static Label createWireframeBox(String text) {
        Label box = new Label(text);
        box.setAlignment(Pos.CENTER);
        box.setWrapText(true);
        box.setMaxWidth(Double.MAX_VALUE);
        double minimumHeight = text.contains("TABLE") || text.contains("CHART") ? 220 : 90;
        box.setPrefHeight(Math.max(minimumHeight, 40 + text.lines().count() * 28));
        box.setStyle(
                "-fx-border-color: black;" +
                "-fx-font-size: 17px;"
        );
        return box;
    }
}
