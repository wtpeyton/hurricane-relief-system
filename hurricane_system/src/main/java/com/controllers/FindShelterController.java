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
import javafx.scene.layout.Region;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import com.location.Address;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;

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
    private ToggleButton petsFilter;

    @FXML
    private ToggleButton medicalFilter;

    @FXML
    private ToggleButton accessibilityFilter;

    @FXML
    private Button sortDirectionButton;

    private ArrayList<Shelter> nearbyShelters;
    private boolean ascending = false;

    /**
     * Initializes the shelter list in order of proximity.
     */
    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Find Shelter");

        nearbyShelters = HurricaneReliefSystem.getInstance().findNearbyShelters();

        displayShelters(nearbyShelters);
    }

    /**
     * Displays the shelters in the given order.
     * @param shelters the shelters to display
     */
    private void displayShelters(ArrayList<Shelter> shelters) {
        sheltersContainer.getChildren().clear();

        for (Shelter shelter : shelters) {

            VBox item = new VBox(5);
            item.getStyleClass().add("shelter-card");

            // Shelter name
            Label name = new Label(shelter.getName());
            name.getStyleClass().add("shelter-card-title");
            name.setWrapText(true);

            Region titleSpacer = new Region();
            HBox.setHgrow(titleSpacer, Priority.ALWAYS);

            Label distance = new Label();
            distance.getStyleClass().add("shelter-card-distance");
            distance.setMinWidth(Region.USE_PREF_SIZE);
            HBox titleRow = new HBox(4, name, titleSpacer, distance);
            titleRow.setAlignment(Pos.CENTER_LEFT);
            User currentUser = HurricaneReliefSystem.getInstance().getCurrentUser();
            Address userLocation = currentUser == null ? null : currentUser.getLocation();
            DistanceLabelUpdater.update(distance, userLocation, shelter.getLocation());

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
            information.getChildren().addAll(titleRow, address, spaces, medical, pets);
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
     * Selects a sorting option and resets the sorting direction.
     * @param event the selected sorting button
     */
    @FXML
    private void sortShelters(ActionEvent event) {
        ToggleButton selected = (ToggleButton) event.getSource();

        if (selected != petsFilter) {
            petsFilter.setSelected(false);
        }

        if (selected != medicalFilter) {
            medicalFilter.setSelected(false);
        }

        if (selected != accessibilityFilter) {
            accessibilityFilter.setSelected(false);
        }

        ascending = false;
        applySort();
    }

    /**
     * Reverses the current sorting direction.
     */
    @FXML
    private void reverseSort() {
        ascending = !ascending;
        applySort();
    }

    /**
     * Sorts the shelters based on the selected option and direction.
     */
    private void applySort() {
        ArrayList<Shelter> sortedShelters = new ArrayList<>(nearbyShelters);

        if (petsFilter.isSelected()) {
            if (ascending) {
                sortedShelters.sort(
                        Comparator.comparing(Shelter::isPetAcceptance));
            } else {
                sortedShelters.sort(
                        Comparator.comparing(Shelter::isPetAcceptance).reversed());
            }

        } else if (medicalFilter.isSelected()) {
            if (ascending) {
                sortedShelters.sort(
                        Comparator.comparing(Shelter::getMedicalService));
            } else {
                sortedShelters.sort(
                        Comparator.comparing(Shelter::getMedicalService).reversed());
            }

        } else if (accessibilityFilter.isSelected()) {
            if (ascending) {
                sortedShelters.sort(
                        Comparator.comparing(Shelter::getAccessibility).reversed());
            } else {
                sortedShelters.sort(
                        Comparator.comparing(Shelter::getAccessibility));
            }

        } else {
            if (ascending) {
                Collections.reverse(sortedShelters);
            }
        }

        if (ascending) {
            sortDirectionButton.setText("↑↓");
        } else {
            sortDirectionButton.setText("↓↑");
        }

        displayShelters(sortedShelters);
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
