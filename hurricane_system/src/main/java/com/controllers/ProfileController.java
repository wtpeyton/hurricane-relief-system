package com.controllers;


import java.io.IOException;
import java.util.EnumSet;

import com.model.Credential;
import com.model.HurricaneReliefSystem;
import com.model.Permission;
import com.model.Person;
import com.model.Pet;
import com.model.PetType;
import com.model.User;
import com.model.UserList;
import com.location.Address;
import com.relief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
/**
 * 
 * ProfileController manages the user's profile view, allowing users to view and edit their personal information, dependents, pets, and volunteer credentials.
 */
public class ProfileController {
    @FXML
    private Label firstNameLabel;
    @FXML
    private Label lastNameLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label phoneNumberLabel;
    @FXML
    private Label accountTypeLabel;
    @FXML
    private Label passwordLabel;
    @FXML 
    private HBox dependentsBox;
    @FXML 
    private HBox petsBox;
    @FXML 
    private Button dependentsButton;
    @FXML 
    private Button addDependentButton;
    @FXML 
    private Button addPetButton;
    
    @FXML
    private HBox volunteerProfileActions;

    @FXML 
    /**
    * Initializes the profile labels with the current user's information
    * and shows volunteer actions when the user has a volunteer permission.
    */
    private void initialize(){
        HurricaneReliefSystem system = HurricaneReliefSystem.getInstance();
        User currentUser = checkForCurrentUser(system, system.getCurrentUser());

        firstNameLabel.setText(currentUser.getFirstName());
        lastNameLabel.setText(currentUser.getLastName());
        addressLabel.setText(currentUser.getLocation() != null ? currentUser.getLocation().toString() : "");
        phoneNumberLabel.setText(currentUser.getPhoneNumber());
        passwordLabel.setText(convertPasswordString(currentUser.getPassword()));
        accountTypeLabel.setText(selectHighestPermission(currentUser.getPermissions()));

        boolean isVolunteer = currentUser.getPermissions().contains(Permission.VOLUNTEER)
                || currentUser.getPermissions().contains(Permission.MEDICAL_VOLUNTEER)
                || currentUser.getPermissions().contains(
                        Permission.EMERGENCY_RESPONSE_PROFESSIONAL);
        volunteerProfileActions.setVisible(isVolunteer);
        volunteerProfileActions.setManaged(isVolunteer);
    }
    /**
    * Masks a password with one bullet character per character in the password.
    *
    * @param password the password to mask
    * @return the masked password
    */
    private String convertPasswordString(String password){
        String bulletPassword = ""; 
        for(int i = 0; i < password.length(); i++){
            bulletPassword += "•";
        }
        return bulletPassword;
    }
    /**
     * Selects the highest permission level from the given set of permissions and returns a corresponding account type string.
     * @param permissions the set of permissions to evaluate
     * @return a string representing the highest account type based on the permissions
     */
    private String selectHighestPermission(EnumSet<Permission> permissions){
        String accountType = "";
        if(permissions.contains(Permission.APP_ADMINISTRATOR)){
            accountType = "App Admin";
        } else if(permissions.contains(Permission.SHELTER_ADMIN)){
            accountType = "Shelter Admin";
        } else if(permissions.contains(Permission.VOLUNTEER)){
            accountType = "Volunteer";
        }else if(permissions.contains(Permission.REGISTERED_USER)){
            accountType = "User";
        } else {
            accountType = "Guest";
        }
        return accountType;
    }

