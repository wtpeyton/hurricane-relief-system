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
import java.util.stream.Collectors;
import com.model.RequestType;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
                    && request.getStatus() != RequestStatus.CLOSED) {
                found = true;
                VBox card = createRequestCard(request);

                Button start = new Button("Mark In Progress");
                start.getStyleClass().add("volunteer-assignment-button");
                start.setMaxWidth(Double.MAX_VALUE);
                start.setOnAction(event ->
                        changeStatus(request, RequestStatus.IN_PROGRESS));

                Button complete = new Button("Mark Completed");
                complete.getStyleClass().add("volunteer-assignment-button");
                complete.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(complete, Priority.ALWAYS);
                complete.setOnAction(event ->
                        changeStatus(request, RequestStatus.CLOSED));

                Button withdraw = new Button("Withdraw");
                withdraw.getStyleClass().add("volunteer-withdraw-button");
                withdraw.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(withdraw, Priority.ALWAYS);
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
                HBox actionRow = new HBox(6, complete, withdraw);
                card.getChildren().add(actionRow);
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
        String statusText = request.getStatus().name()
                .toLowerCase().replace("_", " ");

        Label status = new Label(
                Character.toUpperCase(statusText.charAt(0))
                        + statusText.substring(1));
        status.getStyleClass().add("volunteer-assignment-text");

        Region statusDot = new Region();
        statusDot.getStyleClass().add("volunteer-status-dot");

        HBox statusRow = new HBox(4, statusDot, status);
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
                responder -> responder.getUserId().equals(
                        currentUser.getUserId()));
    }
    /**
     * Opens the details of a specific volunteer request in a new screen.
     * @param request the request to open
     * @param status the status of the request to display
     */
    private void changeStatus(Request request, RequestStatus status) {
        if (system.updateRequestStatus(request, status)) {
            saveRequests();
            loadAssignments();
        } else {
            showError("Could not update this request's status.");
        }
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
     * Saves the current state of requests to persistent storage, displaying a warning if the save operation fails.
     */
    private void saveRequests() {
        if (!system.getRequestList().saveRequests()) {
            new Alert(Alert.AlertType.WARNING,
                    "The change succeeded for this session, "
                    + "but could not be saved.").showAndWait();
        }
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