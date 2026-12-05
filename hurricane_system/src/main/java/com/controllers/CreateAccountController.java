package com.controllers;


import java.io.IOException;
import javafx.event.ActionEvent;
import com.relief.App;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import com.model.*;
import com.location.Address;
import com.location.MapTools;
/**
 * Controller for the create account view.
 */

public class CreateAccountController {
    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField phoneNumberField;

    @FXML
    private TextField addressField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private Button passwordVisibilityButton;

    @FXML
    private Button loginButton;

    @FXML
    void initialize() {
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());
    }
    /**
     * Toggles password visibility while preserving the selection and caret position.
     *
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
    /**
     * Creates an account using the entered information after verifying the address.
     * Attempts to save the account and sign the user in, displaying alerts if
     * account creation, saving, or sign-in fails.
     *
     * @param event the action event triggered by the create account button
     * @throws IOException if an uncaught input or output error occurs
     */
    @FXML
    void createAccount(ActionEvent event) throws IOException {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String phoneNumber = phoneNumberField.getText();
        String password = passwordField.getText();
        String addressText = addressField.getText().trim();
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();

        try {
            Address address = Address.parse(addressText);
            // Make sure the map service can find this address before creating the account
            MapTools.getInstance().getCoordinates(address);
            User user = system.createAccount(firstName, lastName, password,
                    phoneNumber, address);

            if (user == null) {
                showError("Account could not be created. Check your information and try again.");
                return;
            }

            if (!system.getUserList().saveUsers()) {
                showWarning("Your account was created for this session but could not be saved. "
                        + "It may not be available after the application closes.");
            }

            if (system.login(phoneNumber, password)) {
                App.setRoot("main");
            } else {
                showError("Account was created, but automatic sign-in failed. Please log in.");
                App.setRoot("login");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException | IllegalStateException e) {
            showError("Unable to find that address: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Location lookup was interrupted. Please try again.");
        }
    }

    /**
     * Displays an error alert with the specified message.
     *
     * @param message the error message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Could not create account");
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Displays a warning alert with the specified message.
     *
     * @param message the warning message to display
     */
    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText("Account created but not saved");
        alert.setContentText(message);
        alert.showAndWait();
    }
    /**
    * Handles the login button click event.
    *
    * @param event the action event triggered by the login button
    * @throws IOException if an uncaught input or output error occurs
    */
    @FXML
    void login(ActionEvent event) throws IOException {
        App.setRoot("login");
    }

    /**
     * Handles the continue as guest button click event.
     *
     * @param event the action event triggered by the continue as guest button
     * @throws IOException if an uncaught input or output error occurs
     */
    @FXML
    void continueAsGuest(ActionEvent event) throws IOException {
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();

        if(system.loginAsGuest())
            App.setRoot("main");
    }
}
