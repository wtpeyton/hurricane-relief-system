package com.controllers;

import java.io.IOException;
import java.util.Locale;

import com.location.Address;
import com.location.MapTools;

import javafx.concurrent.Task;
import javafx.scene.control.Label;

final class DistanceLabelUpdater {
    private DistanceLabelUpdater() {
    }

    static void update(Label distanceLabel, Address start, Address end) {
        distanceLabel.setText("Distance unavailable");
        distanceLabel.setVisible(true);
        distanceLabel.setManaged(true);

        if (start == null || end == null) {
            return;
        }

        distanceLabel.setText("Calculating...");

        Task<Double> task = new Task<>() {
            @Override
            protected Double call() throws IOException, InterruptedException {
                return MapTools.getInstance().getDrivingDistance(start, end);
            }
        };
        task.setOnSucceeded(event -> distanceLabel.setText(
                String.format(Locale.US, "%.1f miles", task.getValue())));
        task.setOnFailed(event -> {
            distanceLabel.setText("Distance unavailable");
            System.err.println("Could not calculate distance: "
                    + task.getException().getMessage());
        });

        Thread thread = new Thread(task, "card-distance");
        thread.setDaemon(true);
        thread.start();
    }
}
