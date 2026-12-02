package com.controllers;


import java.util.EnumSet;

import com.model.HurricaneReliefSystem;
import com.model.Permission;
import com.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileController {
    @FXML
    private Label firstNameLabel;
    @FXML
    private Label lastNameLabel;
    @FXML
    private Label phoneNumberLabel;
    @FXML
    private Label accountTypeLabel;
    @FXML
    private Label passwordLabel;

    @FXML 
    private void initialize(){
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();
        User currentUser = checkForCurrentUser(system, system.getCurrentUser());

        firstNameLabel.setText(currentUser.getFirstName());
        lastNameLabel.setText(currentUser.getLastName());
        phoneNumberLabel.setText(currentUser.getPhoneNumber());
        passwordLabel.setText(convertPasswordString(currentUser.getPassword()));
        accountTypeLabel.setText(selectHighestPermission(currentUser.getPermissions()));

    }

    private String convertPasswordString(String password){
        String bulletPassword = ""; 
        for(int i = 0; i < password.length(); i++){
            bulletPassword += "•";
        }
        return bulletPassword;
    }

    private String selectHighestPermission(EnumSet<Permission> permissions){
        String accountType = "";
        if(permissions.contains(Permission.APP_ADMINISTRATOR)){
            accountType = "App Admin";
        } else if(permissions.contains(Permission.SHELTER_ADMIN)){
            accountType = "Shelter Admin";
        } else if(permissions.contains(Permission.VOLUNTEER)){
            accountType = "Volunteer";
        }else if(permissions.contains(Permission.REGISTERED_USER)){
            accountType = "User";
        } else {
            accountType = "Guest";
        }
        return accountType;
    }

    @FXML
    private void editFirstName() {
        // Handle edit first name action
    }

    @FXML
    private void editLastName() {
        // Handle edit last name action
    }

    @FXML
    private void editPhoneNumber() {
        // Handle edit phone number action
    }

    @FXML
    private void editPassword() {
        // Handle edit password action
    }

    @FXML
    private void addDependent() {
        // Handle add dependent action
    }

    @FXML
    private void addPet() {
        // Handle add pet action
    }

    private User checkForCurrentUser(HurricaneReliefSystem system, User user){
        User currentUser = system.getCurrentUser();
        if (currentUser == null && system.loginAsGuest()) {
            currentUser = system.getCurrentUser();
        }
        return currentUser;
    }
}
