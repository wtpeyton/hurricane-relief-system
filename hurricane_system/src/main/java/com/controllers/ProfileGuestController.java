package com.controllers;

import java.io.IOException;

import com.relief.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import com.model.HurricaneReliefSystem;

public class ProfileGuestController {
    @FXML
    private Button createAccountButton;

    @FXML
    private Button loginButton;

    @FXML
    void createAccount(ActionEvent event) throws IOException {
        logOut();
        App.setRoot("create_account");
    }

    @FXML
    void login(ActionEvent event) throws IOException {
        logOut();
        App.setRoot("login");
    }

    private void logOut() throws IOException {
        HurricaneReliefSystem.getInstance().logout();
    }
}
