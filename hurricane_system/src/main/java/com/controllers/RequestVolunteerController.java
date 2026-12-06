package com.controllers;

import java.io.IOException;
import java.util.stream.Collectors;

import com.location.Address;
import com.location.MapTools;
import com.model.HurricaneReliefSystem;
import com.model.Person;
import com.model.Pet;
import com.model.Request;
import com.model.RequestStatus;
import com.model.RequestType;
import com.model.User;
import com.relief.App;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
/**
 * 
 * RequestVolunteerController manages the display and interaction with a specific volunteer request's details, including type, address, priority, description, and assignment status.
 */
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
    private VBox directionsSection;
    @FXML
    private VBox directionsContainer;
    @FXML
    private Button secondaryButton;
    @FXML
    private Button editStatusButton;
    /**
     * Initializes the controller, setting up the subpage header and configuring the initial state of the distance label and secondary button.
     */
    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Request Details");
        secondaryButton.setDisable(true);

        // No calculated distance is currently supplied to this screen.
        distanceLabel.setText("Distance unavailable");
    }

    /**
     * Displays the selected request and its assignment state.
     * @param request the request to be displayed in the controller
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

        for (Person person : request.getRequester().getDependents()) {
            peopleContainer.getChildren().add(createDetailsRow(
                    person.getName(),
                    "Age " + person.getAge(),
                    "/images/shelter/users.png"));
        }

        if (peopleContainer.getChildren().isEmpty()) {
            peopleContainer.getChildren().add(createDetailsRow(
                    "None", "", "/images/shelter/users.png"));
        }

        petsContainer.getChildren().clear();

        for (Pet pet : request.getRequester().getPets()) {
            petsContainer.getChildren().add(createDetailsRow(
                    pet.getName(),
                    pet.getPetType().toString(),
                    "/images/shelter/paw.png"));
        }

        if (petsContainer.getChildren().isEmpty()) {
            petsContainer.getChildren().add(createDetailsRow(
                    "None", "", "/images/shelter/paw.png"));
        }

        refreshAssignmentState();
        updateDistance();
    }

    /**
     * Creates a row displaying a person or pet with an icon.
     * @param name the name displayed in the row
     * @param details additional information displayed on the right
     * @param imagePath the resource path of the icon
     * @return the formatted information row
     */
    private HBox createDetailsRow(String name, String details,
            String imagePath) {

        Image image = new Image(getClass().getResourceAsStream(imagePath));
        ImageView icon = new ImageView(image);
        icon.setFitWidth(14);
        icon.setFitHeight(14);
        icon.setPreserveRatio(true);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("request-details-name");
        nameLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label detailsLabel = new Label(details);
        detailsLabel.getStyleClass().add("request-details-secondary-text");
        detailsLabel.setMinWidth(Region.USE_PREF_SIZE);

        HBox row = new HBox(5, icon, nameLabel, spacer, detailsLabel);
        row.getStyleClass().add("request-details-row");

        return row;
    }
    /**
     * Sets the text and style of the secondary button based on whether the current user is assigned to the request.
     * @param assigned true if the current user is assigned to the request, false otherwise
     */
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
    /**
     * Refreshes the assignment state of the request, updating the status label and secondary button based on whether the current user is assigned to the request and whether the request is closed.
     */
    private void refreshAssignmentState() {
        statusLabel.setText(formatStatus(
                currentRequest.getStatus().name()));

        // Remove the previous status color
        statusLabel.getStyleClass().removeAll(
                "status-submitted",
                "status-en-route",
                "status-in-progress",
                "status-awaiting-additional-assistance",
                "status-closed");

        // Apply the current status color
        String statusStyle = "status-" + currentRequest.getStatus()
                .name().toLowerCase().replace("_", "-");

        if (currentRequest.getStatus() == RequestStatus.COMPLETED) {
            statusStyle = "status-closed";
        }

        statusLabel.getStyleClass().add(statusStyle);

        boolean assigned = isAssignedToCurrentUser();
        setVolunteerAssigned(assigned);

        boolean closed = currentRequest.getStatus() == RequestStatus.COMPLETED;
        boolean hasAnotherActiveAssignment =
                !assigned && system.hasActiveAssignment();
        editStatusButton.setVisible(assigned && !closed);
        editStatusButton.setManaged(assigned && !closed);
        secondaryButton.setDisable(
                closed
                        || system.getCurrentUser() == null
                        || hasAnotherActiveAssignment);

        if (closed) {
            secondaryButton.setText("Request Completed");
        } else if (hasAnotherActiveAssignment) {
            secondaryButton.setText("Active Assignment");
        }

        updateDirectionsVisibility();
    }

    /**
     * Shows and loads directions when a request requires travel.
     */
    private void updateDirectionsVisibility() {
        boolean showDirections = isAssignedToCurrentUser()
                && currentRequest.getStatus() != RequestStatus.COMPLETED;

        directionsSection.setVisible(showDirections);
        directionsSection.setManaged(showDirections);

        if (showDirections) {
            loadDirections();
        } else {
            directionsContainer.getChildren().clear();
        }
    }

    /**
     * Loads driving directions from the current user to the request.
     */
    private void loadDirections() {
        User user = system.getCurrentUser();

        if (user == null || user.getLocation() == null
                || currentRequest.getLocation() == null) {
            showDirectionsMessage("Location unavailable.");
            return;
        }

        Request request = currentRequest;
        showDirectionsMessage("Loading directions...");

        Task<String[]> task = new Task<>() {
            @Override
            protected String[] call() throws IOException, InterruptedException {
                return MapTools.getInstance().getDrivingDirections(
                        user.getLocation(), request.getLocation());
            }
        };

        task.setOnSucceeded(event -> {
            if (currentRequest == request) {
                displayDirections(task.getValue());
            }
        });
        task.setOnFailed(event -> {
            if (currentRequest == request) {
                showDirectionsMessage("Unable to load directions.");
            }
        });

        Thread thread = new Thread(task, "request-directions");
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
     * Accepts or withdraws from the selected request and saves changes.
     * @throws IOException if the withdrawal confirmation cannot be loaded
     */
    @FXML
    private void toggleAssignment() throws IOException {
        if (currentRequest == null || system.getCurrentUser() == null) {
            return;
        }

        if (currentRequest.getStatus() == RequestStatus.COMPLETED) {
            refreshAssignmentState();
            return;
        }

        boolean assigned = isAssignedToCurrentUser();
        if (!assigned && system.hasActiveAssignment()) {
            new Alert(Alert.AlertType.WARNING,
                    "You already have an active request assignment.")
                    .showAndWait();
            refreshAssignmentState();
            return;
        }

        if (assigned) {
            Button cancel = new Button("Cancel");
            cancel.getStyleClass().add("popup-cancel-button");
            cancel.setOnAction(event -> App.closePopup());

            Button confirm = new Button("Confirm");
            confirm.setOnAction(event -> {
                App.closePopup();
                completeAssignmentChange(true);
            });

            Label confirmationMessage = new Label(
                    "Are you sure you want to withdraw from this request?");
            confirmationMessage.setWrapText(true);

            App.showPopup(
                    "Withdraw from Request",
                    new VBox(8, confirmationMessage),
                    cancel,
                    confirm
            );
            return;
        }

        completeAssignmentChange(false);
    }

    /**
     * Applies and saves an assignment change.
     * @param withdrawing true when the volunteer is withdrawing
     */
    private void completeAssignmentChange(boolean withdrawing) {
        boolean updated = withdrawing
                ? system.withdrawFromRequest(currentRequest)
                : system.respondToRequest(currentRequest);

        if (!updated) {
            refreshAssignmentState();
            new Alert(Alert.AlertType.ERROR,
                    withdrawing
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

    /**
     * Opens a popup allowing the assigned volunteer to update
     * the request status.
     * @throws IOException if the popup cannot be loaded
     */
    @FXML
    private void editStatus() throws IOException {
        if (!isAssignedToCurrentUser()
                || currentRequest.getStatus() == RequestStatus.COMPLETED) {
            return;
        }

        ComboBox<String> statusDropdown = new ComboBox<>();

        statusDropdown.getItems().addAll(
                "En Route",
                "In Progress",
                "Awaiting Additional Assistance",
                "Completed");

        statusDropdown.setValue(
                formatStatus(currentRequest.getStatus().name()));

        statusDropdown.setMaxWidth(Double.MAX_VALUE);
        statusDropdown.getStyleClass().addAll(
                "request-dropdown", "request-status-dropdown");

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("popup-cancel-button");
        cancel.setOnAction(event -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(event -> {
            String selectedStatus = statusDropdown.getValue();

            if (selectedStatus == null
                    || !statusDropdown.getItems().contains(selectedStatus)) {
                return;
            }

            RequestStatus newStatus = RequestStatus.valueOf(
                    selectedStatus.toUpperCase().replace(" ", "_"));

            if (system.updateRequestStatus(currentRequest, newStatus)) {
                refreshAssignmentState();

                if (!system.getRequestList().saveRequests()) {
                    new Alert(Alert.AlertType.WARNING,
                            "The status changed but could not be saved.")
                            .showAndWait();
                }

                App.closePopup();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Could not update request status.")
                        .showAndWait();
            }
        });

        App.showPopup(
                "Edit Request Status",
                new VBox(8, new Label("Request Status"), statusDropdown),
                cancel,
                save
        );
    }
    /**
     * Formats the request status string by replacing underscores with spaces and capitalizing the first letter of each word.
     * @param status the request status string to format
     * @return the formatted status string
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
    /**
     * Loads the driving distance from the current user's saved address
     * to the request without blocking the screen
     */
    private void updateDistance() {
        distanceLabel.setText("Distance unavailable");

        User user = system.getCurrentUser();
        Request request = currentRequest;
        if ( user == null || user.getLocation() == null || request == null || request.getLocation() == null) {
            return;
        }

        Address start = user.getLocation();
        Address end = request.getLocation();

        distanceLabel.setText("Calculating...");

        Task<Double> task = new Task<>() {
            @Override
            protected Double call() throws IOException, InterruptedException {
                return MapTools.getInstance().getDrivingDistance(start, end);
            }
        };
        task.setOnSucceeded(event -> {
            if (currentRequest == request) {
                distanceLabel.setText(String.format(java.util.Locale.US, "%.1f miles", task.getValue()));
            }
        });
        task.setOnFailed(event -> {
            if (currentRequest == request) {
                distanceLabel.setText("Distance unavailable");
            }
            System.err.println("Could not calculate request distance: "
                + task.getException().getMessage());
        });
        Thread thread = new Thread(task, "request-distance");
        thread.setDaemon(true);
        thread.start();
    }
}