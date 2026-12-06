package com.controllers;


import java.io.IOException;

import com.model.HurricaneReliefSystem;
import com.relief.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
/**
 * 
 * LoginController handles user login functionality, including toggling password visibility, validating credentials, and navigating to different screens based on user actions.
 */

public class LoginController {
    @FXML
    private Label errorLabel;

    @FXML
    private TextField phoneNumberField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private Button passwordVisibilityButton;

    @FXML
    private Button loginButton;

    /**
     * Initializes the controller by binding the visible password field to the password field, allowing for toggling between visible and hidden password input.
     */
    @FXML
    void initialize() {
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());
    }
    /**
     * Toggles password visibility while preserving the selection and caret position.
     * @param event the action event triggered by the password visibility button
     */
    @FXML
    void togglePasswordVisibility(ActionEvent event) {
        boolean showPassword = !visiblePasswordField.isVisible();
        TextField currentField = showPassword ? passwordField : visiblePasswordField;
        TextField nextField = showPassword ? visiblePasswordField : passwordField;
        int anchor = currentField.getAnchor();
        int caretPosition = currentField.getCaretPosition();

        currentField.setVisible(false);
        nextField.setVisible(true);
        passwordVisibilityButton.setText(showPassword ? "Hide" : "Show");
        passwordVisibilityButton.setAccessibleText(showPassword ? "Hide password" : "Show password");
        nextField.requestFocus();
        nextField.selectRange(anchor, caretPosition);
    }

    @FXML
    /**
     * Handles the login button click event, validating user credentials and navigating to the main screen if successful, or displaying an error message if not.
     * @param event the action event triggered by the login button
     * @throws IOException if an uncaught input or output error occurs
     */
    void login(ActionEvent event) throws IOException {
        String phoneNumber = phoneNumberField.getText();
        String password = passwordField.getText();
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();
        if(system.login(phoneNumber, password)){
            try {
                App.setRoot("main");
            } catch (IOException e) {
                system.logout(false);
                throw e;
            }
        } else {
            showError("Invalid credentials.");
        }
    }
    /**
     * Displays an error message in the error label.
     * @param message the error message to display
     */
    private void showError(String message){
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
    /**
     * Opens the create account screen.
     * @param event the action event triggered by the create account button
     * @throws IOException if the create account screen cannot be loaded
     */
    @FXML
    void createAccount(ActionEvent event) throws IOException {
        App.setRoot("create_account");
    }
    /**
     * Opens the forgot password screen.
     * @param event the action event triggered by the forgot password button
     * @throws IOException if the forgot password screen cannot be loaded
     */
    @FXML
    void continueAsGuest(ActionEvent event) throws IOException {
        App.setRoot("main");
    }

    /**
     * Opens the forgot password screen.
     * @param event the action event triggered by the forgot password button
     * @throws IOException if the forgot password screen cannot be loaded
     */
    @FXML 
    void forgotPassword(ActionEvent event) throws IOException {
        App.setRoot("forgot_password");
    }
}
