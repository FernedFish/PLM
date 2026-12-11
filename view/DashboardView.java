package view;

import app.AppContext;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.beans.property.ReadOnlyStringWrapper;
import backend.market.MarketPriceService.Quote;
import controller.TrendController.CropReport;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.Function;

public class DashboardView {

    private static final String LOGO_PATH = "assets/plm-logo-icon.png";

    private static final String BACKGROUND_STYLE =
        "-fx-background-color: linear-gradient(" +
        "to bottom right, #080F0C, #10251A, #07100C);";

    private static final String CARD_STYLE =
        "-fx-background-color: rgba(20, 35, 27, 0.82);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: rgba(110, 190, 135, 0.25);" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1;";

    private static final String CARD_HOVER_STYLE =
        "-fx-background-color: rgba(22, 40, 30, 0.88);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: rgba(110, 190, 135, 0.55);" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1;";

    private static final String MENU_BASE =
        "-fx-background-color: rgba(28, 52, 38, 0.70);" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: rgba(110, 190, 135, 0.28);" +
        "-fx-border-radius: 12;" +
        "-fx-text-fill: #DDEBDF;" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 0 0 0 24;" +
        "-fx-cursor: hand;";

    private static final String MENU_HOVER =
        "-fx-background-color: rgba(44, 164, 93, 0.30);" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #4BBE76;" +
        "-fx-border-radius: 12;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 0 0 0 24;" +
        "-fx-cursor: hand;";

    private static final String MENU_ACTIVE =
        "-fx-background-color: #21834B;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #4BBE76;" +
        "-fx-border-radius: 12;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 0 0 0 24;" +
        "-fx-cursor: hand;" +
        "-fx-effect: dropshadow(gaussian, rgba(40, 190, 100, 0.45), 18, 0.2, 0, 0);";

    private final StackPane shell;
    private final BorderPane root;

    // Animations
    private final List<Animation> backgroundAnimations = new ArrayList<>();
    private final List<Animation> pendingEntrance = new ArrayList<>();
    private boolean shown = false;

    // Menu state
    private final List<Button> menuButtons = new ArrayList<>();
    private Button activeMenuButton;

