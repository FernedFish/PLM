package view;
import app.AppContext;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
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
        Label status = new Label(); status.setWrapText(true); status.setStyle("-fx-text-fill: #FFB4AB;");
        Button create = new Button("CREATE ACCOUNT");
        Button back = new Button("BACK TO SIGN IN");
        Label title = new Label("Create your account"); title.setStyle("-fx-text-fill: white; -fx-font-size: 28px;");
        Label note = new Label("Accounts on this computer share the same farm records.");
        note.setWrapText(true); note.setStyle("-fx-text-fill: #A2B5A8;");
        VBox card = new VBox(16,title,note,name,email,password,confirm,create,back,status);
        card.setMaxSize(460,Region.USE_PREF_SIZE); card.setPadding(new Insets(32));
        card.setStyle("-fx-background-color: #14231B; -fx-background-radius: 18;");
        root = new StackPane(card); root.setStyle("-fx-background-color: #080F0C;");
        for (Control control : new Control[]{name,email,password,confirm,create,back}) { control.setMinHeight(44); control.setMaxWidth(Double.MAX_VALUE); }
        create.setStyle("-fx-background-color: #21834B; -fx-text-fill: white;");
        create.setOnAction(event -> {
            try {
                if (!password.getText().equals(confirm.getText())) throw new IllegalArgumentException("Passwords do not match.");
                AppContext.get().auth().register(email.getText(),name.getText(),password.getText());
                password.clear(); confirm.clear(); create.setDisable(true);
                status.setStyle("-fx-text-fill: #75C990;"); status.setText("Account created. Select BACK TO SIGN IN to log in.");
            } catch (IllegalArgumentException | java.io.UncheckedIOException error) {
                status.setText(error instanceof java.io.UncheckedIOException ? "Could not save your account." : error.getMessage());
            }
        });
        back.setOnAction(event -> root.getScene().setRoot(new LoginView().getView()));
    }
    public Parent getView() { return root; }
}
