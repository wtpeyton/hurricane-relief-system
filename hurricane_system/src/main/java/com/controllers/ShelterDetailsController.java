package com.controllers;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.model.Shelter;
import com.model.ReliefResource;
import java.io.IOException;
import com.location.MapTools;
import com.model.HurricaneReliefSystem;
import com.model.User;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * 
 * ShelterDetailsController manages the display of detailed information about a selected shelter, including its name, address, available space, pet policy, medical aid, accessibility, supplies, and driving directions from the user's location.
 */
public class ShelterDetailsController {
    @FXML
    private Label shelterNameLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label spaceAvailableLabel;
    @FXML
    private Label petsAllowedLabel;
    @FXML
    private Label medicalAidLabel;
    @FXML
    private Label accessibilityLabel;
    @FXML
    private Label suppliesLabel;
    
    @FXML
    private VBox directionsContainer;
    
    @FXML
    private SubpageHeaderController subpageHeaderController;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Shelter Details");
    }

    /**
     * Displays the information for the selected shelter.
     * @param shelter the selected shelter
     */
    public void setShelter(Shelter shelter) {
        shelterNameLabel.setText(shelter.getName());
        addressLabel.setText(String.valueOf(shelter.getLocation()));

        spaceAvailableLabel.setText("Space Available: " +
                shelter.getAvailableSpaces());

        petsAllowedLabel.setText("Pets Allowed: " +
                (shelter.isPetAcceptance() ? "Yes" : "No"));

        medicalAidLabel.setText("Medical Aid: " +
                formatText(shelter.getMedicalService().toString()));

        accessibilityLabel.setText("Accessibility: " +
                formatText(shelter.getAccessibility().toString()));

        String supplies = "Supplies:";

        if (shelter.getSupplies().isEmpty()) {
            supplies += " None available";
        } else {
            for (ReliefResource resource : shelter.getSupplies()) {
                supplies += "\n• " + resource.getType()
                        + " (" + resource.getQuantity() + ")";
            }
        }

        suppliesLabel.setText(supplies);
        loadDirections(shelter);
    }

    /**
     * Loads driving directions from the current user to the shelter.
     * @param shelter the destination shelter
     */
    private void loadDirections(Shelter shelter) {
        directionsContainer.getChildren().clear();

        User user = HurricaneReliefSystem.getInstance().getCurrentUser();

        if (user == null || user.getLocation() == null
                || shelter.getLocation() == null) {
            showDirectionsMessage("Location unavailable.");
            return;
        }

        showDirectionsMessage("Loading directions...");

        Task<String[]> task = new Task<String[]>() {
            @Override
            protected String[] call() throws IOException, InterruptedException {
                return MapTools.getInstance().getDrivingDirections(
                        user.getLocation(), shelter.getLocation());
            }
        };

        task.setOnSucceeded(event -> {
            displayDirections(task.getValue());
        });

        task.setOnFailed(event -> {
            showDirectionsMessage("Unable to load directions.");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Displays each driving instruction in order.
     * @param directions the driving instructions
     */
    private void displayDirections(String[] directions) {
        directionsContainer.getChildren().clear();

        if (directions == null || directions.length == 0) {
            showDirectionsMessage("No directions available.");
            return;
        }

        for (int i = 0; i < directions.length; i++) {
            Label number = new Label((i + 1) + ".");
            number.getStyleClass().add("direction-number");
            number.setMinWidth(24);
            number.setPrefWidth(24);
            number.setMaxWidth(24);

            Label instruction = new Label(directions[i]);
            instruction.getStyleClass().add("direction-text");
            instruction.setWrapText(true);
            instruction.setMinWidth(0);
            instruction.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(instruction, Priority.ALWAYS);

            HBox step = new HBox(8);
            step.setAlignment(Pos.TOP_LEFT);
            step.setMaxWidth(Double.MAX_VALUE);

            // Display a location icon for the arrival instruction
            if (directions[i].startsWith("Arrive")) {
                ImageView locationIcon = new ImageView(new Image(
                        getClass().getResourceAsStream(
                                "/images/shelter/location.png")));
                locationIcon.setFitWidth(13);
                locationIcon.setFitHeight(13);
                locationIcon.setPreserveRatio(true);

                HBox marker = new HBox(locationIcon);
                marker.setMinWidth(24);
                marker.setPrefWidth(24);
                marker.setMaxWidth(24);

                step.getChildren().addAll(marker, instruction);
            } else {
                step.getChildren().addAll(number, instruction);
            }

            directionsContainer.getChildren().add(step);
        }
    }

    /**
     * Displays a message when directions are loading or unavailable.
     * @param message the message to display
     */
    private void showDirectionsMessage(String message) {
        directionsContainer.getChildren().clear();

        Label label = new Label(message);
        label.getStyleClass().add("direction-text");
        label.setWrapText(true);

        directionsContainer.getChildren().add(label);
    }

    /**
     * Formats enum values for display.
     * @param text the text to format
     * @return the formatted text
     */
    private String formatText(String text) {
        text = text.replace("_", " ").toLowerCase();

        return text.substring(0, 1).toUpperCase()
                + text.substring(1);
    }
}
