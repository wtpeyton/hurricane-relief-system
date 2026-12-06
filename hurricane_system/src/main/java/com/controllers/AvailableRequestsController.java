package com.controllers;

import java.io.IOException;
import java.util.stream.Collectors;

import com.model.HurricaneReliefSystem;
import com.model.Request;
import com.model.RequestType;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Displays available relief requests for volunteers.
 * @author Olivia Casper
 */
public class AvailableRequestsController {
    @FXML
    protected SubpageHeaderController subpageHeaderController;

    @FXML
    private ComboBox<String> requestTypeFilter;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    protected VBox requestsContainer;

    private final HurricaneReliefSystem system =
            HurricaneReliefSystem.getInstance();

    /**
     * Initializes the available requests screen and filters.
     */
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
                "Completed",
                "Closed");
        statusFilter.setValue("Submitted");

        displayRequests();

        requestTypeFilter.setOnAction(event -> displayRequests());
        statusFilter.setOnAction(event -> displayRequests());

        requestsContainer.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {
                    if (newScene != null) {
                        displayRequests();
                    }
                });
    }

    /**
     * Displays available requests that match the selected filters.
     */
    private void displayRequests() {
        requestsContainer.getChildren().clear();

        String selectedType = requestTypeFilter.getValue();
        String selectedStatus = statusFilter.getValue();

        for (Request request : system.findVolunteerOpportunities()) {
            boolean matchesType = "All Types".equals(selectedType)
                    || request.getRequestType().stream().anyMatch(
                            type -> type.toString().equalsIgnoreCase(selectedType));

            boolean matchesStatus = request.getStatus().name()
                    .replace("_", " ")
                    .equalsIgnoreCase(selectedStatus);

            if (matchesType && matchesStatus) {
                String requestType = request.getRequestType().stream()
                        .map(RequestType::toString)
                        .collect(Collectors.joining(", "));

                Label distanceLabel = addRequestCard(
                        requestType,
                        "",
                        String.valueOf(request.getLocation()),
                        String.valueOf(request.getPriority()));

                HBox card = (HBox) requestsContainer.getChildren().get(
                        requestsContainer.getChildren().size() - 1);
                DistanceLabelUpdater.update(
                        distanceLabel,
                        system.getCurrentUser() == null
                                ? null : system.getCurrentUser().getLocation(),
                        request.getLocation());

                card.setOnMouseClicked(event -> openVolunteerRequest(request));
            }
        }

        if (requestsContainer.getChildren().isEmpty()) {
            Label emptyLabel = new Label("No available requests.");
            emptyLabel.getStyleClass().add("available-request-text");
            requestsContainer.getChildren().add(emptyLabel);
        }
    }

    /**
     * Creates and displays a card for a relief request.
     * @param requestType the type of assistance requested
     * @param distance the distance to the request
     * @param address the location of the request
     * @param priorityScore the priority score of the request
     * @return the card's distance label for asynchronous updates
     */
    protected Label addRequestCard(String requestType, String distance,
            String address, String priorityScore) {

        Label typeLabel = new Label(requestType);
        typeLabel.getStyleClass().add("request-card-title");
        typeLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label distanceLabel = new Label(distance);
        distanceLabel.getStyleClass().add("available-request-distance");
        distanceLabel.setVisible(!distance.isEmpty());
        distanceLabel.setManaged(!distance.isEmpty());

        HBox titleRow = new HBox(4, typeLabel, spacer, distanceLabel);
        typeLabel.setMinWidth(0);
        distanceLabel.setMinWidth(Region.USE_PREF_SIZE);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label addressLabel = createIconLabel(
                address, "/images/shelter/location.png");

        Label priorityLabel = createIconLabel(
                "Priority score: " + priorityScore,
                "/images/shelter/danger.png");

        VBox requestInformation = new VBox(4,
                titleRow, addressLabel, priorityLabel);

        requestInformation.setMinWidth(0);
        HBox.setHgrow(requestInformation, Priority.ALWAYS);

        Image arrowImage = new Image(getClass().getResourceAsStream(
                "/images/navigation/arrow_right.png"));

        ImageView arrow = new ImageView(arrowImage);
        arrow.setFitWidth(14);
        arrow.setFitHeight(14);
        arrow.setPreserveRatio(true);

        HBox card = new HBox(8, requestInformation, arrow);
        card.getStyleClass().add("available-request-card");
        card.setAlignment(Pos.CENTER_LEFT);

        requestsContainer.getChildren().add(card);
        return distanceLabel;
    }

    /**
     * Creates a label with an accompanying icon.
     * @param text the text displayed in the label
     * @param imagePath the resource path of the icon
     * @return the label with its icon
     */
    private Label createIconLabel(String text, String imagePath) {
        Image image = new Image(getClass().getResourceAsStream(imagePath));

        ImageView icon = new ImageView(image);
        icon.setFitWidth(12);
        icon.setFitHeight(12);
        icon.setPreserveRatio(true);

        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("available-request-text");
        label.setGraphic(icon);
        label.setGraphicTextGap(4);

        return label;
    }

    /**
     * Opens the details of the selected request.
     * @param request the selected relief request
     */
    private void openVolunteerRequest(Request request) {
        try {
            FXMLLoader loader = App.createLoader("request_volunteer");
            Parent screen = loader.load();

            RequestVolunteerController controller = loader.getController();
            controller.setRequest(request);

            App.navigateTo(screen);
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Could not open request details.").showAndWait();
        }
    }
}