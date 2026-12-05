package com.controllers;

import javafx.fxml.FXML;
/**
 * Controller for the completed requests view, extending the AvailableRequestsController to display completed requests.
 */
public class CompletedRequestsController extends AvailableRequestsController {
    @FXML
    @Override
    protected void initialize() {
        subpageHeaderController.setTitle("Completed Requests");

        requestsContainer.getChildren().clear();
        addRequestCard("Evacuation Assistance", "3.1 miles",
                "789 Pine Avenue", "7");
        addRequestCard("Community Cleanup", "4.8 miles",
                "321 Main Street", "1");
    }
}
