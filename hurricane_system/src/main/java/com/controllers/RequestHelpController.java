package com.controllers;

import java.io.IOException;
import java.util.EnumSet;
import java.util.stream.Collectors;

import com.model.Request;
import com.model.RequestType;
import com.location.Address;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.MenuButton;

import com.model.HurricaneReliefSystem;
import javafx.scene.control.Alert;

public class RequestHelpController {
    @FXML
    private SubpageHeaderController subpageHeaderController;

    @FXML
    private javafx.scene.control.ComboBox<String> typeDropdown;
    @FXML
    private javafx.scene.control.TextField addressField;
    @FXML
    private MenuButton categoryMenu;
    @FXML
    private javafx.scene.control.TextArea descriptionField;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Request Help");

        typeDropdown.getItems().addAll("For Myself", "For Someone Else");

        for (RequestType requestType : RequestType.values()) {
            CheckMenuItem item = new CheckMenuItem(requestType.toString());
            item.setUserData(requestType);
            item.setOnAction(event -> updateCategoryMenuText());
            categoryMenu.getItems().add(item);
        }

        // Sets the placeholder color until a type is selected
        if (typeDropdown.getValue() == null) {
            typeDropdown.getStyleClass().add("placeholder");
        }

        typeDropdown.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                typeDropdown.getStyleClass().add("placeholder");
            } else {
                typeDropdown.getStyleClass().remove("placeholder");
            }
        });
    }

    private void updateCategoryMenuText() {
        String selectedNames = categoryMenu.getItems().stream()
            .filter(item -> ((CheckMenuItem) item).isSelected())
            .map(item -> item.getText())
            .collect(Collectors.joining(", "));
        categoryMenu.setText(selectedNames.isEmpty() ? "Select categories" : selectedNames);
    }

    @FXML
    private void submitRequest() throws IOException {
        EnumSet<RequestType> selectedTypes = EnumSet.noneOf(RequestType.class);
        categoryMenu.getItems().forEach(item -> {
            CheckMenuItem categoryItem = (CheckMenuItem) item;
            if (categoryItem.isSelected()) {
                selectedTypes.add((RequestType) categoryItem.getUserData());
            }
        });
        Address address;
        try {
            address = Address.parse(addressField.getText());
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            return;
        }
        boolean forSomeoneElse = "For Someone Else".equals(typeDropdown.getValue());
        Request request = HurricaneReliefSystem.getInstance()
        .submitReliefRequest(selectedTypes, forSomeoneElse, address, descriptionField.getText());
        
        if (request == null) {
            new Alert(Alert.AlertType.ERROR, "Failed to submit request. Please try again.").showAndWait();
            return;
        }
        App.showRequest(request, true);
    }

}
