package com.example.dance.model;

import com.example.dance.util.NoSeatsAvailableException;

public interface Bookable {
    void book(String studentId) throws NoSeatsAvailableException;
}

