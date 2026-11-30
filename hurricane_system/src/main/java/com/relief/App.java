package com.relief;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import com.controllers.MapController;
import com.location.Address;
import com.model.HurricaneReliefSystem;
import com.model.Shelter;
import java.util.ArrayList;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("map_view.fxml")
        );

        Parent root = loader.load();
        MapController controller = loader.getController();

        Address userAddress = new Address(
                "1 Vendue Range",
                "Charleston",
                "SC",
                "29401"
        );

        Address[] addresses = {
                new Address(
                        "1 Vendue Range",
                        "Charleston",
                        "SC",
                        "29401"
                ),

                new Address(
                        "2950 Carner Avenue",
                        "North Charleston",
                        "SC",
                        "29405"
                ),

                new Address(
                        "3841 Leeds Avenue",
                        "North Charleston",
                        "SC",
                        "29405"
                ),

                new Address(
                        "3625 Ashley Phosphate Road",
                        "North Charleston",
                        "SC",
                        "29418"
                )
        };

        scene = new Scene(root, 900, 650);

        stage.setScene(scene);
        stage.show();

        //controller.showAddressOnMap(userAddress);
        //controller.showAddressesOnMap(addresses);

        controller.showRouteOnMap(userAddress, addresses[1]);
    }

    //public void start(Stage stage) throws IOException {
        //scene = new Scene(loadFXML("loading"), 300, 600);
        //stage.setScene(scene);
        //stage.show();
    //}

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }


    /**
     * Opens the map and displays all shelter locations.
     */
    public static void showShelterMap() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/com/relief/map.html")
        );

        Parent root = loader.load();
        MapController controller = loader.getController();

        scene.setRoot(root);

        ArrayList<Address> addresses = new ArrayList<>();

        for (Shelter shelter : HurricaneReliefSystem.getInstance().getShelterList()) {
            if (shelter.getLocation() != null) {
                addresses.add(shelter.getLocation());
            }
        }

        if (!addresses.isEmpty()) {
            controller.showAddressesOnMap(
                    addresses.toArray(new Address[0])
            );
        }
    }

    public static void main(String[] args) {
        launch();
    }

}
