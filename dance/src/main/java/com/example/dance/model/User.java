package com.example.dance.model;

import java.util.Objects;

public abstract class User {
    private final String id;
    private final String name;

    // constructor chaining demonstration: this()
    public User(String id) { this(id, "Unknown"); }//this()

    public User(String id, String name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }

    public String getId() { return id; } // encapsulation
    public String getName() { return name; }

    public String getDisplayName() { // can be overridden
        return name + " (" + id + ")";
    }
}
