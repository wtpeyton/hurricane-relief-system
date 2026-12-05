package com.controllers;

import java.util.Arrays;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
/**
 * 
 * PopupController manages the display of popup dialogs in the application, allowing for dynamic content and button configurations.
 */
public class PopupController {
    @FXML
    private Label titleLabel;

    @FXML
    private StackPane contentContainer;

    @FXML
    private HBox buttonContainer;

    /**
     * Sets the title of the popup dialog.
     * @param title the title to set
     */
    public void setTitle(String title) {
        titleLabel.setText(title);
    }
    /**
     * Sets the content of the popup dialog to the specified Parent node.
     * @param content the Parent node to display as the content of the popup
     */
    public void setContent(Parent content) {
        contentContainer.getChildren().setAll(content);
    }
    /**
     * Sets the buttons of the popup dialog to the specified Button nodes.
     * @param buttons the Button nodes to display in the popup
     */
    public void setButtons(Button... buttons) {
        buttonContainer.getChildren().setAll(Arrays.asList(buttons));
    }
}
