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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class DashboardView {

    private static final String LOGO_PATH = "assets/plm-logo-icon.png";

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
        shell.getStyleClass().add("dashboard-background");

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
        nameCard.getStyleClass().add("dashboard-card");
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
        logo.setOnAction(event -> new MembersView().showTeamPopup(
            root.getScene() == null ? null : root.getScene().getWindow()
        ));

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
        menu.getStyleClass().add("dashboard-card");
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
        button.getStyleClass().add("dashboard-menu-button");

        button.setOnMouseEntered(event -> {

            hoverAnimate(button, 6, 1.0);
        });

        button.setOnMouseExited(event -> {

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
        button.pseudoClassStateChanged(
            javafx.css.PseudoClass.getPseudoClass("dashboard-active"),
            button == activeMenuButton);
    }

    private void setActiveMenuButton(Button button) {
        activeMenuButton = button;
        menuButtons.forEach(this::applyMenuStyle);
    }

    // =====================================================
    // Dashboard home
    // =====================================================

    private VBox createDashboardHome() {
        return new InventoryOverviewView(AppContext.get().inventory(), this::entrance)
            .createPanel();
    }

    // =====================================================
    // Navigation
    // =====================================================

    private Parent createTrendDashboard() {
        VBox content = new TrendOverviewView(
            AppContext.get().trends(), AppContext.get().market(),
            this::showFullTrend, this::showMarketPrices).createPanel();
        return createFeaturePage(content, this::showDashboardHome, "← BACK TO DASHBOARD");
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
