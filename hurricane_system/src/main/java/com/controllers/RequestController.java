package com.controllers;

import java.io.IOException;

import com.model.HurricaneReliefSystem;
import com.model.Request;
import com.model.RequestType;
import com.relief.App;

import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
/**
 * 
 * RequestController manages the display and editing of a specific request's details, including type, address, category, description, and submission status.
 */
public class RequestController {
    @FXML
    private SubpageHeaderController subpageHeaderController;
    @FXML
    private javafx.scene.control.TextField typeDropdown;
    @FXML
    private javafx.scene.control.TextField addressField;
    @FXML
    private javafx.scene.control.TextArea categoryDropdown;
    @FXML
    private javafx.scene.control.TextArea descriptionField;
    @FXML
    private HBox submittedPopup;

    private PauseTransition popupTimer;
    private Request currentRequest;
    /**
     * Initializes the controller, setting up the subpage header and binding the category dropdown's row count to its text content.
     */
    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Request");
        categoryDropdown.prefRowCountProperty().bind(Bindings.createIntegerBinding(
                () -> categoryDropdown.getText().isEmpty()
                        ? 1
                        : categoryDropdown.getText().split("\\R", -1).length,
                categoryDropdown.textProperty()));
    }
    /**
     * Sets the current request to be displayed and updates the UI elements with the request's details, including type, address, category, and description.
     * @param request the request to be displayed in the controller
     */
    public void setRequest(Request request) {
        this.currentRequest = request;
        typeDropdown.setText(request.isForSomeoneElse() ? "For Someone Else" : "For Myself");
        addressField.setText(request.getLocation().toString());
        categoryDropdown.clear();
        for (RequestType type : request.getRequestType()) {
            if (!categoryDropdown.getText().isEmpty()) {
                categoryDropdown.appendText("\n");
            }
            categoryDropdown.appendText(type.toString());
        }
        descriptionField.setText(request.getDescription());
    }
    /**
     * Displays a temporary popup indicating that the request has been submitted, which automatically hides after 3 seconds.
     */
    public void showSubmittedPopup() {
        if (popupTimer != null) {
            popupTimer.stop();
        }

        submittedPopup.setManaged(true);
        submittedPopup.setVisible(true);

        popupTimer = new PauseTransition(Duration.seconds(3));
        popupTimer.setOnFinished(event -> {
            submittedPopup.setVisible(false);
            submittedPopup.setManaged(false);
        });
        popupTimer.play();
    }
    /**
     * Opens a popup allowing the user to edit the description of the current request. The user can save changes or cancel the edit. If saving fails, an error alert is shown.
     * @throws IOException if an input or output error occurs while opening the popup
     */
    @FXML
    private void editDescription() throws IOException {
        TextArea editField = new TextArea(currentRequest.getDescription());
        editField.getStyleClass().add("edit-description-text");
        editField.setWrapText(true);
        editField.setPrefRowCount(6);

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("popup-cancel-button");
        cancel.setOnAction(event -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(event -> {
            boolean updated = HurricaneReliefSystem.getInstance()
            .updateReliefRequest(currentRequest, editField.getText());

            if (updated) {
                descriptionField.setText(currentRequest.getDescription());
                App.closePopup();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to update description. Please try again.").showAndWait();
            }
        });

        App.showPopup(
            "Edit Description",
            new VBox(8, new Label("Description"), editField),
            cancel,
            save
        );
    }
}
