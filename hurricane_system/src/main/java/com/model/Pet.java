package com.model;

/**
 * Represents a person included in a relief request.
 * @author William Peyton
 */
public class Pet {
    private String name;
    private PetType petType;

    /**
     * Creates a pet with a name and age.
     * @param name the pets's name
     * @param petType the pets's type
     */
    public Pet(String name, PetType petType) {
        this.name = name;
        this.petType = petType;
    }
    
    /**
     * Returns a string of the pets name
     * @return Returns a string of the pets name 
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a int of the pets age
     * @return returns a int of the pets age 
     */
    public PetType getPetType() {
        return petType;
    }
}