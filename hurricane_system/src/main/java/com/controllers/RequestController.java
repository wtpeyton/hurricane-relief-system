package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import com.model.Request;
import com.model.RequestType;
import com.relief.App;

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

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Request");
        categoryDropdown.prefRowCountProperty().bind(Bindings.createIntegerBinding(
                () -> categoryDropdown.getText().isEmpty()
                        ? 1
                        : categoryDropdown.getText().split("\\R", -1).length,
                categoryDropdown.textProperty()));
    }

    public void setRequest(Request request) {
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

    @FXML
    private void editDescription() throws IOException {
        Button cancel = new Button("Cancel");
        cancel.setOnAction(event -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(event -> {
            // Save form values
            App.closePopup();
        });

        App.showPopup(
            "Edit Description",
            new VBox(8, new Label("Description"), new TextArea()),
            cancel,
            save
        );
    }
}
