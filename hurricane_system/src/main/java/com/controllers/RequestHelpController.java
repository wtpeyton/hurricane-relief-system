package com.controllers;

import java.io.IOException;
import java.util.EnumSet;
import java.util.stream.Collectors;

import com.model.Request;
import com.model.RequestType;
import com.location.Address;
import com.relief.App;
import com.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.MenuButton;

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

        // Test request
        // Implement actual logic later
        Request request = new Request(selectedTypes, new User(),
            false, new Address("123 Street St.", "City", "State", "12345"), "desc");
        App.showRequest(request, true);
    }
}
