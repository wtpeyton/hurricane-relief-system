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
/**
 * 
 * MainController manages the navigation and state of the main application view, including the home, volunteer, and profile tabs.
 */
public class MainController {
    private class TabState {
        private Parent currentScreen;
        private final Deque<Parent> history = new ArrayDeque<>();
        /**
         * Initializes a new TabState with the specified initial screen.
         * @param initialScreen the initial screen to display for this tab
         */
        TabState(Parent initialScreen) {
            currentScreen = initialScreen;
        }
        /**
         * Navigates to a new screen within the tab, saving the current screen to the history stack.
         * @param screen the new screen to navigate to
         */
        void navigateTo(Parent screen) {
            history.push(currentScreen);
            currentScreen = screen;
        }
        /**
         * Navigates back to the previous screen in the history stack.
         */
        void goBack() {
            if (!history.isEmpty()) {
                currentScreen = history.pop();
            }
        }
        /**
         * Checks if there are previous screens in the history stack to navigate back to.
         * @return true if there are previous screens, false otherwise
         */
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
    /**
     * Initializes the main controller, setting up navigation actions and loading the initial screens for each tab.
     * @throws IOException if an uncaught input or output error occurs
     */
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
    /**
     * Loads the appropriate volunteer screen based on the current user's permissions.
     * @return the Parent node representing the volunteer screen
     * @throws IOException if an uncaught input or output error occurs
     */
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
    /**
     * Loads the appropriate profile screen based on the current user's permissions.
     * @return the Parent node representing the profile screen
     * @throws IOException if an uncaught input or output error occurs
     */
    private Parent loadProfileScreen() throws IOException {
        User currentUser = HurricaneReliefSystem.getInstance().getCurrentUser();
        boolean isRegistered = currentUser != null
                && currentUser.hasPermission(Permission.REGISTERED_USER);
        return App.loadFXML(isRegistered ? "profile" : "profile_guest");
    }
    /**
     * Switches to the specified tab state and updates the active button and content area accordingly.
     * @param tabState the TabState to switch to
     * @param activeButton the Button corresponding to the active tab
     */
    private void switchToTab(TabState tabState, Button activeButton) {
        currentTabState = tabState;
        setActiveButton(activeButton);
        contentArea.getChildren().setAll(currentTabState.currentScreen);
    }
    /**
     * Sets the specified button as active, updating its style and the corresponding icon images for all navigation buttons.
     * @param activeButton the Button to set as active
     */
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
    /**
     * Navigates to the specified screen within the current tab, saving the current screen to the history stack.
     * @param screen the new screen to navigate to
     */
    public void navigateTo(Parent screen) {
        currentTabState.navigateTo(screen);
        displayCurrentScreen();
    }
    /**
     * Replaces the current screen in the current tab with the specified screen, without saving the current screen to the history stack.
     * @param screen the new screen to display
     */
    public void replaceCurrent(Parent screen) {
        currentTabState.currentScreen = screen;
        displayCurrentScreen();
    }

    /**
     * Navigates back to the previous screen in the current tab, if possible.
     */
    public void goBack() {
        if (!currentTabState.canGoBack()) {
            return;
        }

        currentTabState.goBack();
        displayCurrentScreen();
    }
    /**
     * Displays the current screen of the active tab in the content area.
     */
    private void displayCurrentScreen() {
        contentArea.getChildren().setAll(currentTabState.currentScreen);
    }
}
