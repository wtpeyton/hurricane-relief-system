package com.controllers;

import java.io.IOException;

import com.relief.App;

public class VolunteerController {
    public void showAvailableRequests() throws IOException {
        App.navigateTo("available_requests");
    }

    public void findShelters() throws IOException {
        App.navigateTo("find_shelters");
    }

    public void viewCompletedRequests() throws IOException {
        App.navigateTo("completed_requests");
    }
}
