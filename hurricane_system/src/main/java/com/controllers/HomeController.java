package com.controllers;


import java.io.IOException;
import com.relief.App;
import com.model.HurricaneReliefSystem;
import com.model.Permission;
import com.model.Request;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;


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
        App.showShelterMap();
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
        myRequestsContainer.sceneProperty().addListener(
        (observable, oldScene, newScene) -> {
        if (newScene != null) {
            loadMyRequests(system);
        }
        }   
        );
    }

    private User checkForCurrentUser(HurricaneReliefSystem system, User user){
        User currentUser = system.getCurrentUser();
        if (currentUser == null && system.loginAsGuest()) {
            currentUser = system.getCurrentUser();
        }
        return currentUser;
    }

    private void loadMyRequests(HurricaneReliefSystem system) {
        myRequestsContainer.getChildren().clear();

        for (Request request : system.findMyRequests()) {
            Button requestButton = new Button(
            request.getDescription() + "\nStatus: " + request.getStatus());
            requestButton.setMaxWidth(Double.MAX_VALUE);
            requestButton.setWrapText(true);

            requestButton.setOnAction(event -> {
            try {
                App.showRequest(request, false);
            } catch (IOException e) {
                new Alert(Alert.AlertType.ERROR,
                    "Could not open request.").showAndWait();
            }
            });

            myRequestsContainer.getChildren().add(requestButton);
    }
    }
}
