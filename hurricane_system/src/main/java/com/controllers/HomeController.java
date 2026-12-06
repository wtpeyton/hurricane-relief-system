package com.controllers;


import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import com.model.Hurricane;
import com.model.HurricaneReliefSystem;
import com.model.Permission;
import com.model.Request;
import com.model.RequestType;
import com.model.User;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Controller for the home view, displaying a greeting and the current user's requests.
 */
public class HomeController {
    @FXML
    private Label greetingLabel;

    @FXML
    private VBox myRequestsContainer;

    @FXML
    private VBox singleRequestContainer;

    @FXML
    private Label hurricaneNameLabel;

    @FXML
    private Label hurricaneStatusLabel;

    @FXML
    private Label hurricaneZipCodesLabel;

    @FXML
    private void requestHelp() throws IOException {
        App.navigateTo("request_help");
    }

    @FXML
    private void findShelters() throws IOException {
        App.showShelterMap();
    }

    @FXML
    private void initialize() {
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();
        User currentUser = checkForCurrentUser(HurricaneReliefSystem.getInstance(),system.getCurrentUser());

        if (currentUser == null || !currentUser.hasPermission(Permission.REGISTERED_USER)) {
            greetingLabel.setText("Hello, Guest");
        } else {
            String firstName = currentUser.getFirstName();
            greetingLabel.setText("Hello, " + (firstName.isBlank() ? "User" : firstName));
        }

        loadHurricaneInformation(system);
        loadMyRequests(system);
        myRequestsContainer.sceneProperty().addListener(
        (observable, oldScene, newScene) -> {
        if (newScene != null) {
            loadHurricaneInformation(system);
            loadMyRequests(system);
        }
        }   
        );
    }

    /**
     * Loads the current hurricane details into the home screen warning card.
     *
     * @param system the system containing the current hurricane
     */
    private void loadHurricaneInformation(HurricaneReliefSystem system) {
        Hurricane hurricane = system.getCurrentHurricane();
        if (hurricane == null) {
            hurricaneNameLabel.setText("Hurricane information unavailable");
            hurricaneStatusLabel.setText("");
            hurricaneZipCodesLabel.setText("");
            return;
        }

        hurricaneNameLabel.setText(hurricane.getName());
        hurricaneStatusLabel.setText(
                (hurricane.isActive() ? "Active" : "Inactive")
                        + " \u2022 "
                        + formatHurricaneStatus(hurricane.getStatus().name()));

        String zipCodes = String.join(", ", hurricane.getAffectedZipCodes());
        hurricaneZipCodesLabel.setText("Affected ZIP Codes: "
                + (zipCodes.isEmpty() ? "None" : zipCodes));
    }

    private String formatHurricaneStatus(String status) {
        if ("TROPICAL_STORM".equals(status)) {
            return "Tropical Storm";
        }
        if (status.startsWith("CATEGORY_")) {
            return "Category " + formatStatus(status.substring("CATEGORY_".length()));
        }
        return formatStatus(status);
    }

    /**
     * Checks for the current user in the system, logging in as a guest if no user is currently logged in.
     * @param system the hurricane relief system
     * @param user the user to check for current user
     * @return the current user, or null if no user is logged in and guest login fails
     */
    private User checkForCurrentUser(HurricaneReliefSystem system, User user){
        User currentUser = system.getCurrentUser();
        if (currentUser == null && system.loginAsGuest()) {
            currentUser = system.getCurrentUser();
        }
        return currentUser;
    }

    /**
     * Displays the current user's requests as request cards.
     * @param system the hurricane relief system
     */
    private void loadMyRequests(HurricaneReliefSystem system) {
        myRequestsContainer.getChildren().clear();

        for (Request request : system.findMyRequests()) {

            String requestType = request.getRequestType().stream()
                    .map(RequestType::toString)
                    .collect(Collectors.joining(", "));

            Label typeLabel = new Label(requestType);
            typeLabel.getStyleClass().add("my-request-title");
            typeLabel.setWrapText(true);

            DateTimeFormatter timeFormatter = DateTimeFormatter
                    .ofPattern("HH:mm")
                    .withZone(ZoneId.systemDefault());

            Instant createdAt = request.getCreatedAt();

            Label timeLabel = new Label(createdAt == null
                    ? "Time unavailable"
                    : timeFormatter.format(createdAt));

            timeLabel.getStyleClass().add("my-request-time");

            ImageView clockIcon = new ImageView(new Image(
                    getClass().getResourceAsStream(
                            "/images/home/clock.png")));

            clockIcon.setFitWidth(10);
            clockIcon.setFitHeight(10);
            clockIcon.setPreserveRatio(true);

            timeLabel.setGraphic(clockIcon);
            timeLabel.setGraphicTextGap(4);

            Label statusLabel = new Label(
                    formatStatus(request.getStatus().name()));

            statusLabel.getStyleClass().addAll(
                    "my-request-status",
                    "status-" + request.getStatus().name()
                            .toLowerCase().replace("_", "-"));

            VBox requestInformation = new VBox(3,
                    typeLabel, timeLabel, statusLabel);

            requestInformation.setMinWidth(0);
            requestInformation.setMaxHeight(Region.USE_PREF_SIZE);
            HBox.setHgrow(requestInformation, Priority.ALWAYS);

            ImageView arrow = new ImageView(new Image(
                    getClass().getResourceAsStream(
                            "/images/navigation/arrow_right.png")));

            arrow.setFitWidth(12);
            arrow.setFitHeight(12);
            arrow.setPreserveRatio(true);

            HBox card = new HBox(8, requestInformation, arrow);
            card.setAlignment(Pos.CENTER_LEFT);

            Button requestButton = new Button();
            requestButton.setGraphic(card);
            requestButton.setMaxWidth(Double.MAX_VALUE);
            requestButton.setMinHeight(Region.USE_PREF_SIZE);
            requestButton.setMaxHeight(Region.USE_PREF_SIZE);
            requestButton.getStyleClass().add("my-request-card");

            requestButton.setOnAction(event -> {
                try {
                    App.showRequest(request, false);
                } catch (IOException e) {
                    new Alert(Alert.AlertType.ERROR,
                            "Could not open request.").showAndWait();
                }
            });

            myRequestsContainer.getChildren().add(requestButton);
        }
    }

    /**
     * Formats a request status for display.
     * @param status the request status
     * @return the formatted status
     */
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
