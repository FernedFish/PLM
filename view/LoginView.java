package view;

import javafx.scene.Parent;                 // Import the Parent class from JavaFX
import javafx.scene.layout.VBox;            // Import the VBox layout class from JavaFX
import javafx.scene.control.Label;          // Import the Label class from JavaFX
import javafx.scene.control.TextField;      // Import the TextField class from JavaFX
import javafx.scene.control.PasswordField;  // Import the PasswordField class from JavaFX

public class LoginView {

    public Parent getView() {
        VBox layout = new VBox();

        Label title = new Label("Welcome Back!");                         // creates a label with the text "Welcome Back!" to be displayed on the login view
        TextField usernameField = new TextField();                        // creates a text field for the user to enter their username
        usernameField.setPromptText("Enter your username");               // like du pras sa scan 
        PasswordField passwordField = new PasswordField();                // creates a password field for the user to enter their password
        passwordField.setPromptText("Enter your password");                // same lng here

        layout.getChildren().add(title);                                   // adds the title label to the layout
        layout.getChildren().add(usernameField);                            // adds the username text field to the layout
        layout.getChildren().add(passwordField);                            // adds the password field to the layout

        return layout;
    }
}