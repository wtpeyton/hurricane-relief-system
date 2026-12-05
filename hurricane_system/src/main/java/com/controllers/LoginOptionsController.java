package com.controllers;

import java.io.IOException;

import com.relief.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
/**
 * 
 * LoginOptionsController handles the navigation between login, create account, and guest access screens in the application.
 */
public class LoginOptionsController {
    @FXML
    private Button createAccountButton;

    @FXML
    private Button loginButton;

    @FXML
    private Button continueAsGuestButton;
    /**
    * Navigates to the create account screen when the create account button is clicked.
    * @param event the action event triggered by the create account button
    * @throws IOException if the create account screen cannot be loaded
    */
    @FXML
    void createAccount(ActionEvent event) throws IOException {
        App.setRoot("create_account");
    }
    /**
     * Navigates to the login screen when the login button is clicked.
     * @param event the action event triggered by the login button
     * @throws IOException if the login screen cannot be loaded
     */
    @FXML
    void login(ActionEvent event) throws IOException {
        App.setRoot("login");
    }
    /**
     * Navigates to the main screen as a guest when the continue as guest button is clicked.
     * @param event the action event triggered by the continue as guest button
     * @throws IOException if the main screen cannot be loaded
     */
    @FXML
    void continueAsGuest(ActionEvent event) throws IOException {
        App.setRoot("main");
    }
}
