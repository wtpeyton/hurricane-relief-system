package com.controllers;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import com.model.*;
import com.relief.App;

import java.util.ArrayList;

import com.location.Address;

public class FindShelterController {
    @FXML
    private SubpageHeaderController subpageHeaderController;
    @FXML
    private TextField searchField;

    @FXML
    private VBox sheltersContainer;

    @FXML
    private Button viewTestShelterButton;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Find Shelter");
        // Initialize the controller, e.g., set up listeners for the search field
    }

    @FXML
    private void handleViewTestShelter() throws IOException {
        Address testAddress = new Address("123 Test St", "Test City", "TX", "12345");
        Shelter testShelter = new Shelter("Test Shelter", testAddress, 100, true, new ArrayList<>(), MedicalService.HIGH_SERVICE, true, Accessibility.VERY_ACCESSIBLE, new User(), new ArrayList<>(), new ArrayList<>());
        App.showShelterDetails(testShelter);
    }
}
