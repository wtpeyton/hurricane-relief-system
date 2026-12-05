package com.controllers;

import com.relief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
/**
 * 
 * SubpageHeaderController manages the header section of subpages in the application, allowing for dynamic title setting and navigation back to the previous screen.
 */
public class SubpageHeaderController {
    @FXML
    private Label titleLabel;
    /**
     * Sets the title of the subpage header to the specified string.
     * @param title the title to set for the subpage header
     */
    public void setTitle(String title) {
        titleLabel.setText(title);
    }
    /**
     * Navigates back to the previous screen in the application when the back button is clicked.
     */
    @FXML
    private void goBack() {
        App.goBack();
    }
}
