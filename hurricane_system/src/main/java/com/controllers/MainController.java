package com.controllers;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

import com.model.HurricaneReliefSystem;
import com.model.Permission;
import com.model.User;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class MainController {
    private class TabState {
        private Parent currentScreen;
        private final Deque<Parent> history = new ArrayDeque<>();

        TabState(Parent initialScreen) {
            currentScreen = initialScreen;
        }

        void navigateTo(Parent screen) {
            history.push(currentScreen);
            currentScreen = screen;
        }

        void goBack() {
            if (!history.isEmpty()) {
                currentScreen = history.pop();
            }
        }

        boolean canGoBack() {
            return !history.isEmpty();
        }
    }

    private TabState homeTabState, volunteerTabState, profileTabState, currentTabState;

    @FXML
    private StackPane contentArea;

    @FXML
    private Button homeButton;

    @FXML
    private Button volunteerButton;

    @FXML
    private Button profileButton;

    @FXML
    private ImageView homeIcon;

    @FXML
    private ImageView volunteerIcon;

    @FXML
    private ImageView profileIcon;

    private final Image homeImage = new Image(
            getClass().getResource("/images/navigation/home.png").toExternalForm());
    private final Image homeSelectedImage = new Image(
            getClass().getResource("/images/navigation/home_selected.png").toExternalForm());
    private final Image volunteerImage = new Image(
            getClass().getResource("/images/navigation/user.png").toExternalForm());
    private final Image volunteerSelectedImage = new Image(
            getClass().getResource("/images/navigation/user_selected.png").toExternalForm());
    private final Image profileImage = new Image(
            getClass().getResource("/images/navigation/profile.png").toExternalForm());
    private final Image profileSelectedImage = new Image(
            getClass().getResource("/images/navigation/profile_selected.png").toExternalForm());

    @FXML
    private void initialize() throws IOException {
        App.setNavigationAction(this::navigateTo);
        App.setReplacementAction(this::replaceCurrent);
        App.setBackAction(this::goBack);
        homeTabState = new TabState(App.loadFXML("home"));
        volunteerTabState = new TabState(loadVolunteerScreen());
        profileTabState = new TabState(loadProfileScreen());
        showHome();
    }

    @FXML
    private void showHome() {
        switchToTab(homeTabState, homeButton);
    }

    @FXML
    private void showVolunteer() {
        switchToTab(volunteerTabState, volunteerButton);
    }

    @FXML
    private void showProfile() {
        switchToTab(profileTabState, profileButton);
    }

    private Parent loadVolunteerScreen() throws IOException {
        User currentUser = HurricaneReliefSystem.getInstance().getCurrentUser();
        boolean isRegistered = currentUser != null
                && currentUser.hasPermission(Permission.REGISTERED_USER);
        boolean isVolunteer = currentUser != null
                && currentUser.hasPermission(Permission.VOLUNTEER);
        
        if (isVolunteer) {
            return App.loadFXML("volunteer");
        } else if (isRegistered) {
            return App.loadFXML("volunteer_signup");
        } else {
            return App.loadFXML("volunteer_guest");
        }
    }

    private Parent loadProfileScreen() throws IOException {
        User currentUser = HurricaneReliefSystem.getInstance().getCurrentUser();
        boolean isRegistered = currentUser != null
                && currentUser.hasPermission(Permission.REGISTERED_USER);
        return App.loadFXML(isRegistered ? "profile" : "profile_guest");
    }

    private void switchToTab(TabState tabState, Button activeButton) {
        currentTabState = tabState;
        setActiveButton(activeButton);
        contentArea.getChildren().setAll(currentTabState.currentScreen);
    }

    private void setActiveButton(Button activeButton) {
        Button[] navigationButtons = {homeButton, volunteerButton, profileButton};
        for (Button button : navigationButtons) {
            button.getStyleClass().remove("nav-button-active");
        }
        activeButton.getStyleClass().add("nav-button-active");

        homeIcon.setImage(activeButton == homeButton ? homeSelectedImage : homeImage);
        volunteerIcon.setImage(activeButton == volunteerButton ? volunteerSelectedImage : volunteerImage);
        profileIcon.setImage(activeButton == profileButton ? profileSelectedImage : profileImage);
    }

    public void navigateTo(Parent screen) {
        currentTabState.navigateTo(screen);
        displayCurrentScreen();
    }

    public void replaceCurrent(Parent screen) {
        currentTabState.currentScreen = screen;
        displayCurrentScreen();
    }

    public void goBack() {
        if (!currentTabState.canGoBack()) {
            return;
        }

        currentTabState.goBack();
        displayCurrentScreen();
    }

    private void displayCurrentScreen() {
        contentArea.getChildren().setAll(currentTabState.currentScreen);
    }
}
