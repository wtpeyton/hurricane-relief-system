package com.controllers;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.model.Shelter;

public class ShelterDetailsController {
    @FXML
    private Label shelterNameLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label spaceAvailableLabel;
    @FXML
    private Label petsAllowedLabel;
    @FXML
    private Label medicalAidLabel;
    @FXML
    private Label accessibilityLabel;
    @FXML
    private Label suppliesLabel;
    
    @FXML
    private VBox directionsContainer;
    
    @FXML
    private SubpageHeaderController subpageHeaderController;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Shelter Details");
    }

    public void setShelter(Shelter shelter) { //setShelter 
        
    }
}
