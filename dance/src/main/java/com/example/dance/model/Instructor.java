package com.example.dance.model;

public class Instructor extends User {
    private final String bio;

    public Instructor(String id, String name, String bio) {
        super(id, name); // super() usage
        this.bio = bio;
    }

    @Override
    public String getDisplayName() {
        // calling super. to get default behaviour then extend
        return super.getDisplayName() + " - Instructor"; // super. usage
    }

    public String getBio() { return bio; }
}

