package com.controllers;

import java.io.IOException;

import com.relief.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import com.model.HurricaneReliefSystem;
/**
 * 
 * ProfileGuestController handles the navigation for guest users, allowing them to create an account or log in, while ensuring that any existing user session is logged out.
 */
public class ProfileGuestController {
    @FXML
    private Button createAccountButton;

    @FXML
    private Button loginButton;
    /**
     * Logs out any existing user session and navigates to the create account screen when the create account button is clicked.
     * @param event the action event triggered by the create account button
     * @throws IOException if the create account screen cannot be loaded
     */
    @FXML
    void createAccount(ActionEvent event) throws IOException {
        logOut();
        App.setRoot("create_account");
    }
    /**
    * Logs out the current session and opens the login screen.
    *
    * @param event the action event triggered by the login button
    * @throws IOException if the login screen cannot be loaded
    */
    @FXML
    void login(ActionEvent event) throws IOException {
        logOut();
        App.setRoot("login");
    }
    /**
    * Logs out the current user session.
    *
    * @throws IOException if an input or output error occurs during logout
    */
    private void logOut() throws IOException {
        HurricaneReliefSystem.getInstance().logout();
    }
}
