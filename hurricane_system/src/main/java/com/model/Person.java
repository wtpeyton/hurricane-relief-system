package com.model;

/**
 * Represents a person included in a relief request.
 * @author Olivia Casper
 */
public class Person {
    private String name;
    private int age;

    /**
     * Creates a person with a name and age.
     * @param name the person's name
     * @param age the person's age
     */
    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }
    
    /**
     * Returns a string of the person name
     * @return Returns a string of the persons name 
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a int of the persons age
     * @return returns a int of the persons age 
     */
    public int getAge() {
        return age;
    }
}