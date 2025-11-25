package com.example.dance.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.example.dance.util.NoSeatsAvailableException;

/** Represents a group dance class. */
public class DanceClass implements Bookable {
    private final String id;
    private final String title;
    private final Level level;
    private final String instructorId;
    private final int capacity;
    private final Duration duration;
    private final List<String> tags = new ArrayList<>();
    private final List<String> bookedStudentIds = new ArrayList<>();

    public DanceClass(String title, Level level, String instructorId, int capacity, Duration duration, String... tags) {
        this.id = UUID.randomUUID().toString();
        this.title = Objects.requireNonNull(title);
        this.level = Objects.requireNonNull(level);
        this.instructorId = Objects.requireNonNull(instructorId);
        this.capacity = capacity;
        this.duration = Objects.requireNonNull(duration);
        for (var t : tags) this.tags.add(t); // varargs + LVTI
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public Level getLevel() { return level; }
    public String getInstructorId() { return instructorId; }
    public int getCapacity() { return capacity; }
    public Duration getDuration() { return duration; }
    public List<String> getTags() { return List.copyOf(tags); } // defensive copy

    public synchronized boolean hasSeat() { return bookedStudentIds.size() < capacity; }

    public synchronized void book(String studentId) throws NoSeatsAvailableException {
        if (!hasSeat()) throw new NoSeatsAvailableException("Class full: " + title);
        bookedStudentIds.add(studentId);
    }

    public synchronized void cancelBooking(String studentId) {
        bookedStudentIds.remove(studentId);
    }

    public synchronized int seatsLeft() { return capacity - bookedStudentIds.size(); }

    @Override
    public String toString() {
        var sb = new StringBuilder();
        sb.append("DanceClass[").append(title).append(", level=").append(level).append(", id=").append(id).append("]");
        return sb.toString();
    }
}

