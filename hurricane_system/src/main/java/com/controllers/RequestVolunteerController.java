package com.controllers;

import java.util.stream.Collectors;

import com.model.HurricaneReliefSystem;
import com.model.Person;
import com.model.Request;
import com.model.RequestStatus;
import com.model.RequestType;
import com.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class RequestVolunteerController {
    private static final String WHITE_BUTTON_STYLE = "outline-button";

    private final HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();

    private Request currentRequest;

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
        secondaryButton.setDisable(true);

        // No calculated distance is currently supplied to this screen.
        distanceLabel.setText("Distance unavailable");
    }

    /**
     * Displays the selected request and its assignment state.
     */
    public void setRequest(Request request) {
        currentRequest = request;

        requestTypeLabel.setText(request.getRequestType().stream()
                .map(RequestType::toString)
                .collect(Collectors.joining(", ")));
        addressLabel.setText(String.valueOf(request.getLocation()));
        priorityLabel.setText(String.valueOf(request.getPriority()));
        descriptionLabel.setText(request.getDescription());

        peopleContainer.getChildren().clear();
        for (Person person : request.getPeople()) {
            peopleContainer.getChildren().add(new Label(
                    person.getName() + " (" + person.getAge() + ")"));
        }

        petsContainer.getChildren().clear();
        for (String pet : request.getPets()) {
            petsContainer.getChildren().add(new Label(pet));
        }

        refreshAssignmentState();
    }

    public void setVolunteerAssigned(boolean assigned) {
        secondaryButton.setText(assigned ? "Unassign" : "Accept Request");
        secondaryButton.getStyleClass().remove(WHITE_BUTTON_STYLE);

        if (assigned) {
            secondaryButton.getStyleClass().add(WHITE_BUTTON_STYLE);
        }
    }

    /**
     * Checks the request data rather than the button's appearance.
     */
    private boolean isAssignedToCurrentUser() {
        User user = system.getCurrentUser();

        return currentRequest != null && user != null
                && currentRequest.getResponders().contains(user);
    }

    private void refreshAssignmentState() {
        statusLabel.setText(formatStatus(
                currentRequest.getStatus().name()));

        setVolunteerAssigned(isAssignedToCurrentUser());

        boolean closed = currentRequest.getStatus() == RequestStatus.CLOSED;
        secondaryButton.setDisable(
                closed || system.getCurrentUser() == null);

        if (closed) {
            secondaryButton.setText("Request Closed");
        }
    }

    /**
     * Accepts or withdraws from the selected request and saves changes.
     */
    @FXML
    private void toggleAssignment() {
        if (currentRequest == null || system.getCurrentUser() == null) {
            return;
        }

        if (currentRequest.getStatus() == RequestStatus.CLOSED) {
            refreshAssignmentState();
            return;
        }

        boolean assigned = isAssignedToCurrentUser();
        boolean updated = assigned
                ? system.withdrawFromRequest(currentRequest)
                : system.respondToRequest(currentRequest);

        if (!updated) {
            refreshAssignmentState();
            new Alert(Alert.AlertType.ERROR,
                    assigned
                            ? "Could not unassign from this request."
                            : "Could not accept this request.").showAndWait();
            return;
        }

        refreshAssignmentState();

        if (!system.getRequestList().saveRequests()) {
            new Alert(Alert.AlertType.WARNING,
                    "The assignment changed for this session, "
                    + "but could not be saved.").showAndWait();
        }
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