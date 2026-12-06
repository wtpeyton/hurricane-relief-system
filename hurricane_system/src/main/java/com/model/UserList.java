package com.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;

import com.location.Address;
import com.model.UserValidator;
/**
 * Represents a list of users in the hurricane relief system.
 * @author Olivia Casper, Jack Andrin
 */
public class UserList implements Iterable<User> {
    private static UserList instance;
    private ArrayList<User> users;

    /**
     * Creates the user list and loads the users from the data loader.
     */
    private UserList() {
        users = DataLoader.getUsers();
    }

    /**
     * Returns the singleton instance of UserList.
     * @return the singleton UserList instance
     */
    public static UserList getInstance() {
        if (instance == null) {
            instance = new UserList();
        }
        return instance;
    }

    /**
     * Gets a user by their unique identifier.
     * @param userId the user's unique identifier
     * @return the user with the matching ID, or null if no user is found
     */
    public User getUser(UUID userId) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Gets a user using their phone number and password.
     * @param phoneNumber the user's phone number
     * @param password the user's password
     * @return the user with the matching login information, or null if no user is found
     */
    public User getUser(String phoneNumber, String password) {
        for (User user : users) {
            if (user.getPhoneNumber().equals(phoneNumber) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public User addGuest() {
        User user = new User();
        users.add(user);
        return user;
    }

    /**
     * Adds a new user to the list/system.
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param password the user's password
     * @param phoneNumber the user's phone number
     * @param location the user's location as a double array [latitude, longitude]
     * @return the newly created user, or null if the account information is invalid
     */

    public User addUser(String firstName, String lastName, String password,
                        String phoneNumber, Address location) {
        if (!UserValidator.isValidUser(firstName, lastName, password, phoneNumber, location)
                || doesUserExist(phoneNumber)) {
            return null;
        }

        User user = new User(firstName, lastName, password, phoneNumber, location);
        users.add(user);
        return user;
    }

    /**
     * Adds an existing user to the system.
     * @param user the user to add
     * @return true if the user was added successfully, false otherwise
     */
    public boolean addUser(User user) {
        return users.add(user);
    }

    /**
     * Saves the users in the system
     * @return true if the users were saved successfully, false otherwise
     */
    public boolean saveUsers() {
        return DataWriter.saveUsers(users);
    }

    /**
     * Removes a user from the system.
     * @param user the user to remove
     * @return true if the user was removed successfully, false otherwise
     */
    public boolean removeUser(User user) {
        return users.remove(user);
    }

    /**
     * Checks if a user exists with the given phone number.
     * @param phoneNumber the user's phone number to check
     * @return true if the user exists, false otherwise
     */
    public boolean doesUserExist(String phoneNumber) {
        for (User user : users) {
            if (user.getPhoneNumber().equals(phoneNumber)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a user exists with the given phone number.
     * @param phoneNumber the user's phone number to check
     * @return user for use
     */
    public User findUserByPhone(String phoneNumber) {
        for (User user : users) {
            if (user.getPhoneNumber().equals(phoneNumber)) {
                return user;
            }
        }
        return null;
    }

    public boolean updateFirstName(User user, String newFirstName) {
        if (user == null || !UserValidator.isValidName(newFirstName)) {
            return false;
        }
        user.setFirstName(newFirstName);
        return true;
    }
    
    public boolean updateLastName(User user, String newLastName) {
        if (user == null || !UserValidator.isValidName(newLastName)) {
            return false;
        }
        user.setLastName(newLastName);
        return true;
    }

    public boolean updateAddress(User user, Address newAddress) {
        if (user == null || !UserValidator.isValidAddress(newAddress)) {
            return false;
        }
        user.setLocation(newAddress);
        return true;
    }

    /**
     * Updates the user's phone number if it is valid and unique.
     * @param user the user to update
     * @param newPhoneNumber the new phone number
     * @return true if the phone number was successfully updated
     */
    public boolean updatePhoneNumber(User user, String newPhoneNumber) {
        if (user == null || !UserValidator.isValidPhoneNumber(newPhoneNumber)) {
            return false;
        }

        if (!newPhoneNumber.equals(user.getPhoneNumber()) && doesUserExist(newPhoneNumber)) {
            return false;
        }

        user.setPhoneNumber(newPhoneNumber);
        return true;
    }
    
    public boolean updatePassword(User user, String newPassword) {
        if (user == null || !UserValidator.isValidPassword(newPassword)) {
            return false;
        }
        user.setPassword(newPassword);
        return true;
    }

    /**
     * Returns an iterator over the users in the system.
     * @return an Iterator of User objects
     */
    @Override
    public Iterator<User> iterator() {
        return users.iterator();
    }
}