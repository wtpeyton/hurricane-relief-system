package com.controllers;

import java.util.stream.Collectors;

import com.model.Person;
import com.model.Request;
import com.model.RequestType;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class RequestVolunteerController {
    private static final String WHITE_BUTTON_STYLE = "outline-button";

    @FXML
    private SubpageHeaderController subpageHeaderController;
    @FXML
    private Label requestTypeLabel;
    @FXML
    private Label distanceLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label priorityLabel;
    @FXML
    private VBox peopleContainer;
    @FXML
    private VBox petsContainer;
    @FXML
    private Label descriptionLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Button secondaryButton;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Request Details");
        setVolunteerAssigned(false);
    }

    public void setRequest(Request request) {
        requestTypeLabel.setText(request.getRequestType().stream()
                .map(RequestType::toString)
                .collect(Collectors.joining(", ")));
        addressLabel.setText(request.getLocation().toString());
        priorityLabel.setText(String.valueOf(request.getPriority()));
        descriptionLabel.setText(request.getDescription());
        statusLabel.setText(formatStatus(request.getStatus().name()));

        peopleContainer.getChildren().clear();
        for (Person person : request.getPeople()) {
            peopleContainer.getChildren().add(new Label(
                    person.getName() + " (" + person.getAge() + ")"));
        }

        petsContainer.getChildren().clear();
        for (String pet : request.getPets()) {
            petsContainer.getChildren().add(new Label(pet));
        }
    }

    public void setVolunteerAssigned(boolean assigned) {
        secondaryButton.setText(assigned ? "Unassign" : "Accept Request");
        secondaryButton.getStyleClass().remove(WHITE_BUTTON_STYLE);
        if (assigned) {
            secondaryButton.getStyleClass().add(WHITE_BUTTON_STYLE);
        }
    }

    @FXML
    private void toggleAssignment() {
        setVolunteerAssigned(!secondaryButton.getStyleClass().contains(WHITE_BUTTON_STYLE));
    }

    private String formatStatus(String status) {
        String[] words = status.toLowerCase().split("_");
        StringBuilder formatted = new StringBuilder();
        for (String word : words) {
            if (formatted.length() > 0) {
                formatted.append(' ');
            }
            formatted.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }
        return formatted.toString();
    }
}
