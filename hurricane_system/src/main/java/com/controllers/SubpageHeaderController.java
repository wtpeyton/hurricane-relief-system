package com.controllers;

import com.relief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class SubpageHeaderController {
    @FXML
    private Label titleLabel;

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    @FXML
    private void goBack() {
        App.goBack();
    }
}
