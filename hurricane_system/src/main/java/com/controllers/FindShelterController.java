package com.controllers;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.location.MapTools;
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
    private VBox singleShelter;
    @FXML
    private Button viewTestShelterButton;

    @FXML
    private void initialize() {
        subpageHeaderController.setTitle("Find Shelter");
        for (Shelter  shelter : HurricaneReliefSystem.getInstance().findNearbyShelters()) {
            VBox item = new VBox(HurricaneReliefSystem.getInstance().findNearbyShelters().size());
            try {
                System.out.println(shelter.getName());
                
                item.getChildren().addAll(
                    new Label(shelter.getName()), //Shelter Name
                    new Label(shelter.getLocation().toString()), //Shelter Address
                    new Label(String.valueOf(MapTools.getInstance().getDrivingTime(shelter.getLocation(), HurricaneReliefSystem.getInstance().getCurrentUser().getLocation()))),
                    new Label(shelter.getMedicalService().toString()), //Shelter Distance??
                    new Label(shelter.getPets().toString()) //Shelter Current Occupancy 
                        );
            } catch (IOException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            } catch (NullPointerException e) {
                e.printStackTrace();
                System.out.println("Its a Null Pointer Exeception");
            }

            sheltersContainer.getChildren().add(item);
        }
    }

    @FXML
    private void handleViewTestShelter() throws IOException {
        Address testAddress = new Address("123 Test St", "Test City", "TX", "12345");
        Shelter testShelter = new Shelter("Test Shelter", testAddress, 100, true, new ArrayList<>(), MedicalService.HIGH_SERVICE, true, Accessibility.VERY_ACCESSIBLE, new User(), new ArrayList<>(), new ArrayList<>());
        App.showShelterDetails(testShelter);
    }

    /**
     * Switches to the shelter map view.
     * @throws IOException if the screen cannot be loaded
     */
    @FXML
    private void showMapView() throws IOException {
        App.replaceWithShelterMap();
    }
}
