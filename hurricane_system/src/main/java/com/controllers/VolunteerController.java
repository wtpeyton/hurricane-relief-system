package com.controllers;

import java.io.IOException;
import java.util.stream.Collectors;

import com.model.HurricaneReliefSystem;
import com.model.Request;
import com.model.RequestStatus;
import com.model.RequestType;
import com.model.User;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
/**
 * 
 * VolunteerController manages the display and interaction with the current volunteer's assignments, allowing them to view, update, and withdraw from requests they are assigned to.
 */
public class VolunteerController {
    @FXML
    private VBox myAssignmentContainer;

    @FXML
    private Button secondaryButton;

    private final HurricaneReliefSystem system =
            HurricaneReliefSystem.getInstance();

    @FXML
    /**
     * Initializes the controller, loading the current volunteer's assignments and setting up a listener to refresh the assignments when the scene changes.
     */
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
                    && request.getStatus() != RequestStatus.COMPLETED) {
                found = true;
                VBox card = createRequestCard(request);
                myAssignmentContainer.getChildren().add(card);
            }
        }

        if (!found) {
            Label empty = new Label("No current assignment");
            empty.getStyleClass().add("hurricane-warning-text");
            empty.setWrapText(true);
            myAssignmentContainer.getChildren().add(empty);
        }

        secondaryButton.setMaxWidth(Double.MAX_VALUE);
        myAssignmentContainer.getChildren().add(secondaryButton);
        Label hint = new Label(
            "View Available Requests to Accept Additional Assignments");
        hint.getStyleClass().add("volunteer-assignment-hint");
        hint.setWrapText(true);
        hint.setMaxWidth(Double.MAX_VALUE);
        hint.setAlignment(Pos.CENTER);

        myAssignmentContainer.getChildren().add(hint);
    }

    /**
     * Opens the available requests screen.
     * @throws IOException if the screen cannot be loaded
     */
    @FXML
    public void showAvailableRequests() throws IOException {
        App.navigateTo("available_requests");
    }

    /**
     * Opens the existing shelter map.
     * @throws IOException if the map cannot be loaded
     */
    @FXML
    public void findShelters() throws IOException {
        App.showShelterMap();
    }

    /**
     * Shows closed requests assigned to the current volunteer.
     * @throws IOException if the popup cannot be loaded
     */
    @FXML
    public void viewCompletedRequests() throws IOException {
        VBox requests = new VBox(10);

        for (Request request : system.getRequestList()) {
            if (isAssignedToCurrentUser(request)
                    && request.getStatus() == RequestStatus.COMPLETED) {
                requests.getChildren().add(createRequestCard(request));
            }
        }

        if (requests.getChildren().isEmpty()) {
            Button close = new Button("Close");
            close.setOnAction(event -> App.closePopup());

            App.showPopup("Completed Requests",
                    new Label("No completed requests."), close);
            return;
        }

        showRequestPopup("Completed Requests", requests);
    }

    /**
     * Creates a display of the request's existing information.
     * @param request the request being displayed
     * @return the request information card
     */
    private VBox createRequestCard(Request request) {
        String categories = request.getRequestType().stream()
                .map(RequestType::toString)
                .collect(Collectors.joining(", "));

        Label title = new Label(categories);
        title.getStyleClass().add("volunteer-assignment-title");
        title.setWrapText(true);

        // Request location
        Label location = new Label(
                String.valueOf(request.getLocation()));
        location.getStyleClass().add("volunteer-assignment-text");
        location.setWrapText(true);

        ImageView locationIcon = new ImageView(new Image(
                getClass().getResourceAsStream(
                        "/images/shelter/location.png")));
        locationIcon.setFitWidth(12);
        locationIcon.setFitHeight(12);
        locationIcon.setPreserveRatio(true);

        location.setGraphic(locationIcon);
        location.setGraphicTextGap(4);

        // Request status
        Label status = new Label();
        status.getStyleClass().add("my-request-status");

        switch (request.getStatus()) {
            case SUBMITTED:
                status.setText("Submitted");
                status.getStyleClass().add("status-submitted");
                break;
            case EN_ROUTE:
                status.setText("En Route");
                status.getStyleClass().add("status-en-route");
                break;
            case IN_PROGRESS:
                status.setText("In Progress");
                status.getStyleClass().add("status-in-progress");
                break;
            case AWAITING_ADDITIONAL_ASSISTANCE:
                status.setText("Awaiting Additional Assistance");
                status.getStyleClass().add("status-awaiting-additional-assistance");
                break;
            case COMPLETED:
                status.setText("Completed");
                status.getStyleClass().add("status-closed");
                break;
            default:
                status.setText(request.getStatus().toString());
                status.getStyleClass().add("status-closed");
                break;
        }

        HBox statusRow = new HBox(status);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        VBox information = new VBox(4, title, location, statusRow);
        information.setMinWidth(0);
        HBox.setHgrow(information, Priority.ALWAYS);

        // Arrow for opening request details
        ImageView arrow = new ImageView(new Image(
                getClass().getResourceAsStream(
                        "/images/navigation/arrow_right.png")));
        arrow.setFitWidth(14);
        arrow.setFitHeight(14);
        arrow.setPreserveRatio(true);

        HBox informationRow = new HBox(8, information, arrow);
        informationRow.setAlignment(Pos.CENTER_LEFT);
        informationRow.getStyleClass().add("volunteer-assignment-info");

        informationRow.setOnMouseClicked(event ->
                openVolunteerRequest(request));

        VBox card = new VBox(6, informationRow);
        card.getStyleClass().add("volunteer-assignment-card");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        return card;
    }
    /**
     * Checks if the given request is assigned to the current user.
     * @param request the request to check
     * @return true if the request is assigned to the current user, false otherwise
     */
    private boolean isAssignedToCurrentUser(Request request) {
        User currentUser = system.getCurrentUser();

        if (currentUser == null) {
            return false;
        }

        return request.getResponders().stream().anyMatch(
                responder -> responder != null && responder.getUserId().equals(
                        currentUser.getUserId()));
    }
    /**
     * Displays a popup with the specified title and content.
     * @param title the title of the popup
     * @param content the content to display in the popup
     * @throws IOException if the popup cannot be loaded
     */
    private void showRequestPopup(String title, VBox content)
            throws IOException {
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(300);

        Button close = new Button("Close");
        close.setOnAction(event -> App.closePopup());

        App.showPopup(title, scrollPane, close);
    }
    /**
     * Displays an error alert with the specified message.
     * @param message the error message to display
     */
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
    /**
     * Opens the details of a specific volunteer request in a new screen.
     * @param request the request to open
     */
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