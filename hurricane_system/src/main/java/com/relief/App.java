package com.relief;

import com.controllers.ShelterDetailsController;
import com.controllers.MapController;
import com.controllers.RequestController;
import com.controllers.RequestVolunteerController;
import com.controllers.PopupController;

import com.model.Shelter;
import com.model.Request;
import com.model.HurricaneReliefSystem;
import com.location.Address;

import javafx.scene.control.Button;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * JavaFX App
 */
public class App extends Application {

    private static final StackPane appRoot = new StackPane();

    private static Scene scene;
    private static Consumer<Parent> navigationAction;
    private static Consumer<Parent> replacementAction;
    private static Runnable backAction;
    private static Parent popupOverlay;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(appRoot, 300, 600);
        scene.getStylesheets().add(getResource("styles.css").toExternalForm());
        appRoot.getChildren().add(loadFXML("loading"));
        stage.setScene(scene);
        stage.show();
    }

    private static URL getResource(String resourcePath) throws IOException {
        URL resource = App.class.getResource(resourcePath);
        if (resource == null) {
            throw new IOException("Can't find resource: " + resourcePath);
        }
        return resource;
    }

    public static void setRoot(String fxml) throws IOException {
        if (!"main".equals(fxml)) {
            navigationAction = null;
            backAction = null;
        }
        popupOverlay = null;
        appRoot.getChildren().setAll(loadFXML(fxml));
    }

    public static void setNavigationAction(Consumer<Parent> action) {
        navigationAction = action;
    }

    public static void setBackAction(Runnable action) {
        backAction = action;
    }

    public static void navigateTo(Parent screen) {
        if (navigationAction == null) {
            throw new IllegalStateException("No navigation action set.");
        }
        navigationAction.accept(screen);
    }

    public static void replaceCurrent(Parent screen) throws IOException {
        if (replacementAction == null) {
            throw new IllegalStateException("No replacement action set.");
        }
        replacementAction.accept(screen);
    }

    public static void setReplacementAction(Consumer<Parent> action) {
        replacementAction = action;
    }

    public static void navigateTo(String fxml) throws IOException {
        navigateTo(loadFXML(fxml));
    }

    public static void goBack() {
        if (backAction == null) {
            throw new IllegalStateException("No back action set.");
        }
        backAction.run();
    }

    public static void showRequest(Request request, boolean submitted) throws IOException {
        FXMLLoader loader = createLoader("request");
        Parent screen = loader.load();

        RequestController requestController = loader.getController();
        requestController.setRequest(request);

        if (submitted) {
            replaceCurrent(screen);
            requestController.showSubmittedPopup();
        } else {
            navigateTo(screen);
        }
    }

    public static void showVolunteerRequest(Request request) throws IOException {
        FXMLLoader loader = createLoader("request_volunteer");
        Parent screen = loader.load();

        RequestVolunteerController requestController = loader.getController();
        requestController.setRequest(request);

        navigateTo(screen);
    }

    public static void showShelterDetails(Shelter shelter) throws IOException {
        FXMLLoader loader = createLoader("shelter_details");
        Parent screen = loader.load();

        ShelterDetailsController shelterDetailsController = loader.getController();
        shelterDetailsController.setShelter(shelter);

        navigateTo(screen);
    }

    public static void showPopup(String title, Parent content, Button... buttons) throws IOException {
        FXMLLoader loader = createLoader("popup");
        Parent screen = loader.load();

        PopupController popupController = loader.getController();
        if (popupController == null) {
            throw new IllegalStateException("popup.fxml does not define a PopupController.");
        }
        popupController.setTitle(title);
        popupController.setContent(content);
        popupController.setButtons(buttons);

        closePopup();
        popupOverlay = screen;
        appRoot.getChildren().add(screen);
    }

    public static void closePopup() {
        if (popupOverlay != null) {
            appRoot.getChildren().remove(popupOverlay);
            popupOverlay = null;
        }
    }

    public static FXMLLoader createLoader(String fxml) throws IOException {
        var resource = App.class.getResource(fxml + ".fxml");
        if (resource == null) {
            throw new IOException("Can't find FXML: " + fxml + ".fxml");
        }
        return new FXMLLoader(resource);
    }

    public static Parent loadFXML(String fxml) throws IOException {
        return createLoader(fxml).load();
    }

    /**
     * Opens the map and displays all shelter locations.
     * @throws IOException if the map screen cannot be loaded
     */
    public static void showShelterMap() throws IOException {
        FXMLLoader loader = createLoader("map_view");
        Parent screen = loader.load();

        MapController controller = loader.getController();

        ArrayList<Address> addresses = new ArrayList<>();

        for (Shelter shelter : HurricaneReliefSystem.getInstance().getShelterList()) {
            if (shelter.getLocation() != null) {
                addresses.add(shelter.getLocation());
            }
        }

        navigateTo(screen);

        if (!addresses.isEmpty()) {
            controller.showAddressesOnMap(
                    addresses.toArray(new Address[0])
            );
        }
    }
    /**
     * Opens the map and displays all shelter locations.
     */
    public static void replaceWithShelterMap() throws IOException {
        FXMLLoader loader = createLoader("map_view");
        Parent screen = loader.load();

        MapController controller = loader.getController();

        ArrayList<Address> addresses = new ArrayList<>();

        for (Shelter shelter : HurricaneReliefSystem.getInstance().getShelterList()) {
            if (shelter.getLocation() != null) {
                addresses.add(shelter.getLocation());
            }
        }

        replaceCurrent(screen);

        if (!addresses.isEmpty()) {
            controller.showAddressesOnMap(
                    addresses.toArray(new Address[0])
            );
        }
    }
    @Override
    public void stop() {
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();

        if (system.getCurrentUser() != null) {
        system.logout();
        }
    }
    public static void main(String[] args) {
        launch();
    }
}