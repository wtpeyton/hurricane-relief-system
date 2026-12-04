package com.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class AvailableRequestsController {
    @FXML
    protected SubpageHeaderController subpageHeaderController;
    @FXML
    private ComboBox<String> requestTypeFilter;
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    protected VBox requestsContainer;

    @FXML
    protected void initialize() {
        subpageHeaderController.setTitle("Available Requests");

        requestTypeFilter.getItems().addAll(
                "All Types",
                "Medical Emergency",
                "Evacuation Assistance",
                "Missing Person",
                "Rescue Trapped",
                "Shelter Assistance",
                "Immediate Safety Hazard",
                "Essential Supplies",
                "Community Cleanup",
                "Animal/Pet Assistance",
                "Recovery Assistance",
                "Emotional Support");
        requestTypeFilter.setValue("All Types");

        statusFilter.getItems().addAll(
                "Submitted",
                "En Route",
                "In Progress",
                "Awaiting Additional Assistance",
                "Closed");
        statusFilter.setValue("Submitted");

        displayPreviewRequests();
    }

    private void displayPreviewRequests() {
        requestsContainer.getChildren().clear();
        addRequestCard("Medical Emergency", "1.2 miles", "123 Relief Way", "11");
        addRequestCard("Essential Supplies", "2.5 miles", "456 Oak Street", "5");
    }

    protected void addRequestCard(String requestType, String distance,
            String address, String priorityScore) {
        Label typeLabel = new Label(requestType);
        typeLabel.getStyleClass().add("request-card-title");
        typeLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label distanceLabel = new Label(distance);
        distanceLabel.getStyleClass().add("available-request-distance");

        HBox titleRow = new HBox(8, typeLabel, spacer, distanceLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label addressLabel = createIconLabel(
                address, "/images/shelter/location.png");
        Label priorityLabel = createIconLabel(
                "Priority score: " + priorityScore,
                "/images/volunteer/request.png");

        VBox requestInformation = new VBox(6,
                titleRow, addressLabel, priorityLabel);
        HBox.setHgrow(requestInformation, Priority.ALWAYS);

        Image arrowImage = new Image(getClass().getResourceAsStream(
                "/images/navigation/arrow_right.png"));
        ImageView arrow = new ImageView(arrowImage);
        arrow.setFitWidth(18);
        arrow.setFitHeight(18);
        arrow.setPreserveRatio(true);

        HBox card = new HBox(8, requestInformation, arrow);
        card.getStyleClass().add("available-request-card");
        card.setAlignment(Pos.CENTER_LEFT);

        requestsContainer.getChildren().add(card);
    }

    private Label createIconLabel(String text, String imagePath) {
        Image image = new Image(getClass().getResourceAsStream(imagePath));
        ImageView icon = new ImageView(image);
        icon.setFitWidth(14);
        icon.setFitHeight(14);
        icon.setPreserveRatio(true);

        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("available-request-text");
        label.setGraphic(icon);
        label.setGraphicTextGap(6);
        return label;
    }
}
