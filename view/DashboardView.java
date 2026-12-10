package view;

import app.AppContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DashboardView {

    private final BorderPane root;

    public DashboardView() {

        root = new BorderPane();
        root.setPadding(new Insets(20));

        root.setTop(createHeader());
        root.setLeft(createMainMenu());
        root.setCenter(createDashboardHome());

        BorderPane.setMargin(
            root.getLeft(),
            new Insets(25, 20, 0, 0)
        );

        BorderPane.setMargin(
            root.getCenter(),
            new Insets(25, 0, 0, 0)
        );
    }

    public Parent getView() {
        return root;
    }

    // Header
    private HBox createHeader() {

        Label farmerName = new Label("FARMER'S NAME");
        farmerName.setAlignment(Pos.CENTER_LEFT);
        farmerName.setMaxWidth(Double.MAX_VALUE);
        farmerName.setPrefHeight(70);
        farmerName.setPadding(new Insets(15));

        farmerName.setStyle(
            "-fx-border-color: black;" +
            "-fx-font-size: 16px;"
        );

        Button logo = new Button("PLM LOGO");
        logo.setAlignment(Pos.CENTER);
        logo.setPrefSize(110, 70);

        logo.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 14px;"
        );

        logo.setOnAction(event -> showTeamPopup());

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
            farmerName,
            Priority.ALWAYS
        );

        header.getChildren().addAll(
            farmerName,
            logo
        );

        return header;
    }

    // Team photo popup
    private void showTeamPopup() {

        Stage popup = new Stage();

        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("The People Behind PLM");

        Label title = new Label("THE PEOPLE BEHIND PLM");
        title.setStyle("-fx-font-size: 22px;");

        Label photoPlaceholder = createWireframeBox(
            "GROUP PHOTO\n\nOur team photo goes here"
        );

        photoPlaceholder.setPrefHeight(300);

        Label description = new Label(
            "PLM DEVELOPMENT TEAM"
        );

        Button closeButton = new Button("CLOSE");
        closeButton.setPrefWidth(120);
        closeButton.setPrefHeight(40);

        closeButton.setOnAction(event -> popup.close());

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);

        content.getChildren().addAll(
            title,
            photoPlaceholder,
            description,
            closeButton
        );

        Scene scene = new Scene(content, 550, 520);

        popup.setScene(scene);
        popup.setResizable(false);
        popup.showAndWait();
    }

    // Main menu
    private VBox createMainMenu() {

        Label title = new Label("MAIN MENU");
        title.setStyle("-fx-font-size: 20px;");

        Button inventoryButton = createMenuButton(
            "INVENTORY",
            () -> root.setCenter(
                createSectionMenu(
                    "INVENTORY",
                    "ADD CROP",
                    "ADD MATERIAL",
                    "EDIT / UPDATE",
                    "DELETE"
                )
            )
        );

        Button buySellButton = createMenuButton(
            "BUY & SELL",
            () -> root.setCenter(
                createSectionMenu(
                    "BUY & SELL",
                    "BUY",
                    "SELL",
                    "TRANSACTION HISTORY"
                )
            )
        );

        Button calculatorButton = createMenuButton(
            "COST CALCULATOR",
            () -> root.setCenter(
                createSectionMenu(
                    "COST CALCULATOR",
                    "ADD MATERIAL",
                    "CALCULATE",
                    "CLEAR"
                )
            )
        );

        Button marketTrendButton = createMenuButton(
            "MARKET TREND",
            () -> root.setCenter(
                createSectionMenu(
                    "MARKET TREND",
                    "VIEW TREND",
                    "VIEW MARKET PRICES"
                )
            )
        );

        VBox menu = new VBox(20);
        menu.setPadding(new Insets(20));
        menu.setPrefWidth(260);
        menu.setMinWidth(260);
        menu.setAlignment(Pos.TOP_CENTER);
        menu.setStyle("-fx-border-color: black;");

        menu.getChildren().addAll(
            title,
            inventoryButton,
            buySellButton,
            calculatorButton,
            marketTrendButton
        );

        return menu;
    }

    // Dashboard home
    private VBox createDashboardHome() {

        Label title = new Label("MARKET TREND");
        title.setStyle("-fx-font-size: 22px;");

        Label topTen = new Label("TOP 10 CROPS");
        topTen.setAlignment(Pos.CENTER);
        topTen.setMaxWidth(Double.MAX_VALUE);
        topTen.setPrefHeight(300);

        topTen.setStyle(
            "-fx-border-color: black;" +
            "-fx-font-size: 20px;"
        );

        Button topHundredButton = new Button("← VIEW TOP 100");
        topHundredButton.setMaxWidth(Double.MAX_VALUE);
        topHundredButton.setPrefHeight(55);

        topHundredButton.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 15px;"
        );

        topHundredButton.setOnAction(event ->
            root.setCenter(createTop100Panel())
        );

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        content.getChildren().addAll(
            title,
            topTen,
            topHundredButton
        );

        return content;
    }

    // Section submenu
    private VBox createSectionMenu(
        String sectionTitle,
        String... actions
    ) {

        Label title = new Label(sectionTitle);
        title.setStyle("-fx-font-size: 22px;");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        content.getChildren().add(title);

        for (String action : actions) {

            Button actionButton = createMenuButton(
                action,
                () -> root.setCenter(
                    createActionPanel(sectionTitle, action)
                )
            );

            content.getChildren().add(actionButton);
        }

        content.getChildren().add(
            createBackButton()
        );

        return content;
    }

    // Individual action wireframe
    private Node createActionPanel(
        String sectionTitle,
        String actionTitle
    ) {

        // CONNECTED: real screens replace the wireframe, one section at a time
        if (sectionTitle.equals("BUY & SELL")) {

            VBox panel = new BuySellView(AppContext.get().buySell())
                .createPanel(actionTitle);

            panel.getChildren().add(0, createBackToSectionButton(sectionTitle));

            return scrollable(panel);
        }

        if (sectionTitle.equals("INVENTORY")) {
            VBox panel = new InventoryView(AppContext.get().inventory()).createPanel(actionTitle);
            panel.getChildren().add(0, createBackToSectionButton(sectionTitle));
            return scrollable(panel);
        }

        if (sectionTitle.equals("COST CALCULATOR")) {
            VBox panel = new CalculatorView(AppContext.get().calculator()).createPanel(actionTitle);
            panel.getChildren().add(0, createBackToSectionButton(sectionTitle));
            return scrollable(panel);
        }

        if (sectionTitle.equals("MARKET TREND")) {
            VBox panel = new TrendView(AppContext.get().trends()).createPanel(actionTitle);
            panel.getChildren().add(0, createBackToSectionButton(sectionTitle));
            return scrollable(panel);
        }

        Label title = new Label(actionTitle);
        title.setStyle("-fx-font-size: 22px;");

        Label description = new Label(
            "This is the " + actionTitle.toLowerCase() + " area."
        );

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
            createBackToSectionButton(sectionTitle),
            title,
            description
        );

        String[] fields = getActionFields(
            sectionTitle,
            actionTitle
        );

        for (String field : fields) {

            Label placeholder = createWireframeBox(field);
            placeholder.setPrefHeight(65);

            content.getChildren().add(placeholder);
        }

        return content;
    }

    // Wireframe contents for each action
    private String[] getActionFields(
        String sectionTitle,
        String actionTitle
    ) {

        if (sectionTitle.equals("INVENTORY")) {

            switch (actionTitle) {

                case "ADD CROP":
                    return new String[] {
                        "CROP NAME",
                        "QUANTITY",
                        "UNIT",
                        "DATE"
                    };

                case "ADD MATERIAL":
                    return new String[] {
                        "MATERIAL NAME",
                        "QUANTITY",
                        "UNIT",
                        "PRICE"
                    };

                case "EDIT / UPDATE":
                    return new String[] {
                        "SELECT ITEM",
                        "ITEM INFORMATION",
                        "UPDATED INFORMATION"
                    };

                case "DELETE":
                    return new String[] {
                        "SELECT ITEM TO DELETE",
                        "ITEM INFORMATION",
                        "DELETE CONFIRMATION AREA"
                    };
            }
        }

        if (sectionTitle.equals("BUY & SELL")) {

            switch (actionTitle) {

                case "BUY":
                    return new String[] {
                        "SELECT PRODUCT",
                        "QUANTITY",
                        "PRICE",
                        "BUY DETAILS"
                    };

                case "SELL":
                    return new String[] {
                        "SELECT PRODUCT",
                        "QUANTITY",
                        "SELLING PRICE",
                        "SELL DETAILS"
                    };

                case "TRANSACTION HISTORY":
                    return new String[] {
                        "TRANSACTION HISTORY TABLE"
                    };
            }
        }

        if (sectionTitle.equals("COST CALCULATOR")) {

            switch (actionTitle) {

                case "ADD MATERIAL":
                    return new String[] {
                        "MATERIAL NAME",
                        "QUANTITY",
                        "UNIT COST",
                        "ADDED MATERIALS AREA"
                    };

                case "CALCULATE":
                    return new String[] {
                        "COST CALCULATION RESULTS",
                        "PRODUCT COST",
                        "PRODUCT YIELD",
                        "BREAK-EVEN POINT"
                    };

                case "CLEAR":
                    return new String[] {
                        "CALCULATOR RESET STATE",
                        "NO MATERIALS ADDED"
                    };
            }
        }

        if (sectionTitle.equals("MARKET TREND")) {

            switch (actionTitle) {

                case "VIEW TREND":
                    return new String[] {
                        "MARKET TREND CHART",
                        "CROP TREND INFORMATION"
                    };

                case "VIEW MARKET PRICES":
                    return new String[] {
                        "MARKET PRICES TABLE",
                        "CROP NAME",
                        "CURRENT MARKET PRICE"
                    };
            }
        }

        return new String[] {
            "CONTENT AREA"
        };
    }

    // Top 100 market trend panel
    private VBox createTop100Panel() {

        Label title = new Label("TOP 100 MARKET TREND");
        title.setStyle("-fx-font-size: 22px;");

        Button backButton = createBackButton();

        Label cropList = createWireframeBox(
            "TOP 100 CROPS LIST"
        );

        cropList.setPrefHeight(400);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
            backButton,
            title,
            cropList
        );

        return content;
    }

    // Back to dashboard
    private Button createBackButton() {

        Button backButton = new Button("← BACK TO DASHBOARD");

        backButton.setPrefHeight(40);

        backButton.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 13px;"
        );

        backButton.setOnAction(event ->
            root.setCenter(createDashboardHome())
        );

        return backButton;
    }

    // Back to section submenu
    private Button createBackToSectionButton(
        String sectionTitle
    ) {

        Button backButton = new Button(
            "← BACK TO " + sectionTitle
        );

        backButton.setPrefHeight(40);

        backButton.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 13px;"
        );

        backButton.setOnAction(event ->
            returnToSection(sectionTitle)
        );

        return backButton;
    }

    // Return to the selected section
    private void returnToSection(String sectionTitle) {

        switch (sectionTitle) {

            case "INVENTORY":
                root.setCenter(
                    createSectionMenu(
                        "INVENTORY",
                        "ADD CROP",
                        "ADD MATERIAL",
                        "EDIT / UPDATE",
                        "DELETE"
                    )
                );
                break;

            case "BUY & SELL":
                root.setCenter(
                    createSectionMenu(
                        "BUY & SELL",
                        "BUY",
                        "SELL",
                        "TRANSACTION HISTORY"
                    )
                );
                break;

            case "COST CALCULATOR":
                root.setCenter(
                    createSectionMenu(
                        "COST CALCULATOR",
                        "ADD MATERIAL",
                        "CALCULATE",
                        "CLEAR"
                    )
                );
                break;

            case "MARKET TREND":
                root.setCenter(
                    createSectionMenu(
                        "MARKET TREND",
                        "VIEW TREND",
                        "VIEW MARKET PRICES"
                    )
                );
                break;
        }
    }

    // Wraps a connected screen so tall forms can scroll instead of being clipped.
    private ScrollPane scrollable(VBox content) {

        ScrollPane pane = new ScrollPane(content);

        pane.setFitToWidth(true);
        pane.setStyle(
            "-fx-background-color: white;" +
            "-fx-background: white;"
        );

        return pane;
    }

    // Menu button
    private Button createMenuButton(
        String text,
        Runnable action
    ) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(65);

        button.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 15px;"
        );

        button.setOnAction(event -> action.run());

        return button;
    }

    // Wireframe rectangle
    private Label createWireframeBox(String text) {

        Label box = new Label(text);

        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setPrefHeight(250);

        box.setStyle(
            "-fx-border-color: black;" +
            "-fx-font-size: 17px;"
        );

        return box;
    }
}
