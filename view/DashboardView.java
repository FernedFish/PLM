
package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
            () -> root.setCenter(createInventoryPanel())
        );

        Button buySellButton = createMenuButton(
            "BUY AND SELL",
            () -> root.setCenter(createBuySellPanel())
        );

        Button calculatorButton = createMenuButton(
            "CALCULATOR",
            () -> root.setCenter(createCalculatorPanel())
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
            calculatorButton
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

    // Inventory panel
    private VBox createInventoryPanel() {

        return createPlaceholderPanel(
            "INVENTORY",
            "Manage and monitor your farm inventory.",
            "INVENTORY CONTENT AREA"
        );
    }

    // Buy and Sell panel
    private VBox createBuySellPanel() {

        Label title = new Label("BUY AND SELL");
        title.setStyle("-fx-font-size: 22px;");

        Button backButton = createBackButton();

        Label buyBox = createWireframeBox("BUY PRODUCTS");
        Label sellBox = createWireframeBox("SELL PRODUCTS");

        HBox sections = new HBox(20);
        sections.getChildren().addAll(
            buyBox,
            sellBox
        );

        HBox.setHgrow(buyBox, Priority.ALWAYS);
        HBox.setHgrow(sellBox, Priority.ALWAYS);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
            backButton,
            title,
            sections
        );

        return content;
    }

    // Calculator panel
    private VBox createCalculatorPanel() {

        return createPlaceholderPanel(
            "CALCULATOR",
            "Calculate your farming costs and product yield.",
            "CALCULATOR INPUTS AND RESULTS"
        );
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

    // General placeholder panel
    private VBox createPlaceholderPanel(
        String titleText,
        String descriptionText,
        String placeholderText
    ) {

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 22px;");

        Label description = new Label(descriptionText);
        description.setStyle("-fx-font-size: 14px;");

        Button backButton = createBackButton();

        Label placeholder = createWireframeBox(
            placeholderText
        );

        placeholder.setPrefHeight(350);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
            backButton,
            title,
            description,
            placeholder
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