    public DashboardView() {

        root = new BorderPane();
        root.setPadding(new Insets(25, 30, 25, 30));
        root.setStyle("-fx-background-color: transparent;");

        root.setTop(createHeader());
        root.setLeft(createMainMenu());
        root.setCenter(createDashboardHome());

        BorderPane.setMargin(root.getLeft(), new Insets(25, 25, 0, 0));
        BorderPane.setMargin(root.getCenter(), new Insets(25, 0, 0, 0));

        shell = new StackPane(createGeometricBackground(), root);
        shell.setStyle(BACKGROUND_STYLE);

        shell.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null && !shown) {
                String theme = DashboardView.class.getResource("/assets/plm-dark.css") == null
                    ? new File("assets/plm-dark.css").toURI().toString()
                    : DashboardView.class.getResource("/assets/plm-dark.css").toExternalForm();
                if (!newScene.getStylesheets().contains(theme)) {
                    newScene.getStylesheets().add(theme);
                }
                shown = true;
                backgroundAnimations.forEach(Animation::play);
                pendingEntrance.forEach(Animation::play);
                pendingEntrance.clear();
            }
        });
    }

    public Parent getView() {
        return shell;
    }

    // =====================================================
    // Background
    // =====================================================

    private StackPane createGeometricBackground() {

        StackPane background = new StackPane();
        background.setMouseTransparent(true);

        Circle glow = new Circle(300);
        glow.setFill(Color.rgb(20, 150, 75, 0.12));
        glow.setEffect(new DropShadow(110, Color.rgb(20, 190, 90, 0.35)));
        glow.setTranslateX(620);
        glow.setTranslateY(-170);

        Polygon mainDiamond = new Polygon(
            0.0, -190.0,
            180.0, -70.0,
            150.0, 150.0,
            -30.0, 220.0,
            -180.0, 70.0
        );

        mainDiamond.setFill(Color.rgb(24, 115, 65, 0.32));
        mainDiamond.setStroke(Color.rgb(75, 210, 120, 0.55));
        mainDiamond.setStrokeWidth(1.5);
        mainDiamond.setRotate(18);
        mainDiamond.setEffect(new DropShadow(35, Color.rgb(25, 190, 90, 0.45)));
        mainDiamond.setTranslateX(560);
        mainDiamond.setTranslateY(190);

        Polygon secondShape = new Polygon(
            0.0, -145.0,
            145.0, 0.0,
            0.0, 145.0,
            -145.0, 0.0
        );

        secondShape.setFill(Color.rgb(35, 155, 85, 0.23));
        secondShape.setStroke(Color.rgb(90, 220, 140, 0.4));
        secondShape.setStrokeWidth(1.2);
        secondShape.setRotate(45);
        secondShape.setTranslateX(780);
        secondShape.setTranslateY(380);

        Polygon thirdShape = new Polygon(
            0.0, -100.0,
            115.0, 40.0,
            20.0, 145.0,
            -105.0, 45.0
        );

        thirdShape.setFill(Color.rgb(12, 80, 48, 0.5));
        thirdShape.setStroke(Color.rgb(60, 175, 105, 0.35));
        thirdShape.setStrokeWidth(1);
        thirdShape.setRotate(-25);
        thirdShape.setTranslateX(-130);
        thirdShape.setTranslateY(400);

        Polygon fourthShape = new Polygon(
            0.0, -85.0,
            100.0, 0.0,
            0.0, 85.0,
            -100.0, 0.0
        );

        fourthShape.setFill(Color.rgb(45, 190, 100, 0.16));
        fourthShape.setStroke(Color.rgb(100, 230, 150, 0.4));
        fourthShape.setStrokeWidth(1);
        fourthShape.setRotate(20);
        fourthShape.setTranslateX(300);
        fourthShape.setTranslateY(-340);

        Circle smallGlow = new Circle(120);
        smallGlow.setFill(Color.rgb(40, 180, 95, 0.12));
        smallGlow.setEffect(new DropShadow(70, Color.rgb(30, 200, 100, 0.5)));
        smallGlow.setTranslateX(-720);
        smallGlow.setTranslateY(300);

        for (Node shape : new Node[] {
            glow, mainDiamond, secondShape, thirdShape, fourthShape, smallGlow
        }) {
            shape.setCache(true);
            shape.setCacheHint(CacheHint.SPEED);
        }

        pulse(glow, 0.55, 5.0);
        pulse(smallGlow, 0.5, 6.5);
        drift(mainDiamond, -16, 8.0);
        drift(secondShape, 14, 9.0);
        drift(thirdShape, -12, 7.5);
        drift(fourthShape, 12, 10.0);

        background.getChildren().addAll(
            glow,
            mainDiamond,
            secondShape,
            thirdShape,
            fourthShape,
            smallGlow
        );

        return background;
    }

    private void pulse(Node node, double minOpacity, double seconds) {

        FadeTransition fade = new FadeTransition(Duration.seconds(seconds), node);
        fade.setFromValue(1.0);
        fade.setToValue(minOpacity);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);

        backgroundAnimations.add(fade);
    }

    private void drift(Node node, double byY, double seconds) {

        TranslateTransition move = new TranslateTransition(Duration.seconds(seconds), node);
        move.setByY(byY);
        move.setAutoReverse(true);
        move.setCycleCount(Animation.INDEFINITE);

        backgroundAnimations.add(move);
    }

    // =====================================================
    // Header
    // =====================================================

    private HBox createHeader() {

        Label welcome = new Label("WELCOME BACK");
        welcome.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;"
        );

        Label farmerName = new Label(AppContext.get().auth().currentName() == null ? "FARM RECORDS" : AppContext.get().auth().currentName());
        farmerName.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F2F7F3;"
        );

        VBox nameCard = new VBox(4, welcome, farmerName);
        nameCard.setAlignment(Pos.CENTER_LEFT);
        nameCard.setPadding(new Insets(0, 30, 0, 30));
        nameCard.setPrefHeight(84);
        nameCard.setMinHeight(84);
        nameCard.setMaxWidth(Double.MAX_VALUE);
        nameCard.setStyle(CARD_STYLE);
        nameCard.setEffect(cardShadow());

        HBox.setHgrow(nameCard, Priority.ALWAYS);

        Button logo = createLogoButton();

        HBox header = new HBox(20, nameCard, logo);
        header.setAlignment(Pos.CENTER_LEFT);

        entrance(nameCard, 0);
        entrance(logo, 100);

        return header;
    }

    // =====================================================
    // Logo button
    // =====================================================

    private Button createLogoButton() {

        Button logo = new Button();
        logo.setGraphic(createLogoGraphic());
        logo.setPrefSize(84, 84);
        logo.setMinSize(84, 84);
        logo.setMaxSize(84, 84);
        logo.setTooltip(new Tooltip("The people behind PLM"));

        String base =
            "-fx-background-color: rgba(20, 35, 27, 0.82);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: rgba(110, 190, 135, 0.35);" +
            "-fx-border-radius: 18;" +
            "-fx-padding: 8;" +
            "-fx-cursor: hand;";

        String hover =
            "-fx-background-color: rgba(30, 60, 42, 0.92);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #4BBE76;" +
            "-fx-border-radius: 18;" +
            "-fx-padding: 8;" +
            "-fx-cursor: hand;";

        logo.setStyle(base);
        logo.setEffect(cardShadow());

        logo.setOnMouseEntered(event -> {
            logo.setStyle(hover);
            logo.setEffect(new DropShadow(28, Color.rgb(40, 190, 100, 0.55)));
            hoverAnimate(logo, 0, 1.08);
        });

        logo.setOnMouseExited(event -> {
            logo.setStyle(base);
            logo.setEffect(cardShadow());
            hoverAnimate(logo, 0, 1.0);
        });

        // OPEN PHOTO GALLERY WHEN CLICKED
        logo.setOnAction(event -> showTeamPopup());

        return logo;
    }

    private Node createLogoGraphic() {

        File file = new File(LOGO_PATH);

        if (file.exists()) {

            Image image = new Image(file.toURI().toString(), 256, 256, true, true);

            if (!image.isError()) {

                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(62);
                imageView.setFitHeight(62);
                imageView.setPreserveRatio(true);

                return imageView;
            }
        }

        Circle outerRing = new Circle(28);
        outerRing.setFill(Color.TRANSPARENT);
        outerRing.setStroke(Color.rgb(75, 190, 115, 0.45));
        outerRing.setStrokeWidth(1.5);

        Circle innerRing = new Circle(21);
        innerRing.setFill(Color.rgb(40, 140, 80, 0.12));
        innerRing.setStroke(Color.rgb(100, 220, 140, 0.35));
        innerRing.setStrokeWidth(1);

        Label symbol = new Label("✦");
        symbol.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-text-fill: #55C47D;" +
            "-fx-effect: dropshadow(gaussian, #25A85A, 14, 0.5, 0, 0);"
        );

        return new StackPane(outerRing, innerRing, symbol);
    }

    // =====================================================
    // FULL-SCREEN TEAM PHOTO GALLERY
    // =====================================================

    private void showTeamPopup() {

        Stage popup = new Stage();

        popup.initModality(Modality.APPLICATION_MODAL);

        if (root.getScene() != null) {
            popup.initOwner(root.getScene().getWindow());
        }

        popup.setTitle("The People Behind PLM");

        // TITLE
        Label title = new Label("THE PEOPLE BEHIND PLM");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);

        title.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F2F7F3;"
        );

        // UPDATED MESSAGE
        Label subtitle = new Label(
            "These are the people behind the project."
        );
        subtitle.setMaxWidth(Double.MAX_VALUE);
        subtitle.setAlignment(Pos.CENTER);

        subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #A9C5B0;"
        );

        // TEAM MEMBERS
        Label members = new Label(
            "GUI -> RONZEL JUDIADAN    \n LOGIC/BACKEND -> IMAN LARENA \n   LOGIC/BACKEND -> GLAIZA RICO\n" +
            "LOGIC/BACKEND/GUI -> JOSHUA PABUALAN   \n LOGIC/BACKEND/GUI -> RAFAEL VICTORIANO"
        );
        members.setMaxWidth(Double.MAX_VALUE);
        members.setAlignment(Pos.CENTER);
        members.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        members.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;" +
            "-fx-text-alignment: center;"
        );

        members.setWrapText(true);

        // CLOSE BUTTON
        Button closeButton = new Button("✕ CLOSE");

        closeButton.setStyle(
            "-fx-background-color: #21834B;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 9;" +
            "-fx-padding: 10 18;" +
            "-fx-cursor: hand;"
        );

        closeButton.setOnAction(event -> popup.close());

        VBox heading = new VBox(12, title, subtitle, members, closeButton);
        heading.setAlignment(Pos.CENTER);
        heading.setMaxWidth(Double.MAX_VALUE);

        // PHOTO GRID
        VBox photoGrid = new VBox();
        photoGrid.setAlignment(Pos.CENTER);
        photoGrid.setMaxWidth(Double.MAX_VALUE);
        photoGrid.setPadding(new Insets(8));
        List<VBox> photoCards = new ArrayList<>();

        // PHOTO FOLDER
        File photoFolder = new File("assets/team-photos");

        File[] photos = photoFolder.listFiles(file -> {

            String name = file.getName().toLowerCase();

            return file.isFile() && (
                name.endsWith(".png") ||
                name.endsWith(".jpg") ||
                name.endsWith(".jpeg") ||
                name.endsWith(".gif") ||
                name.endsWith(".webp")
            );
        });

        // LOAD AND DISPLAY PHOTOS
        if (photos != null && photos.length > 0) {

            List<String> memberNames = List.of(
                "Glaiza Nicole Rico",
                "Nelson John Immanuel Larena",
                "Team Lead - Joshua Pabualan",
                "Ronzel Judiadan",
                "Rafael Victoriano"
            );

            java.util.Arrays.sort(photos, (a, b) ->
                a.getName().compareToIgnoreCase(b.getName())
            );

            for (int photoIndex = 0; photoIndex < photos.length; photoIndex++) {

                File photo = photos[photoIndex];

                Image image = new Image(
                    photo.toURI().toString(),
                    520,
                    360,
                    true,
                    true
                );

                if (!image.isError()) {

                    ImageView imageView = new ImageView(image);

                    imageView.setFitWidth(340);
                    imageView.setFitHeight(250);
                    imageView.setPreserveRatio(true);
                    imageView.setSmooth(true);

                    StackPane imageFrame = new StackPane(imageView);

                    imageFrame.setPrefSize(340, 250);

                    imageFrame.setStyle(
                        "-fx-background-color: rgba(20, 35, 27, 0.92);" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: rgba(110, 190, 135, 0.35);" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1.2;" +
                        "-fx-padding: 6;"
                    );

                    imageFrame.setEffect(cardShadow());

                    Label memberName = new Label(
                        photoIndex < memberNames.size()
                            ? memberNames.get(photoIndex)
                            : "PLM Team Member"
                    );
                    memberName.setWrapText(true);
                    memberName.setMaxWidth(340);
                    memberName.setAlignment(Pos.CENTER);
                    memberName.setStyle(
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #75C990;" +
                        "-fx-text-alignment: center;"
                    );

                    VBox photoCard = new VBox(10, imageFrame, memberName);
                    photoCard.setAlignment(Pos.CENTER);
                    photoCard.setPrefWidth(358);
                    photoCards.add(photoCard);
                }
            }
        }

        if (photoCards.size() == 5) {
            VBox left = new VBox(18, photoCards.get(0), photoCards.get(1));
            VBox right = new VBox(18, photoCards.get(3), photoCards.get(4));
            left.setAlignment(Pos.CENTER);
            right.setAlignment(Pos.CENTER);

            HBox lineup = new HBox(18, left, photoCards.get(2), right);
            lineup.setAlignment(Pos.CENTER);
            photoGrid.getChildren().add(lineup);
        } else if (!photoCards.isEmpty()) {
            TilePane fallbackGrid = new TilePane();
            fallbackGrid.setHgap(18);
            fallbackGrid.setVgap(18);
            fallbackGrid.setPrefColumns(3);
            fallbackGrid.setTileAlignment(Pos.CENTER);
            fallbackGrid.setAlignment(Pos.CENTER);
            fallbackGrid.getChildren().addAll(photoCards);
            photoGrid.getChildren().add(fallbackGrid);
        }

        // EMPTY FOLDER MESSAGE
        if (photoGrid.getChildren().isEmpty()) {

            Label emptyMessage = new Label(
                "No team photos yet!\n\n" +
                "Add your pictures to:\n" +
                "assets/team-photos/\n\n" +
                "Supported formats: JPG, JPEG, PNG, GIF, WEBP"
            );

            emptyMessage.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-text-fill: #A9C5B0;" +
                "-fx-text-alignment: center;" +
                "-fx-line-spacing: 7px;"
            );

            StackPane emptyState = new StackPane(emptyMessage);

            emptyState.setMinHeight(320);
            emptyState.setMaxWidth(Double.MAX_VALUE);

            emptyState.setStyle(
                "-fx-background-color: rgba(20, 35, 27, 0.75);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: rgba(110, 190, 135, 0.35);" +
                "-fx-border-radius: 16;" +
                "-fx-border-width: 1;"
            );

            photoGrid.getChildren().add(emptyState);
        }

        // SCROLLABLE GALLERY
        ScrollPane galleryScroll = new ScrollPane(photoGrid);

        galleryScroll.setFitToWidth(true);
        galleryScroll.viewportBoundsProperty().addListener((observable, oldBounds, newBounds) ->
            photoGrid.setPrefWidth(newBounds.getWidth())
        );

        galleryScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        galleryScroll.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );

        VBox.setVgrow(galleryScroll, Priority.ALWAYS);

        // MAIN LAYOUT
        VBox content = new VBox(
            22,
            heading,
            galleryScroll
        );

        content.setPadding(new Insets(30, 38, 30, 38));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle(BACKGROUND_STYLE);

        Scene scene = new Scene(content, 1200, 800);

        popup.setScene(scene);
        popup.setMinWidth(800);
        popup.setMinHeight(600);

        // OPEN FULL SCREEN
        popup.setFullScreen(true);
        popup.show();
    }

    // =====================================================
    // Main menu
    // =====================================================

    private VBox createMainMenu() {

        Label title = new Label("MAIN MENU");

        title.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F0F5F0;"
        );

        Rectangle accent = new Rectangle(45, 3);
        accent.setFill(Color.web("#4BBE76"));

        VBox titleBox = new VBox(10, title, accent);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 10, 0));

        Button inventoryButton = createMenuButton(
            "INVENTORY",
            () -> createFeatureSection("INVENTORY",
                    List.of("ADD CROP", "ADD MATERIAL", "RECORD HARVEST", "USE MATERIAL", "EDIT / UPDATE PRICE", "DELETE"),
                    action -> new InventoryView(AppContext.get().inventory()).createPanel(action)),
            220
        );

        Button buySellButton = createMenuButton(
            "BUY & SELL",
            this::createBuySellSection,
            290
        );

        Button calculatorButton = createMenuButton(
            "COST CALCULATOR",
            () -> createFeaturePage(
                new CalculatorView(AppContext.get().calculator()).createPanel("CALCULATE"),
                this::showDashboardHome,
                "← BACK TO DASHBOARD"
            ),
            360
        );

        Button marketTrendButton = createMenuButton(
            "CROP TRENDS",
            this::createTrendDashboard,
            430
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button backToLoginButton = createBackToLoginButton();

        Label footer = new Label("PLAN   •   TRACK   •   GROW");

        footer.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;"
        );

        VBox menu = new VBox(14);

        menu.setPadding(new Insets(28, 22, 22, 22));
        menu.setPrefWidth(270);
        menu.setMinWidth(270);
        menu.setMaxWidth(270);
        menu.setAlignment(Pos.TOP_CENTER);
        menu.setStyle(CARD_STYLE);
        menu.setEffect(cardShadow());

        menu.getChildren().addAll(
            titleBox,
            inventoryButton,
            buySellButton,
            calculatorButton,
            marketTrendButton,
            spacer,
            backToLoginButton,
            footer
        );

        entrance(menu, 120);

        return menu;
    }

    private Button createMenuButton(
        String text,
        Supplier<Parent> pageFactory,
        int delayMillis
    ) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(62);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(MENU_BASE);

        button.setOnMouseEntered(event -> {

            if (button != activeMenuButton) {
                button.setStyle(MENU_HOVER);
            }

            hoverAnimate(button, 6, 1.0);
        });

        button.setOnMouseExited(event -> {

            applyMenuStyle(button);
            hoverAnimate(button, 0, 1.0);
        });

        button.setOnAction(event -> {

            setActiveMenuButton(button);
            showPage(pageFactory.get());
        });

        menuButtons.add(button);
        entrance(button, delayMillis);

        return button;
    }

    private Button createBackToLoginButton() {

        Button button = new Button("← BACK TO LOGIN");

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(50);

        String base =
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: rgba(110, 190, 135, 0.35);" +
            "-fx-border-radius: 12;" +
            "-fx-text-fill: #8FCFA3;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;";

        String hover =
            "-fx-background-color: rgba(255, 255, 255, 0.07);" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #4BBE76;" +
            "-fx-border-radius: 12;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;";

        button.setStyle(base);

        button.setOnMouseEntered(event -> button.setStyle(hover));
        button.setOnMouseExited(event -> button.setStyle(base));
        button.setOnAction(event -> goBackToLogin());

        return button;
    }

    private void applyMenuStyle(Button button) {
        button.setStyle(button == activeMenuButton ? MENU_ACTIVE : MENU_BASE);
    }

    private void setActiveMenuButton(Button button) {
        activeMenuButton = button;
        menuButtons.forEach(this::applyMenuStyle);
    }

    // =====================================================
    // Dashboard home
    // =====================================================

    private VBox createDashboardHome() {

        Label title = new Label("INVENTORY OVERVIEW");

        title.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 36px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F2F7F3;" +
            "-fx-effect: dropshadow(gaussian, rgba(40, 190, 100, 0.35), 18, 0.35, 0, 0);"
        );

        Label subtitle = new Label(
            "Your crops and farm materials at a glance."
        );

        subtitle.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-text-fill: #A2B5A8;"
        );

        Rectangle accent = new Rectangle(65, 3);
        accent.setFill(Color.web("#4BBE76"));

        VBox heading = new VBox(8, title, subtitle, accent);
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox cropInventory = createTableCard(
            "CROP INVENTORY TABLE", AppContext.get().inventory().crops(),
            "Crop", "Starting Quantity", "Current Quantity", "Unit"
        );

        VBox materialInventory = createTableCard(
            "FARM MATERIALS TABLE", AppContext.get().inventory().materials(),
            "Material", "Quantity", "Unit", "Cost"
        );

        VBox.setVgrow(cropInventory, Priority.ALWAYS);
        VBox.setVgrow(materialInventory, Priority.ALWAYS);

        VBox content = new VBox(22);

        content.setPadding(new Insets(0, 0, 0, 0));
        content.setAlignment(Pos.TOP_LEFT);

        content.getChildren().addAll(
            heading,
            cropInventory,
            materialInventory
        );

        entrance(heading, 160);
        entrance(cropInventory, 260);
        entrance(materialInventory, 360);

        return content;
    }

    // Live inventory table inside the original dashboard card.
    private VBox createTableCard(String titleText, List<controller.InventoryController.ItemRow> rows, String... columns) {

        Circle dot = new Circle(4);
        dot.setFill(Color.web("#55C47D"));
        dot.setEffect(new DropShadow(12, Color.web("#25A85A")));

        Label title = new Label(titleText);

        title.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F0F5F0;"
        );

        HBox titleRow = new HBox(10, dot, title);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        javafx.scene.control.TableView<controller.InventoryController.ItemRow> body = new javafx.scene.control.TableView<>();
        body.setPlaceholder(new Label("No items yet. Add them through Inventory."));
        body.setColumnResizePolicy(javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        body.setPrefHeight(210);
        boolean crops = titleText.startsWith("CROP");
        List<java.util.function.Function<controller.InventoryController.ItemRow,String>> values = crops
                ? List.of(row -> row.name(), row -> Integer.toString(row.startingQuantity()), row -> Integer.toString(row.quantity()), row -> row.unit())
                : List.of(row -> row.name(), row -> Integer.toString(row.quantity()), row -> row.unit(), row -> String.format("₱%.2f",row.price()));
        for (int i = 0; i < columns.length; i++) {
            var value = values.get(i);
            javafx.scene.control.TableColumn<controller.InventoryController.ItemRow,String> column = new javafx.scene.control.TableColumn<>(columns[i]);
            column.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(value.apply(cell.getValue())));
            body.getColumns().add(column);
        }
        body.getItems().setAll(rows);
        body.setStyle("-fx-base: #14231B; -fx-control-inner-background: #14231B; -fx-text-background-color: #F0F5F0; -fx-accent: #21834B;");
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox card = new VBox(16, titleRow, body);
        card.setPadding(new Insets(24));
        card.setMinHeight(170);
        card.setStyle(CARD_STYLE);
        card.setEffect(cardShadow());

        card.setOnMouseEntered(event -> card.setStyle(CARD_HOVER_STYLE));
        card.setOnMouseExited(event -> card.setStyle(CARD_STYLE));

        return card;
    }

    // =====================================================
    // Navigation
    // =====================================================

    private Parent createTrendDashboard() {
        Label title = new Label("CROP TRENDS & MARKET PRICES");
        title.getStyleClass().add("plm-heading");
        Label subtitle = new Label("A quick look at sales performance and recent market observations.");
        subtitle.getStyleClass().add("plm-hint");

        VBox trendPreview = createTrendPreview();
        VBox marketPreview = createMarketPreview();
        HBox previews = new HBox(20, trendPreview, marketPreview);
        HBox.setHgrow(trendPreview, Priority.ALWAYS);
        HBox.setHgrow(marketPreview, Priority.ALWAYS);
        trendPreview.setMaxWidth(Double.MAX_VALUE);
        marketPreview.setMaxWidth(Double.MAX_VALUE);

        VBox content = new VBox(18, title, subtitle, previews);
        content.setPadding(new Insets(24));
        content.getStyleClass().add("plm-card");
        VBox.setVgrow(previews, Priority.ALWAYS);
        return createFeaturePage(content, this::showDashboardHome, "← BACK TO DASHBOARD");
    }

    private VBox createTrendPreview() {
        Label title = new Label("SALES TREND");
        title.getStyleClass().add("plm-caption");
        Label chartTitle = new Label("TOP CROPS BY UNITS SOLD");
        chartTitle.getStyleClass().add("plm-hint");
        BarChart<String, Number> chart = new BarChart<>(new CategoryAxis(), new NumberAxis());
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(220);
        chart.setMinHeight(180);
        chart.setTitle(null);

        List<CropReport> reports = AppContext.get().trends().reports(null);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        reports.stream()
            .sorted((a, b) -> Integer.compare(b.sold(), a.sold()))
            .limit(5)
            .forEach(report -> series.getData().add(
                new XYChart.Data<>(report.name(), report.sold())));
        chart.getData().setAll(series);

        TableView<CropReport> table = new TableView<>();
        table.setPlaceholder(new Label("Record crop sales to see the trend."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(170);
        table.setMinHeight(130);
        table.getColumns().add(previewColumn("Crop", CropReport::name));
        table.getColumns().add(previewColumn("Sold", r -> Integer.toString(r.sold())));
        table.getColumns().add(previewColumn("Sold share", r -> String.format("%.1f%%", r.ratio())));
        table.getItems().setAll(reports.stream().limit(5).toList());

        Button fullTrend = new Button("VIEW FULL TREND →");
        fullTrend.getStyleClass().add("plm-button");
        HBox action = new HBox(fullTrend);
        action.setAlignment(Pos.CENTER_RIGHT);
        fullTrend.setOnAction(event -> showFullTrend());

        VBox card = new VBox(12, title, chartTitle, chart, table, action);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("plm-inset");
        VBox.setVgrow(chart, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private VBox createMarketPreview() {
        Label title = new Label("LATEST 10 MARKET PRICE OBSERVATIONS");
        title.getStyleClass().add("plm-caption");
        TableView<Quote> table = new TableView<>();
        table.setPlaceholder(new Label("No market observations yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(330);
        table.getColumns().add(previewColumn("Crop", Quote::crop));
        table.getColumns().add(previewColumn("Price", q -> String.format("₱%.2f / %s", q.price(), q.unit())));
        table.getColumns().add(previewColumn("Date", q -> q.date().toString()));
        table.getItems().setAll(AppContext.get().market().all().stream().limit(10).toList());

        Button record = new Button("＋ RECORD OBSERVATION");
        record.getStyleClass().add("plm-button");
        record.setOnAction(event -> showMarketPrices());

        HBox footer = new HBox(record);
        footer.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(14, title, table, footer);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("plm-inset");
        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private <T> TableColumn<T, String> previewColumn(String title,
            Function<T, String> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    private void showFullTrend() {
        VBox trend = new TrendView(AppContext.get().trends()).createPanel("VIEW TREND");
        Parent page = createFeaturePage(trend,
            () -> showPage(createTrendDashboard()), "← BACK TO OVERVIEW");
        showPage(page);
    }

    private void showMarketPrices() {
        VBox market = new MarketPriceView(AppContext.get().market()).createPanel();
        showPage(createFeaturePage(market,
            () -> showPage(createTrendDashboard()), "← BACK TO OVERVIEW"));
    }

    private Parent createBuySellSection() {
        return createFeatureSection("BUY & SELL",
            List.of("BUY", "SELL", "TRANSACTION HISTORY"),
            action -> new BuySellView(AppContext.get().buySell(),
                this::showCalculatorForCrop).createPanel(action));
    }

    private void showCalculatorForCrop(String cropName) {
        setActiveMenuButton(null);
        VBox calculator = new CalculatorView(AppContext.get().calculator())
            .createPanel("CALCULATE", cropName);
        showPage(createFeaturePage(calculator,
            () -> showPage(createBuySellSection()), "← BACK TO BUY & SELL"));
    }

    private Parent createFeatureSection(
        String titleText,
        List<String> actions,
        Function<String, VBox> panelFactory
    ) {

        Label title = new Label(titleText);
        title.getStyleClass().add("plm-heading");

        VBox menu = new VBox(16, title);
        menu.setPadding(new Insets(20));
        menu.getStyleClass().add("plm-card");
        menu.setEffect(cardShadow());

        for (String action : actions) {

            Button button = new Button(action);

            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(48);

            button.getStyleClass().add("plm-button");

            button.setOnAction(event ->
                showPage(
                    createFeaturePage(
                        panelFactory.apply(action),
                        () -> showPage(
                            createFeatureSection(titleText, actions, panelFactory)
                        ),
                        "← BACK TO " + titleText
                    )
                )
            );

            menu.getChildren().add(button);
        }

        return createFeaturePage(
            menu,
            this::showDashboardHome,
            "← BACK TO DASHBOARD"
        );
    }

    private Parent createFeaturePage(
        VBox panel,
        Runnable onBack,
        String backText
    ) {

        Button back = new Button(backText);

        back.setPrefHeight(40);
        back.getStyleClass().add("plm-back");
        back.setOnAction(event -> onBack.run());

        panel.getChildren().add(0, back);

        ScrollPane scroll = new ScrollPane(panel);

        scroll.setFitToWidth(true);

        scroll.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;"
        );

        return scroll;
    }

    private void showDashboardHome() {

        setActiveMenuButton(null);

        Node home = createDashboardHome();

        root.setCenter(home);

        BorderPane.setMargin(home, new Insets(25, 0, 0, 0));
    }

    private void showPage(Parent page) {

        StackPane pageCard = pageCard(page);

        root.setCenter(pageCard);

        BorderPane.setMargin(pageCard, new Insets(25, 0, 0, 0));

        FadeTransition fade = new FadeTransition(
            Duration.millis(300),
            pageCard
        );

        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private StackPane pageCard(Parent page) {
        StackPane pageCard = new StackPane(page);
        pageCard.setStyle(
            "-fx-background-color: rgba(8, 15, 12, 0.58);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: rgba(110, 190, 135, 0.25);" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1;"
        );

        Rectangle clip = new Rectangle();
        clip.setArcWidth(36);
        clip.setArcHeight(36);
        clip.widthProperty().bind(pageCard.widthProperty());
        clip.heightProperty().bind(pageCard.heightProperty());
        pageCard.setClip(clip);
        return pageCard;
    }

    private void goBackToLogin() {

        backgroundAnimations.forEach(Animation::stop);
        AppContext.get().auth().logout();
        root.getScene().setRoot(new LoginView().getView());
    }

    // =====================================================
    // Helpers
    // =====================================================

    private DropShadow cardShadow() {
        return new DropShadow(35, 0, 15, Color.rgb(0, 0, 0, 0.4));
    }

    private void entrance(Node node, int delayMillis) {

        node.setOpacity(0);
        node.setTranslateY(20);

        FadeTransition fade = new FadeTransition(
            Duration.millis(500),
            node
        );

        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(
            Duration.millis(500),
            node
        );

        slide.setToY(0);

        ParallelTransition entrance = new ParallelTransition(fade, slide);

        entrance.setDelay(Duration.millis(delayMillis));

        if (shown) {
            entrance.play();
        } else {
            pendingEntrance.add(entrance);
        }
    }

    private void hoverAnimate(Node node, double toX, double toScale) {

        Object previous = node.getProperties().get("hoverAnimation");

        if (previous instanceof Animation) {
            ((Animation) previous).stop();
        }

        TranslateTransition move = new TranslateTransition(
            Duration.millis(150),
            node
        );

        move.setToX(toX);

        ScaleTransition scale = new ScaleTransition(
            Duration.millis(150),
            node
        );

        scale.setToX(toScale);
        scale.setToY(toScale);

        ParallelTransition both = new ParallelTransition(move, scale);

        node.getProperties().put("hoverAnimation", both);

        both.play();
    }
}
