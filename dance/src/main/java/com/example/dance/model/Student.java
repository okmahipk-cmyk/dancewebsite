package com.example.dance.model;

public class Student extends User {
    private int credits;

    public Student(String id, String name) {
        super(id, name);
        this.credits = 0;
    }

    public void addCredits(int c) { this.credits += c; }
    public int getCredits() { return credits; }

    @Override
    public String getDisplayName() { return super.getDisplayName() + " - Student"; }
}