    /**
    * Opens a popup to edit the current user's first name and updates
    * the profile label when saved.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void editFirstName() throws IOException {
        // Handle edit first name action
        TextField field = new TextField(firstNameLabel.getText());

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            UserList userList = HurricaneReliefSystem.getInstance().getUserList();
            if (userList.updateFirstName(user, field.getText())) {
                firstNameLabel.setText(field.getText());
                App.closePopup();
            }
        });
        App.showPopup("Edit First Name", new VBox(8, new Label("First name"), field), cancel, save);
    }
   /**
    * Opens a popup to edit the current user's last name and updates
    * the profile label when saved.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void editLastName() throws IOException{
        // Handle edit last name action
        TextField field = new TextField(lastNameLabel.getText());

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            UserList userList = HurricaneReliefSystem.getInstance().getUserList();
            if (userList.updateLastName(user, field.getText())) {
                lastNameLabel.setText(field.getText());
                App.closePopup();
            }
        });
        App.showPopup("Edit Last Name", new VBox(8, new Label("Last name"), field), cancel, save);
    }

    /**
    * Opens a popup to edit the current user's phone number and updates
    * the profile label when saved.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void editAddress() throws IOException{
        TextField field = new TextField(addressLabel.getText());

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            UserList userList = HurricaneReliefSystem.getInstance().getUserList();
            try {
                Address newAddress = Address.parse(field.getText());
                if (userList.updateAddress(user, newAddress)) {
                    addressLabel.setText(field.getText());
                    App.closePopup();
                }
            } catch (IllegalArgumentException ex) {
                
            }
        });
        App.showPopup("Edit Address", new VBox(8, new Label("Address"), field), cancel, save);
    }

    @FXML
    private void editPhoneNumber() throws IOException{
        // Handle edit phone number action
        TextField field = new TextField(phoneNumberLabel.getText());

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            UserList userList = HurricaneReliefSystem.getInstance().getUserList();
            if (userList.updatePhoneNumber(user, field.getText())) {
                phoneNumberLabel.setText(field.getText());
                App.closePopup();
            }
        });
        App.showPopup("Edit Phone Number", new VBox(8, new Label("Phone Number"), field), cancel, save);
    }
    /**
    * Opens a popup to edit the current user's password and updates
    * the masked password label when saved.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void editPassword() throws IOException{
        // Handle edit password action
        TextField field = new TextField(HurricaneReliefSystem.getInstance().getCurrentUser().getPassword());

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            UserList userList = HurricaneReliefSystem.getInstance().getUserList();
            if (userList.updatePassword(user, field.getText())) {
                passwordLabel.setText(convertPasswordString(field.getText()));
                App.closePopup();
            }
        });
        App.showPopup("Edit Password", new VBox(8, new Label("Password"), field), cancel, save);
    }
    /**
    * Opens a popup to enter a dependent's name and age, then adds the
    * saved dependent to the current user and displays their card.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void addDependent() throws IOException {
        // Handle add dependent action
        TextField nameField = new TextField();
        TextField ageField = new TextField();

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            Person dependent = new Person(nameField.getText(), Integer.parseInt(ageField.getText()));
            user.addDependent(dependent);
            addPersonCard(dependentsBox, addDependentButton, dependent);
            App.closePopup();
        });
        App.showPopup("Add Dependents", new VBox(8, new Label("Name"), nameField, new Label("Age"), ageField), cancel, save);
    }
    /**
    * Opens a popup to enter a pet's name and type, then adds the
    * saved pet to the current user and displays its card.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void addPet() throws IOException {
        // Handle add dependent action
        TextField nameField = new TextField();
        ComboBox<PetType> typeList = new ComboBox<>();
        typeList.getItems().addAll(PetType.values());
        typeList.setPromptText("Select Pet Type");
        typeList.setMaxWidth(Double.MAX_VALUE);
        typeList.getStyleClass().addAll("request-dropdown", "pet-type-dropdown");

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> App.closePopup());

        Button save = new Button("Save");
        save.setOnAction(e -> {
            User user = HurricaneReliefSystem.getInstance().getCurrentUser();
            Pet dependent = new Pet(nameField.getText(), typeList.getValue());
            user.addPet(dependent);
            addPersonCard(petsBox, addPetButton, dependent);
            App.closePopup();
        });
        App.showPopup("Add Pets", new VBox(8, new Label("Name"), nameField, new Label("Pet Type"), typeList), cancel, save);
    }

        /**
         * Creates a card displaying a dependent or pet.
         * @param box the container displaying the cards
         * @param addButton the button used to add a person or pet
         * @param person the person or pet being displayed
         */
        private void addPersonCard(HBox box, Button addButton, Person person) {
            Image image = new Image(getClass().getResourceAsStream("/images/profile/Profile.png"));

            ImageView icon = new ImageView(image);
            icon.setFitHeight(18);
            icon.setFitWidth(18);
            icon.setPreserveRatio(true);

            Label name = new Label(person.getName());
            name.getStyleClass().add("profile-member-name");

            Label age = new Label("Age " + person.getAge());
            age.getStyleClass().add("profile-member-age");

            VBox card = new VBox(3, icon, name, age);
            card.getStyleClass().add("profile-member");

            box.getChildren().add(box.getChildren().indexOf(addButton), card);
        }

