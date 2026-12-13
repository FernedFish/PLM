package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.geometry.Rectangle2D;

import java.io.File;
import java.util.Map;

public class MembersView {

    private static final String BACKGROUND_STYLE =
        "-fx-background-color: linear-gradient(" +
        "to bottom right, #080F0C, #10251A, #07100C);";

    private static final Map<String, String> MEMBER_BY_PHOTO = Map.of(
        "01-photo.png", "Glaiza Nicole Rico",
        "02-photo.png", "Nelson John Immanuel Larena",
        "03-photo.png", "Team Lead - Joshua Pabualan",
        "04-photo.png", "Ronzel Judiadan",
        "5-photo.jpg", "Rafael Victoriano"
    );

    public void showTeamPopup(Window owner) {

        Stage popup = new Stage();

        popup.initModality(Modality.APPLICATION_MODAL);

        if (owner != null) {
            popup.initOwner(owner);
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

        // TEAM MEMBERS
        Label members = new Label(
                    "GUI -------------------------- RONZEL JUDIADAN\n" +
                    "LOGIC/BACKEND ----------------- IMAN LARENA\n" +
                    "LOGIC/BACKEND ------------------ GLAIZA RICO\n" +
                    "LOGIC/BACKEND/GUI ------ JOSHUA PABUALAN\n" +
                    "LOGIC/BACKEND/GUI ----- RAFAEL VICTORIANO"
        );
        members.setMaxWidth(Double.MAX_VALUE);
        members.setAlignment(Pos.CENTER);
        members.setTextAlignment(TextAlignment.JUSTIFY);

        members.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #75C990;" +
            "-fx-text-alignment: justify;"
        );

        members.setWrapText(true);

        VBox heading = new VBox(12, title, members);
        heading.setAlignment(Pos.CENTER);
        heading.setMaxWidth(Double.MAX_VALUE);

        // PHOTO GRID
        TilePane photoGrid = new TilePane();
        photoGrid.setAlignment(Pos.CENTER);
        photoGrid.setTileAlignment(Pos.CENTER);
        photoGrid.setHgap(18);
        photoGrid.setVgap(18);
        photoGrid.setPrefColumns(3);
        photoGrid.setPrefTileWidth(358);
        photoGrid.setMinWidth(0);
        photoGrid.setPadding(new Insets(8));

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

            java.util.Arrays.sort(photos, (a, b) ->
                a.getName().compareToIgnoreCase(b.getName())
            );

            for (File photo : photos) {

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

                    imageFrame.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.35)));

                    Label memberName = new Label(
                        MEMBER_BY_PHOTO.getOrDefault(photo.getName().toLowerCase(), "PLM Team Member")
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
                    photoGrid.getChildren().add(photoCard);
                }
            }
        }

        // MAIN LAYOUT
        ScrollPane gallery = new ScrollPane(photoGrid);
        gallery.setFitToWidth(true);
        gallery.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        gallery.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox content = new VBox(
            22,
            heading,
            gallery
        );

        content.setPadding(new Insets(30, 38, 30, 38));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle(BACKGROUND_STYLE);
        VBox.setVgrow(gallery, javafx.scene.layout.Priority.ALWAYS);

        Screen screen = owner == null ? Screen.getPrimary() :
            Screen.getScreensForRectangle(owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight())
                .stream().findFirst().orElse(Screen.getPrimary());
        Rectangle2D bounds = screen.getVisualBounds();
        Scene scene = new Scene(content,
            Math.min(1240, bounds.getWidth() - 40),
            Math.min(900, bounds.getHeight() - 40));

        popup.setScene(scene);
        popup.setResizable(true);
        popup.show();
    }

}
