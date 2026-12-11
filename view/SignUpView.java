package view;
import app.AppContext;
import java.io.File;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
public final class SignUpView {
    private final StackPane root;

    /**
     * Displays the sign-up menu, validates password, and returns to LogIn
     * **/
    public SignUpView() {
        TextField name = new TextField(); name.setPromptText("Your name");
        TextField email = new TextField(); email.setPromptText("Email address");
        PasswordField password = new PasswordField(); password.setPromptText("Password (at least 8 characters)");
        PasswordField confirm = new PasswordField(); confirm.setPromptText("Confirm password");
        Label status = new Label(); status.setWrapText(true); status.getStyleClass().add("plm-bad");
        Button create = new Button("CREATE ACCOUNT");
        Button back = new Button("BACK TO SIGN IN");
        Label brand = new Label("PLM  •  PLANADONG MAGSASAKA");
        brand.getStyleClass().add("plm-caption");
        Label title = new Label("Create your account"); title.getStyleClass().add("plm-heading");
        Rectangle accent = new Rectangle(54, 3);
        accent.setStyle("-fx-fill: #4BBE76;");
        Label note = new Label("Accounts on this computer share the same farm records.");
        note.setWrapText(true); note.getStyleClass().add("plm-hint");
        VBox card = new VBox(16,brand,title,accent,note,name,email,password,confirm,create,back,status);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(480);
        card.setMaxSize(480,Region.USE_PREF_SIZE); card.setPadding(new Insets(36));
        card.setStyle(
            "-fx-background-color: rgba(20, 35, 27, 0.96);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: rgba(110, 190, 135, 0.35);" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.48), 35, 0.2, 0, 12);"
        );
        root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #080F0C, #10251A, #07100C);");
        File logoFile = new File("assets/plm-logo.png");
        if (logoFile.isFile()) {
            ImageView watermark = new ImageView(new Image(logoFile.toURI().toString()));
            watermark.setFitWidth(760);
            watermark.setPreserveRatio(true);
            watermark.setSmooth(true);
            watermark.setOpacity(0.16);
            watermark.setMouseTransparent(true);
            StackPane.setAlignment(watermark, Pos.CENTER_RIGHT);
            StackPane.setMargin(watermark, new Insets(0, 55, 0, 0));
            root.getChildren().add(watermark);
        }
        StackPane.setAlignment(card, Pos.CENTER);
        StackPane.setMargin(card, new Insets(32));
        root.getChildren().add(card);
        for (Control control : new Control[]{name,email,password,confirm,create,back}) { control.setMinHeight(44); control.setMaxWidth(Double.MAX_VALUE); }
        create.getStyleClass().add("plm-button");
        back.getStyleClass().add("plm-back");
        create.setOnAction(event -> {
            try {
                if (!password.getText().equals(confirm.getText())) throw new IllegalArgumentException("Passwords do not match.");
                AppContext.get().auth().register(email.getText(),name.getText(),password.getText());
                password.clear(); confirm.clear(); create.setDisable(true);
                status.getStyleClass().remove("plm-bad");
                status.getStyleClass().add("plm-ok");
                status.setText("Account created. Select BACK TO SIGN IN to log in.");
            } catch (IllegalArgumentException | java.io.UncheckedIOException error) {
                status.setText(error instanceof java.io.UncheckedIOException ? "Could not save your account." : error.getMessage());
            }
        });
        back.setOnAction(event -> root.getScene().setRoot(new LoginView().getView()));
    }
    public Parent getView() { return root; }
}
