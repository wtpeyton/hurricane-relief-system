package com.model;
/**
 * @author Ryan Kouchoukos and Olivia Casper
 * Enum representing different types of requests in the hurricane relief system.
 */
public enum RequestType {
    MEDICAL_EMERGENCY(11, "Medical Emergency"),
    EVACUATION_ASSISTANCE(7, "Evacuation Assistance"),
    MISSING_PERSON(8, "Missing Person"),
    RESCUE_TRAPPED(10, "Rescue Trapped"),
    SHELTER_ASSISTANCE(6, "Shelter Assistance"),
    IMMEDIATE_SAFETY_HAZARD(9, "Immediate Safety Hazard"),
    ESSENTIAL_SUPPLIES(5, "Essential Supplies"),
    COMMUNITY_CLEANUP(1, "Community Cleanup"),
    ANIMAL_PET_ASSISTANCE(4, "Animal/Pet Assistance"),
    RECOVERY_ASSISTANCE(2, "Recovery Assistance"),
    EMOTIONAL_SUPPORT(3, "Emotional Support");

    public final int priority;
    public final String name;
    /**
     * Creates a request type with a priority
     * @param priority the priority value of the request type
     */
    RequestType(int priority, String name) {
        this.priority = priority;
        this.name = name;
    }
    
    /**    
     * returns a string of the RequestTypes name
     */
    @Override
    public String toString() {
        return name;
    }
}