    /**
     * Creates a card displaying a pet.
     * @param box the container displaying the pet cards
     * @param addButton the button used to add a pet
     * @param pet the pet being displayed
     */
    private void addPersonCard(HBox box, Button addButton, Pet pet) {
        Image image = new Image(getClass().getResourceAsStream("/images/shelter/paw.png"));
        ImageView icon = new ImageView(image);
        icon.setFitHeight(18);
        icon.setFitWidth(18);
        icon.setPreserveRatio(true);

        Label name = new Label(pet.getName());
        name.getStyleClass().add("profile-member-name");

        Label type = new Label(pet.getPetType().toString());
        type.getStyleClass().add("profile-member-age");

        VBox card = new VBox(3, icon, name, type);
        card.getStyleClass().add("profile-member");

        box.getChildren().add(box.getChildren().indexOf(addButton), card);
    }

    @FXML
    /**
    * Opens a popup displaying the current user's credentials,
    * or a message if the user has no credentials.
    *
    * @throws IOException if the popup cannot be loaded
    */
    private void viewCredentials() throws IOException{
        // Placeholder for the volunteer credentials page.
        User user = HurricaneReliefSystem.getInstance().getCurrentUser();
        EnumSet<Credential> credentials = user.getCredentials();

        VBox content = new VBox();
        if(credentials.isEmpty()) {
            content.getChildren().add(new Label("No credentials."));
        } else {
            for (Credential credential : credentials) {
                content.getChildren().add(new Label(credential.name()));
            }
        }

        Button accept = new Button("Return");
        accept.setOnAction(e -> {
            App.closePopup();
        });
        App.showPopup("My Credentials", content, accept);
    }
    /**
    * Opens a popup displaying a placeholder for the user's equipment.
    *
    * @throws IOException if the popup cannot be loaded
    */
    @FXML
    private void viewEquipment() throws IOException {
        // Placeholder for the volunteer equipment page.

        VBox content = new VBox();
        content.getChildren().add(new Label("Equipment goes here"));
        
        Button accept = new Button("Return");
        accept.setOnAction(e -> {
            App.closePopup();
        });
        App.showPopup("My Equipment", content, accept);
    }
    /**
    * Logs out the current user and opens the login options screen.
    *
    * @throws IOException if the login options screen cannot be loaded
    */
    @FXML
    private void logOut() throws IOException {
        HurricaneReliefSystem.getInstance().logout();
        App.setRoot("login_options");
    }
    /**
    * Retrieves the current user, attempting a guest login if no user is logged in.
    *
    * @param system the system used to retrieve the user and attempt guest login
    * @param user an unused parameter
    * @return the current user, or null if no user is available
    */
    private User checkForCurrentUser(HurricaneReliefSystem system, User user){
        User currentUser = system.getCurrentUser();
        if (currentUser == null && system.loginAsGuest()) {
            currentUser = system.getCurrentUser();
        }
        return currentUser;
    }
}
