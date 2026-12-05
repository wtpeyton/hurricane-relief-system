package com.model;

import com.location.Address;

/**
 * Utility class for validating user information.
 * @author Jack Andrin
 */
public final class UserValidator {
    /**
     * Checks if a name is valid.
     * @param name the name to check
     * @return true if the name is valid, otherwise false
     */
    public static boolean isValidName(String name) {
        return name != null && !name.isBlank();
    }

    /**
     * Checks if a password is valid.
     * @param password the password to check
     * @return true if the password is valid, otherwise false
     */
    public static boolean isValidPassword(String password) {
        return password != null && !password.isBlank();
    }

    /**
     * Checks if a phone number contains exactly 10 digits.
     * @param phoneNumber the phone number to check
     * @return true if the phone number is valid, otherwise false
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && phoneNumber.matches("\\d{10}");
    }

    /**
     * Checks if an address is valid.
     * @param address the address to check
     * @return true if the address is valid, otherwise false
     */
    public static boolean isValidAddress(Address address) {
        return address != null
                && address.getStreet() != null && !address.getStreet().isBlank()
                && address.getCity() != null && !address.getCity().isBlank()
                && address.getState() != null && !address.getState().isBlank()
                && address.getZip() != null && address.getZip().matches("\\d{5}");
    }

    /**
     * Checks if a user is valid based on their first name, last name, password, phone number, and address.
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param password the user's password
     * @param phoneNumber the user's phone number
     * @param address the user's address
     * @return true if the user is valid, otherwise false
     */
    public static boolean isValidUser(
            String firstName, String lastName, String password,
            String phoneNumber, Address address) {
        return isValidName(firstName)
                && isValidName(lastName)
                && isValidPassword(password)
                && isValidPhoneNumber(phoneNumber)
                && isValidAddress(address);
    }
}