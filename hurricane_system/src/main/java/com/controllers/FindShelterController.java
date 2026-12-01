package com.controllers;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.model.*;
import com.relief.App;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class FindShelterController {
    @FXML
    private SubpageHeaderController subpageHeaderController;

    @FXML
    private TextField searchField;

    @FXML
    private VBox sheltersContainer;

    @FXML 
    private VBox singleShelter;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Find Shelter");

        for (Shelter shelter : HurricaneReliefSystem.getInstance().findNearbyShelters()) {

            VBox item = new VBox(5);
            item.getStyleClass().add("shelter-card");

            // Shelter name
            Label name = new Label(shelter.getName());
            name.getStyleClass().add("shelter-card-title");
            name.setWrapText(true);

            // Shelter address
            Label address = new Label(String.valueOf(shelter.getLocation()));
            address.getStyleClass().add("shelter-card-text");
            address.setWrapText(true);
            addIcon(address, "location.png");

            // Available spaces
            Label spaces = new Label("Space Available: " + shelter.getAvailableSpaces());
            spaces.getStyleClass().add("shelter-card-text");
            addIcon(spaces, "users.png");

            // Medical services
            String medicalService = shelter.getMedicalService().toString();

            medicalService = medicalService.replace("_", " ").toLowerCase();
            medicalService = medicalService.substring(0, 1).toUpperCase()
                    + medicalService.substring(1);

            Label medical = new Label("Medical Aid: " + medicalService);
            medical.getStyleClass().add("shelter-card-text");
            medical.setWrapText(true);
            addIcon(medical, "heart.png");

            // Pet acceptance
            Label pets = new Label("Pets Allowed: " +
                    (shelter.isPetAcceptance() ? "Yes" : "No"));
            pets.getStyleClass().add("shelter-card-text");
            addIcon(pets, "paw.png");

            // Shelter information
            VBox information = new VBox(5);
            information.getChildren().addAll(name, address, spaces, medical, pets);
            HBox.setHgrow(information, Priority.ALWAYS);

            // Arrow to shelter details
            Label arrow = new Label("›");
            arrow.getStyleClass().add("shelter-card-arrow");

            HBox details = new HBox(5);
            details.setAlignment(Pos.CENTER_LEFT);
            details.getChildren().addAll(information, arrow);

            item.getChildren().addAll(details);

            // Opens the selected shelter's details
            item.setOnMouseClicked(event -> {
                try {
                    App.showShelterDetails(shelter);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            sheltersContainer.getChildren().add(item);
        }
    }

    /**
     * Adds an icon to a shelter information label.
     * @param label the label to add the icon to
     * @param fileName the name of the image file
     */
    private void addIcon(Label label, String fileName) {
        Image image = new Image(getClass().getResourceAsStream(
                "/images/shelter/" + fileName));

        ImageView icon = new ImageView(image);
        icon.setFitWidth(14);
        icon.setFitHeight(14);
        icon.setPreserveRatio(true);

        label.setGraphic(icon);
        label.setGraphicTextGap(6);
    }

    /**
     * Switches to the shelter map view.
     * @throws IOException if the screen cannot be loaded
     */
    @FXML
    private void showMapView() throws IOException {
        App.replaceWithShelterMap();
    }
}
