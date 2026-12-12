package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MembersView {

    private static final String BACKGROUND_STYLE =
        "-fx-background-color: linear-gradient(" +
        "to bottom right, #080F0C, #10251A, #07100C);";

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

                    imageFrame.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.35)));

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

        // MAIN LAYOUT
        VBox content = new VBox(
            22,
            heading,
            photoGrid
        );

        content.setPadding(new Insets(30, 38, 30, 38));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle(BACKGROUND_STYLE);

        Scene scene = new Scene(content, 1240, 900);

        popup.setScene(scene);
        popup.setResizable(false);
        popup.show();
    }

}
