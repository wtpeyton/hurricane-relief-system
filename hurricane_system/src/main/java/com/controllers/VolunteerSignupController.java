package com.controllers;

import java.io.IOException;
import java.util.EnumSet;
import java.util.stream.Collectors;

import com.model.Credential;
import com.model.HurricaneReliefSystem;
import com.relief.App;
import javafx.scene.control.Alert;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;

public class VolunteerSignupController {
    @FXML
    private CheckBox hasMedicalCredentialsCheckBox;

    @FXML
    private Label credentialsLabel;

    @FXML
    private MenuButton credentialMenu;

    @FXML
    private void initialize() {
        credentialsLabel.visibleProperty().bind(hasMedicalCredentialsCheckBox.selectedProperty());
        credentialsLabel.managedProperty().bind(hasMedicalCredentialsCheckBox.selectedProperty());
        credentialMenu.visibleProperty().bind(hasMedicalCredentialsCheckBox.selectedProperty());
        credentialMenu.managedProperty().bind(hasMedicalCredentialsCheckBox.selectedProperty());
        hasMedicalCredentialsCheckBox.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (!isSelected) {
                credentialMenu.getItems().forEach(item -> ((CheckMenuItem) item).setSelected(false));
                updateCategoryMenuText();
            }
        });

        for (Credential credential : Credential.values()) {
            CheckMenuItem item = new CheckMenuItem(credential.toString());
            item.setUserData(credential);
            item.setOnAction(event -> updateCategoryMenuText());
            credentialMenu.getItems().add(item);
        }
    }

    private void updateCategoryMenuText() {
        String selectedNames = credentialMenu.getItems().stream()
            .filter(item -> ((CheckMenuItem) item).isSelected())
            .map(item -> item.getText())
            .collect(Collectors.joining(", "));
        credentialMenu.setText(selectedNames.isEmpty() ? "Select credentials" : selectedNames);
        // Updates the dropdown placeholder color
        if (selectedNames.isEmpty()) {
            if (!credentialMenu.getStyleClass().contains("placeholder")) {
                credentialMenu.getStyleClass().add("placeholder");
            }
        } else {
            credentialMenu.getStyleClass().remove("placeholder");
        }
    }

    @FXML
    private void registerAsVolunteer() throws IOException {
        EnumSet<Credential> selectedTypes = EnumSet.noneOf(Credential.class);
        credentialMenu.getItems().forEach(item -> {
            CheckMenuItem categoryItem = (CheckMenuItem) item;
            if (categoryItem.isSelected()) {
                selectedTypes.add((Credential) categoryItem.getUserData());
            }
        });
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();
        if (!system.becomeVolunteer()) {
            new Alert(Alert.AlertType.ERROR, "Could not register as a volunteer.").showAndWait();
            return;
        }
        for (Credential credential : selectedTypes) {
            system.addCredential(credential);
        }
        if (!system.getUserList().saveUsers()) {
            new Alert(Alert.AlertType.WARNING,
            "Volunteer registration succeeded for this session, "
            + "but could not be saved.").showAndWait();
        }
        App.setRoot("main");
    }
}
