package com.controllers;

import java.util.Arrays;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class PopupController {
    @FXML
    private Label titleLabel;

    @FXML
    private StackPane contentContainer;

    @FXML
    private HBox buttonContainer;

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setContent(Parent content) {
        contentContainer.getChildren().setAll(content);
    }

    public void setButtons(Button... buttons) {
        buttonContainer.getChildren().setAll(Arrays.asList(buttons));
    }
}
