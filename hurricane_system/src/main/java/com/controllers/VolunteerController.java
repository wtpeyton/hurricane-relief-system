package com.controllers;

import java.io.IOException;

import com.model.HurricaneReliefSystem;
import com.model.Request;
import com.model.RequestStatus;
import com.model.User;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class VolunteerController {
    @FXML
    private VBox myAssignmentContainer;

    @FXML
    private Button secondaryButton;

    private final HurricaneReliefSystem system =
            HurricaneReliefSystem.getInstance();

    @FXML
    private void initialize() {
        loadAssignments();

        myAssignmentContainer.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {
                    if (newScene != null) {
                        loadAssignments();
                    }
                });
    }

    /**
     * Displays requests assigned to the current volunteer.
     */
    private void loadAssignments() {
        myAssignmentContainer.getChildren().clear();
        boolean found = false;

        for (Request request : system.getRequestList()) {
            if (isAssignedToCurrentUser(request)
                    && request.getStatus() != RequestStatus.CLOSED) {
                found = true;
                VBox card = createRequestCard(request);

                Button start = new Button("Mark In Progress");
                start.setOnAction(event ->
                        changeStatus(request, RequestStatus.IN_PROGRESS));

                Button complete = new Button("Mark Completed");
                complete.setOnAction(event ->
                        changeStatus(request, RequestStatus.CLOSED));

                Button withdraw = new Button("Withdraw");
                withdraw.setOnAction(event -> {
                    if (system.withdrawFromRequest(request)) {
                        saveRequests();
                        loadAssignments();
                    } else {
                        showError("Could not withdraw from this request.");
                    }
                });

                if (request.getStatus() == RequestStatus.EN_ROUTE) {
                    card.getChildren().add(start);
                }
                card.getChildren().addAll(complete, withdraw);
                myAssignmentContainer.getChildren().add(card);
            }
        }

        if (!found) {
            Label empty = new Label("No current assignment");
            empty.getStyleClass().add("hurricane-warning-text");
            empty.setWrapText(true);
            myAssignmentContainer.getChildren().add(empty);
        }

        myAssignmentContainer.getChildren().add(secondaryButton);
    }

    /**
     * Shows requests available for the volunteer to accept.
     */
    @FXML
    public void showAvailableRequests() throws IOException {
        VBox requests = new VBox(10);

        for (Request request : system.findVolunteerOpportunities()) {
            VBox card = createRequestCard(request);

            Button accept = new Button("Accept Request");
            accept.setOnAction(event -> {
                if (system.respondToRequest(request)) {
                    saveRequests();
                    App.closePopup();
                    loadAssignments();
                } else {
                    showError("Could not accept this request.");
                }
            });

            card.getChildren().add(accept);
            requests.getChildren().add(card);
        }

        if (requests.getChildren().isEmpty()) {
            requests.getChildren().add(
                    new Label("No available requests."));
        }

        showRequestPopup("Available Requests", requests);
    }

    /**
     * Opens the existing shelter map.
     */
    @FXML
    public void findShelters() throws IOException {
        App.showShelterMap();
    }

    /**
     * Shows closed requests assigned to the current volunteer.
     */
    @FXML
    public void viewCompletedRequests() throws IOException {
        VBox requests = new VBox(10);

        for (Request request : system.getRequestList()) {
            if (isAssignedToCurrentUser(request)
                    && request.getStatus() == RequestStatus.CLOSED) {
                requests.getChildren().add(createRequestCard(request));
            }
        }

        if (requests.getChildren().isEmpty()) {
            requests.getChildren().add(
                    new Label("No completed requests."));
        }

        showRequestPopup("Completed Requests", requests);
    }

    /**
     * Creates a display of the request's existing information.
     */
    private VBox createRequestCard(Request request) {
        Label description = new Label(request.getDescription());
        description.setWrapText(true);

        Label location = new Label(
                "Location: " + request.getLocation());
        location.setWrapText(true);

        Label categories = new Label(
                "Categories: " + request.getRequestType());
        categories.setWrapText(true);

        Label status = new Label(
                "Status: " + request.getStatus());

        Button details = new Button("View Details");
        details.setOnAction(event -> openVolunteerRequest(request));

        return new VBox(8, description, location, categories, status, details);
    }

    private boolean isAssignedToCurrentUser(Request request) {
        User currentUser = system.getCurrentUser();

        if (currentUser == null) {
            return false;
        }

        return request.getResponders().stream().anyMatch(
                responder -> responder.getUserId().equals(
                        currentUser.getUserId()));
    }

    private void changeStatus(Request request, RequestStatus status) {
        if (system.updateRequestStatus(request, status)) {
            saveRequests();
            loadAssignments();
        } else {
            showError("Could not update this request's status.");
        }
    }

    private void showRequestPopup(String title, VBox content)
            throws IOException {
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(300);

        Button close = new Button("Close");
        close.setOnAction(event -> App.closePopup());

        App.showPopup(title, scrollPane, close);
    }

    private void saveRequests() {
        if (!system.getRequestList().saveRequests()) {
            new Alert(Alert.AlertType.WARNING,
                    "The change succeeded for this session, "
                    + "but could not be saved.").showAndWait();
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
    private void openVolunteerRequest(Request request) {
    try {
        FXMLLoader loader = App.createLoader("request_volunteer");
        Parent screen = loader.load();

        RequestVolunteerController controller = loader.getController();
        controller.setRequest(request);

        App.closePopup();
        App.navigateTo(screen);
    } catch (IOException e) {
        showError("Could not open request details.");
        e.printStackTrace();
    }
}
}