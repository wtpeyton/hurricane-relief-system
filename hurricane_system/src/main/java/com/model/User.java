package com.model;

import com.location.Address;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.UUID;

/**
 * Represents a user in the hurricane relief system.
 * @author Olivia Casper
 */
public class User {
    private UUID userId;
    private Address location;
    private String firstName;
    private String lastName;
    private String password;
    private String phoneNumber;
    private EnumSet<Permission> permissions;
    private EnumSet<Credential> credentials;
    private ArrayList<ReliefResource> equipment;
    private ArrayList<Person> dependents;
    private ArrayList<Pet> pets;

    /**
     * Creates a new guest user
     */
    public User() {
        this.userId = UUID.randomUUID();
        this.location = null;
        this.firstName = "";
        this.lastName = "";
        this.password = "";
        this.phoneNumber = "";
        this.permissions = EnumSet.noneOf(Permission.class);
        this.credentials = EnumSet.noneOf(Credential.class);
        this.equipment = new ArrayList<ReliefResource>();
        this.dependents = new ArrayList<Person>();
        this.pets = new ArrayList<Pet>();
    }

    /**
     * Creates a new user
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param password the user's password
     * @param phoneNumber the user's phone number
     * @param location the user's location as a double array [latitude, longitude]
     */
    public User(String firstName, String lastName, String password,
                String phoneNumber, Address location) {
        this.userId = UUID.randomUUID();
        this.location = location;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.permissions = EnumSet.of(Permission.REGISTERED_USER);
        this.credentials = EnumSet.noneOf(Credential.class);
        this.equipment = new ArrayList<ReliefResource>();
        this.dependents = new ArrayList<Person>();
        this.pets = new ArrayList<Pet>();
    }
    
    /**
     * Creates a user with existing user information
     * @param userId the user's unique identifier
     * @param location the user's location as a double array [latitude, longitude]
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param password the user's password
     * @param phoneNumber the user's phone number
     * @param permissions the user's list of permissions
     * @param credentials the user's list of credentials
     * @param equipment the user's list of relief resources
     */
    public User(UUID userId, Address location,
                String firstName, String lastName, String password,
                String phoneNumber, EnumSet<Permission> permissions,
                EnumSet<Credential> credentials,
                ArrayList<ReliefResource> equipment) {
        this.userId = userId;
        this.location = location;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.permissions = permissions;
        this.credentials = credentials;
        this.equipment = equipment;
        this.dependents = new ArrayList<Person>();
        this.pets = new ArrayList<Pet>();
    }

    /**
     * Checks if the user has a specific permission.
     * @param permission the permission to check
     * @return true if the user has the permission, false otherwise
     */
    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }

    /**
     * Adds a permission to the user's list of permissions.
     * @param permission the permission to add
     * @return true if the permission was added, false otherwise
     */
    public boolean addPermission(Permission permission) {
        return permissions.add(permission);
    }

    /**
     * Removes a permission from the user's list of permissions.
     * @param permission the permission to remove
     * @return true if the permission was removed, false otherwise
     */
    public boolean removePermission(Permission permission) {
        return permissions.remove(permission);
    }

    /**
     * Adds a credential to the user's list of credentials.
     * @param credential the credential to add
     * @return true if the credential was added, false otherwise
     */
    public boolean addCredential(Credential credential) {
        return credentials.add(credential);
    }

    /**
     * Removes a credential from the user's list of credentials.
     * @param credential the credential to remove
     * @return true if the credential was removed, false otherwise
     */
    public boolean removeCredential(Credential credential) {
        return credentials.remove(credential);
    }
    
    /**
     * Returns the user's unique identifier.
     * @return the user's unique identifier
     */
    public UUID getUserId() {
        return userId;
    }

    /**
     * Returns the user's location.
     * @return the user's location
     */
    public Address getLocation() {
        return location;
    }

    /**
     * Returns the user's location zip code.
     * @return the user's location zip code
     */
    public String getLocationZip() {
        return location == null ? "" : location.getZip();
    }

    /**
     * Returns the user's first name.
     * @return the user's first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the user's last name.
     * @return the user's last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the user's password.
     * @return the user's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Returns the user's phone number.
     * @return the user's phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Returns the user's permissions.
     * @return the user's permissions
     */
    public EnumSet<Permission> getPermissions() {
        return permissions;
    }

    /**
     * Returns the user's credentials.
     * @return the user's credentials
     */
    public EnumSet<Credential> getCredentials() {
        return credentials;
    }

    /**
     * Returns the user's equipment.
     * @return the user's equipment
     */
    public ArrayList<ReliefResource> getEquipment() {
        return equipment;
    }

    /**
     * Adds a piece of equipment to the user's list of equipment.
     * @param equipment the equipment to add
     */
    public void addEquipment(ReliefResource equipment) {
        this.equipment.add(equipment);
    }

    /**
     * Returns the user's information as a string.
     * @return the user's information
     */
    @Override
    public String toString() {
        return userId + ", " + firstName + " " + lastName + ", " + phoneNumber + ", " + location;
    }
    /**
     * Sets the users first Name
     */
    public void setFirstName(String name){
        this.firstName = name;
    }

    /**
     * Sets the users last name
     */
    public void setLastName(String name){
        this.lastName = name;
    }

    /**
     * Sets the users location
     */
    public void setLocation(Address location){
        this.location = location;
    }

    /**
     * Sets the users phone number
     */
    public void setPhoneNumber(String number){
        if((number.length()==10)){
            this.phoneNumber = number;
        }
    }
    
    /**
     * Sets the users password
     */
    public void setPassword(String password){
        this.password = password;
    }

    /**
     * Adds dependent to the users list
     * @param dependent to be added
     */
    public void addDependent(Person dependent){
        dependents.add(dependent);
    }

    /**
     * Removes dependent to the users list
     * @param dependent to be removed
     */
    public void removeDependent(Person dependent){
        dependents.remove(dependent);
    }

    /**
     * Returns the list of dependents
     * @return ArrayList<Person> of dependents
     */
    public ArrayList<Person> getDependents(){
        return this.dependents;
    }

    /**
     * Adds pet to the list
     * @param pet the person to be added
     */
    public void addPet(Pet pet){
        pets.add(pet);
    }

    /**
     * Removes pet from the list 
     * @param pet the person to be removed
     */
    public void removePet(Pet pet){
        pets.remove(pet);
    }

    /**
     * Gets the pets of a user
     * @return ArrayList<Person> of the users pet
     */
    public ArrayList<Pet> getPets(){
        return this.pets;
    }
}
