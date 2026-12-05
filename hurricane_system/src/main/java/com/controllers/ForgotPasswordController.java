package com.controllers;

import java.io.IOException;

import com.model.HurricaneReliefSystem;
import com.model.User;
import com.relief.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controller for the forgot password view, allowing users to retrieve their password using their phone number.
 */
public class ForgotPasswordController {
    @FXML 
    private TextField phoneNumberField;

    @FXML
    private Label passwordLabel;

    @FXML 
    private Label errorLabel;

    @FXML
    private Button secondaryButton;

    @FXML 
    /**
     * Handles the login button click event.
     *
     * @param event the action event triggered by the login button
     * @throws IOException if an uncaught input or output error occurs
     */
    void login(ActionEvent event) throws IOException {
        App.setRoot("login");
    }
     /**
     * Opens the create account screen.
     *
     * @param event the action event triggered by the create account button
     * @throws IOException if the create account screen cannot be loaded
     */
    @FXML 
    void createAccount(ActionEvent event) throws IOException {
        App.setRoot("create_account");
    }
    /**
     * Opens the main screen.
     *
     * @param event the action event triggered by the continue as guest button
     * @throws IOException if the main screen cannot be loaded
     */
    @FXML 
    void continueAsGuest(ActionEvent event) throws IOException {
        App.setRoot("main");
    }
    /**
    * Finds the password associated with the entered phone number and displays it, or shows an error message if no account is found.
    * @param event the action event triggered by the find password button
    * @throws IOException if an uncaught input or output error occurs
    */
    @FXML 
    void findPassword(ActionEvent event) throws IOException {
        String phoneNumber = phoneNumberField.getText();
        User user = HurricaneReliefSystem.getInstance().getUserList().findUserByPhone(phoneNumber);
        if(user == null){
            passwordLabel.setVisible(true);
            passwordLabel.setManaged(true);
            showMessage("No account found with that phone number.");
            return;
        }

        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        passwordLabel.setText("Here is your password: " + user.getPassword());
        passwordLabel.setVisible(true);
        passwordLabel.setManaged(true);

        secondaryButton.setText("Log In");
        secondaryButton.setOnAction(e -> {
            try {
                login(e);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
         
    }
    /**
     * Displays a message in the error label.
     * @param message the message to display
     */
    private void showMessage(String message){
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
