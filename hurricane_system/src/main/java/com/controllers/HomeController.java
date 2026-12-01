package com.controllers;


import java.io.IOException;
import com.relief.App;
import com.model.Hurricane;
import com.model.HurricaneReliefSystem;
import com.model.Permission;
import com.model.Request;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;


public class HomeController {
    @FXML
    private Label greetingLabel;

    @FXML
    private VBox myRequestsContainer;

    @FXML
    private VBox singleRequestContainer;

    @FXML
    private void requestHelp() throws IOException {
        App.navigateTo("request_help");
    }

    @FXML
    private void findShelters() throws IOException {
        App.navigateTo("find_shelter");
    }

    @FXML
    private void initialize() {
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();
        User currentUser = checkForCurrentUser(HurricaneReliefSystem.getInstance(),system.getCurrentUser());

        if (currentUser == null || !currentUser.hasPermission(Permission.REGISTERED_USER)) {
            greetingLabel.setText("Hello, Guest");
            return;
        }

        String firstName = currentUser.getFirstName();
        greetingLabel.setText("Hello, " + (firstName.isBlank() ? "User" : firstName));
        
        loadMyRequests(system);
    }

    private User checkForCurrentUser(HurricaneReliefSystem system, User user){
        User currentUser = system.getCurrentUser();
        if (currentUser == null && system.loginAsGuest()) {
            currentUser = system.getCurrentUser();
        }
        return currentUser;
    }

    private void loadMyRequests(HurricaneReliefSystem system) {
        // Implement logic to load and display the user's requests in myRequestsContainer
        for (Request request : system.findMyRequests()) {
            
        }
        
        

    }

    /**
     * Opens the shelter map.
     */
    @FXML
    private void openMap() throws IOException {
        App.showShelterMap();
    }
}
