package com.controllers;

import java.io.IOException;

import com.model.Credential;
import com.model.HurricaneReliefSystem;
import com.model.User;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Manages the display, addition, and removal of volunteer credentials.
 * @author Olivia Casper
 */
public class MyCredentialsController {
    @FXML
    private SubpageHeaderController subpageHeaderController;

    @FXML
    private VBox credentialsContainer;

    private final HurricaneReliefSystem system =
            HurricaneReliefSystem.getInstance();

    /**
     * Initializes the credentials screen.
     */
    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("My Credentials");
        displayCredentials();
    }

    /**
     * Displays the current user's credentials.
     */
    private void displayCredentials() {
        credentialsContainer.getChildren().clear();

        User user = system.getCurrentUser();

        for (Credential credential : user.getCredentials()) {
            credentialsContainer.getChildren().add(
                    createCredentialCard(credential));
        }

        if (credentialsContainer.getChildren().isEmpty()) {
            Label empty = new Label("No credentials added.");
            empty.getStyleClass().add("credential-empty-text");
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setAlignment(Pos.CENTER);

            credentialsContainer.getChildren().add(empty);
        }
    }

    /**
     * Creates a card displaying a credential and its delete button.
     * @param credential the credential to display
     * @return the credential card
     */
    private HBox createCredentialCard(Credential credential) {
        ImageView icon = new ImageView(new Image(
                getClass().getResourceAsStream(
                        "/images/shelter/heart.png")));

        icon.setFitHeight(16);
        icon.setFitWidth(16);
        icon.setPreserveRatio(true);

        Label name = new Label(credential.toString());
        name.getStyleClass().add("credential-name");
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);

        ImageView deleteIcon = new ImageView(new Image(
                getClass().getResourceAsStream(
                        "/images/profile/delete.png")));

        deleteIcon.setFitHeight(16);
        deleteIcon.setFitWidth(16);
        deleteIcon.setPreserveRatio(true);

        Button delete = new Button();
        delete.setGraphic(deleteIcon);
        delete.setAccessibleText("Delete " + credential);
        delete.getStyleClass().add("credential-delete-button");

        delete.setOnAction(event -> {
            try {
                deleteCredential(credential);
            } catch (IOException e) {
                showError("Could not open delete credential popup.");
            }
        });

        HBox card = new HBox(6, icon, name, delete);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("credential-card");

        return card;
    }

    /**
     * Opens a popup allowing the user to add a credential.
     * @throws IOException if the popup cannot be loaded
     */
    @FXML
    private void addCredential() throws IOException {
        User user = system.getCurrentUser();

        ComboBox<Credential> credentialList = new ComboBox<>();
        credentialList.setPromptText("Select Credential");
        credentialList.setMaxWidth(Double.MAX_VALUE);
        credentialList.getStyleClass().addAll(
                "request-dropdown", "my-credential-dropdown");
        credentialList.setVisibleRowCount(5);

        for (Credential credential : Credential.values()) {
            if (!user.getCredentials().contains(credential)) {
                credentialList.getItems().add(credential);
            }
        }

        if (credentialList.getItems().isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "You already have all available credentials.")
                    .showAndWait();
            return;
        }

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("popup-cancel-button");
        cancel.setOnAction(event -> App.closePopup());

        Button add = new Button("Add");
        add.disableProperty().bind(
                credentialList.valueProperty().isNull());

        add.setOnAction(event -> {
            Credential selected = credentialList.getValue();

            if (system.addCredential(selected)) {
                saveCredentials();
                displayCredentials();
                App.closePopup();
            } else {
                showError("Could not add credential.");
            }
        });

        Label label = new Label("Credential");
        label.getStyleClass().add("form-label");

        App.showPopup("Add Credential",
                new VBox(8, label, credentialList), cancel, add);
    }

    /**
     * Opens a confirmation popup before removing a credential.
     * @param credential the credential to remove
     * @throws IOException if the popup cannot be loaded
     */
    private void deleteCredential(Credential credential)
            throws IOException {

        Label name = new Label(credential.toString());
        name.setWrapText(true);

        VBox content = new VBox(name);
        content.setAlignment(Pos.CENTER);

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("popup-cancel-button");
        cancel.setOnAction(event -> App.closePopup());

        Button delete = new Button("Delete");
        delete.setOnAction(event -> {
            if (system.removeCredential(credential)) {
                saveCredentials();
                displayCredentials();
                App.closePopup();
            } else {
                showError("Could not remove credential.");
            }
        });

        App.showPopup("Delete Credential",
                content, cancel, delete);
    }

    /**
     * Saves the updated credentials to the user data.
     */
    private void saveCredentials() {
        if (!system.getUserList().saveUsers()) {
            new Alert(Alert.AlertType.WARNING,
                    "Credentials were updated for this session, "
                    + "but could not be saved.").showAndWait();
        }
    }

    /**
     * Displays an error message.
     * @param message the error message to display
     */
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}