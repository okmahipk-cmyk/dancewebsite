package com.example.dance.core;

import com.example.dance.model.DanceClass;
import com.example.dance.model.Level;

import java.util.List;
import java.util.Objects;

public class SearchService {
    private final Studio studio;

    public SearchService(Studio studio) { this.studio = Objects.requireNonNull(studio); }

    // overloaded methods
    public List<DanceClass> findClasses() { return studio.search(c -> true); }
    public List<DanceClass> findClasses(Level level) { return studio.search(c -> c.getLevel() == level); }
    public List<DanceClass> findClasses(String instructorId) { return studio.search(c -> c.getInstructorId().equals(instructorId)); }
}
//method overloading