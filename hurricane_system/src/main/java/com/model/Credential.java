package com.model;

/**
 * Represents the different credentials a user can have.
 * @author Olivia Casper
 */
public enum Credential {
    PHYSICIAN("Physician"),
    CERTIFIED_REGISTERED_NURSE_ANESTHETIST("Certified Registered Nurse Anesthetist"),
    REGISTERED_NURSE("Registered Nurse"),
    CERTIFIED_EMERGENCY_NURSE("Certified Emergency Nurse"),
    PHYSICIAN_ASSISTANT("Physician Assistant"),
    NURSE_PRACTITIONER("Nurse Practitioner"),
    PARAMEDIC("Paramedic"),
    EMERGENCY_MEDICAL_TECHNICIAN_BASIC("Emergency Medical Technician Basic"),
    BASIC_LIFE_SUPPORT("Basic Life Support"),
    ADVANCED_CARDIAC_LIFE_SUPPORT("Advanced Cardiac Life Support"),
    PEDIATRIC_ADVANCED_LIFE_SUPPORT("Pediatric Advanced Life Support"),
    FEDERAL_EMERGENCY_MANAGEMENT_AGENCY("Federal Emergency Management Agency"),
    DISASTER_MEDICAL_ASSISTANCE_TEAM("Disaster Medical Assistance Team"),
    URBAN_SEARCH_AND_RESCUE("Urban Search and Rescue");

    public final String name;

    /**
     * The label for the credential name
     * @param name the name of the credential
     */
    Credential(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
