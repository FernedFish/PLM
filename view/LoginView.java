
package view;
import backend.transaction.BuySellService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

public class LoginView {

    private final StackPane root;
    private final BuySellService service;

    public LoginView() {
        this(new BuySellService());
    }

    public LoginView(BuySellService service) {
        if (service == null) throw new IllegalArgumentException("Service is required.");
        this.service = service;
        root = new StackPane();

        root.setStyle(
            "-fx-background-color: linear-gradient(" +
            "to bottom right, #080F0C, #10251A, #07100C);"
        );

        StackPane geometricBackground = createGeometricBackground();

        BorderPane pageLayout = new BorderPane();
        pageLayout.setPadding(new Insets(25, 20, 25, 20));

        // Decorations on both edges
        pageLayout.setLeft(createEdgeDecoration("PLM • 2026", -90));
        pageLayout.setRight(createEdgeDecoration("SMART AGRICULTURE", 90));

        // Main content
        HBox mainContent = new HBox(45);
        mainContent.setAlignment(Pos.CENTER);

        VBox loginSection = createLoginSection();
        VBox brandingSection = createBrandingSection();

        mainContent.getChildren().addAll(
            loginSection,
            brandingSection
        );

        pageLayout.setCenter(mainContent);

        root.getChildren().addAll(
            geometricBackground,
            pageLayout
        );
    }

    public Parent getView() {
        return root;
    }

    private StackPane createGeometricBackground() {

        StackPane background = new StackPane();
        background.setMouseTransparent(true);

        Circle glow = new Circle(300);
        glow.setFill(Color.rgb(20, 150, 75, 0.12));
        glow.setEffect(new DropShadow(
            110, Color.rgb(20, 190, 90, 0.35)
        ));
        glow.setTranslateX(350);
        glow.setTranslateY(40);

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
        mainDiamond.setEffect(new DropShadow(
            35, Color.rgb(25, 190, 90, 0.45)
        ));
        mainDiamond.setTranslateX(330);
        mainDiamond.setTranslateY(-35);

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
        secondShape.setTranslateX(475);
        secondShape.setTranslateY(185);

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
        thirdShape.setTranslateX(180);
        thirdShape.setTranslateY(230);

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
        fourthShape.setTranslateX(570);
        fourthShape.setTranslateY(-190);

        Circle smallGlow = new Circle(120);
        smallGlow.setFill(Color.rgb(40, 180, 95, 0.12));
        smallGlow.setEffect(new DropShadow(
            70, Color.rgb(30, 200, 100, 0.5)
        ));
        smallGlow.setTranslateX(-400);
        smallGlow.setTranslateY(250);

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

    private VBox createEdgeDecoration(String text, double rotation) {

        Label edgeText = new Label(text);
        edgeText.setRotate(rotation);
        edgeText.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;" +
            "-fx-letter-spacing: 3px;"
        );

        Rectangle line = new Rectangle(1, 105);
        line.setFill(Color.rgb(75, 190, 115, 0.55));

        Circle dot = new Circle(4);
        dot.setFill(Color.web("#55C47D"));
        dot.setEffect(new DropShadow(
            12, Color.web("#25A85A")
        ));

        VBox decoration = new VBox(22);
        decoration.setAlignment(Pos.CENTER);
        decoration.setPrefWidth(45);
        decoration.setMinWidth(45);
        decoration.setMaxWidth(45);

        decoration.getChildren().addAll(
            dot,
            line,
            edgeText
        );

        return decoration;
    }

    private VBox createLoginSection() {

        Label heading = new Label("Welcome back.");
        heading.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 43px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F2F7F3;"
        );

        Label subtitle = new Label(
            "Sign in to continue managing your farm."
        );

        subtitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-text-fill: #A2B5A8;"
        );

        VBox headingBox = new VBox(12, heading, subtitle);

        VBox card = new VBox(18);
        card.setPadding(new Insets(38));
        card.setPrefWidth(460);
        card.setMinWidth(460);
        card.setMaxWidth(460);

        card.setStyle(
            "-fx-background-color: rgba(20, 35, 27, 0.90);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: rgba(110, 190, 135, 0.25);" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1;"
        );

        card.setEffect(new DropShadow(
            35, 0, 15, Color.rgb(0, 0, 0, 0.4)
        ));

        Label cardTitle = new Label("Sign In");
        cardTitle.setStyle(
            "-fx-font-size: 29px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F0F5F0;"
        );

        Label cardSubtitle = new Label(
            "Enter your credentials to access your account."
        );

        cardSubtitle.setWrapText(true);
        cardSubtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #91A79A;"
        );

        Label emailLabel = createFieldLabel("EMAIL ADDRESS");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email address");
        emailField.setPrefHeight(54);
        emailField.setMaxWidth(Double.MAX_VALUE);
        styleTextField(emailField);

        VBox emailGroup = new VBox(9, emailLabel, emailField);

        Label passwordLabel = createFieldLabel("PASSWORD");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(54);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        styleTextField(passwordField);

        VBox passwordGroup = new VBox(9, passwordLabel, passwordField);

        Hyperlink forgotPassword = new Hyperlink("Forgot password?");
        forgotPassword.setStyle(
            "-fx-text-fill: #71C68D;" +
            "-fx-font-size: 14px;" +
            "-fx-border-color: transparent;" +
            "-fx-padding: 0;"
        );

        forgotPassword.setOnAction(event ->
            showMessage(
                "Password Recovery",
                "Password recovery has not been connected yet."
            )
        );

        HBox forgotBox = new HBox(forgotPassword);
        forgotBox.setAlignment(Pos.CENTER_RIGHT);

        Button signInButton = new Button("SIGN IN");
        signInButton.setMaxWidth(Double.MAX_VALUE);
        signInButton.setPrefHeight(55);

        signInButton.setStyle(
            "-fx-background-color: #21834B;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        signInButton.setOnMouseEntered(event ->
            signInButton.setStyle(
                "-fx-background-color: #2CA45D;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            )
        );

        signInButton.setOnMouseExited(event ->
            signInButton.setStyle(
                "-fx-background-color: #21834B;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            )
        );

        signInButton.setOnAction(event -> openDashboard());

        Label signupText = new Label("Don't have an account?");
        signupText.setStyle(
            "-fx-text-fill: #91A79A;" +
            "-fx-font-size: 14px;"
        );

        Hyperlink signupLink = new Hyperlink("Sign up");
        signupLink.setStyle(
            "-fx-text-fill: #71C68D;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: transparent;" +
            "-fx-padding: 0;"
        );

        signupLink.setOnAction(event ->
            showMessage(
                "Sign Up",
                "The registration screen will be connected later."
            )
        );

        HBox signupBox = new HBox(7, signupText, signupLink);
        signupBox.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
            cardTitle,
            cardSubtitle,
            emailGroup,
            passwordGroup,
            forgotBox,
            signInButton,
            signupBox
        );

        VBox section = new VBox(26, headingBox, card);
        section.setAlignment(Pos.CENTER_LEFT);
        section.setPrefWidth(460);
        section.setMinWidth(460);
        section.setMaxWidth(460);

        return section;
    }

    private VBox createBrandingSection() {

        Label smallHeading = new Label("WELCOME TO");
        smallHeading.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #8BD9A5;" +
            "-fx-letter-spacing: 5px;"
        );

        Circle outerRing = new Circle(43);
        outerRing.setFill(Color.TRANSPARENT);
        outerRing.setStroke(Color.rgb(75, 190, 115, 0.45));
        outerRing.setStrokeWidth(1.5);

        Circle innerRing = new Circle(32);
        innerRing.setFill(Color.rgb(40, 140, 80, 0.12));
        innerRing.setStroke(Color.rgb(100, 220, 140, 0.35));
        innerRing.setStrokeWidth(1);

        Label brandSymbol = new Label("✦");
        brandSymbol.setStyle(
            "-fx-font-size: 45px;" +
            "-fx-text-fill: #55C47D;" +
            "-fx-effect: dropshadow(gaussian, #25A85A, 25, 0.5, 0, 0);"
        );

        StackPane symbolContainer = new StackPane(
            outerRing,
            innerRing,
            brandSymbol
        );

        symbolContainer.setMinHeight(90);

        Label brandName = new Label("PLM");
        brandName.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 100px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #F0F7F1;" +
            "-fx-effect: dropshadow(gaussian, rgba(40,190,100,0.35), 22, 0.4, 0, 0);"
        );

        Label fullName = new Label("PLANADONG MAGSASAKA");
        fullName.setAlignment(Pos.CENTER);
        fullName.setMaxWidth(Double.MAX_VALUE);
        fullName.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;" +
            "-fx-letter-spacing: 2px;"
        );

        Rectangle separator = new Rectangle(65, 3);
        separator.setFill(Color.web("#4BBE76"));

        Label tagline = new Label("Grow with\npurpose.");
        tagline.setAlignment(Pos.CENTER);
        tagline.setStyle(
            "-fx-font-family: 'Georgia';" +
            "-fx-font-size: 42px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #E7F0E9;" +
            "-fx-text-alignment: center;"
        );

        Label description = new Label(
            "Smarter planning. Better farming.\n" +
            "Stronger harvests."
        );

        description.setWrapText(true);
        description.setMaxWidth(400);
        description.setAlignment(Pos.CENTER);
        description.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-text-fill: #9FB5A5;" +
            "-fx-line-spacing: 7px;" +
            "-fx-text-alignment: center;"
        );

        Label footer = new Label("PLAN   •   TRACK   •   GROW");
        footer.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;" +
            "-fx-letter-spacing: 2px;"
        );

        VBox branding = new VBox(
            8,
            smallHeading,
            symbolContainer,
            brandName,
            fullName,
            separator,
            tagline,
            description,
            footer
        );

        branding.setAlignment(Pos.CENTER);
        branding.setPrefWidth(440);
        branding.setMaxWidth(440);
        branding.setMinWidth(400);

        return branding;
    }

    private Label createFieldLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #B5C9BA;" +
            "-fx-letter-spacing: 1.5px;"
        );

        return label;
    }

    private void styleTextField(TextField field) {

        field.setStyle(
            "-fx-background-color: #18271F;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #344D3C;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 0 15;" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #F0F5F0;" +
            "-fx-prompt-text-fill: #748B7B;"
        );
    }



    private void openDashboard() {

    DashboardView dashboard = new DashboardView(service);

    root.getScene().setRoot(dashboard.getView());
}




    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

