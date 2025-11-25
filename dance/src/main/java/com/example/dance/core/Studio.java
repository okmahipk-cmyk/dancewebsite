package com.example.dance.core;

import com.example.dance.model.*;
import com.example.dance.util.NoSeatsAvailableException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Studio holds classes and bookings */
public class Studio {
    private final DanceClass[] classes; // array usage
    private final List<Booking> bookings = new ArrayList<>();

    public Studio(int capacity) {
        this.classes = new DanceClass[capacity];
    }

    public void addClasses(DanceClass... newClasses) {
        int i = 0;
        for (var dc : newClasses) { // LVTI
            // find first null slot
            while (i < classes.length && classes[i] != null) i++;
            if (i >= classes.length) break;
            classes[i++] = dc;
        }
    }

    public DanceClass[] getClassesCopy() {
        return Arrays.copyOf(classes, classes.length); // defensive copy
    }

    public Optional<DanceClass> findById(String id) {
        return Arrays.stream(classes).filter(Objects::nonNull).filter(c -> c.getId().equals(id)).findFirst();
    }

    public List<Booking> getBookingsCopy() { return List.copyOf(bookings); }

    public Booking bookClass(String studentId, String classId) throws NoSeatsAvailableException {
        var maybe = findById(classId);
        var dc = maybe.orElseThrow(() -> new IllegalArgumentException("No class: " + classId));
        dc.book(studentId); // may throw checked exception
        var bk = new Booking(UUID.randomUUID().toString(), studentId, classId, LocalDateTime.now());
        bookings.add(bk);
        return bk;
    }

    public void cancelBooking(String studentId, String classId) {
        findById(classId).ifPresent(c -> c.cancelBooking(studentId));
        bookings.removeIf(b -> b.studentId().equals(studentId) && b.classId().equals(classId));
    }

    // search with predicate + method references
    public List<DanceClass> search(Predicate<DanceClass> pred) {
        return Arrays.stream(classes).filter(Objects::nonNull).filter(pred).collect(Collectors.toList());
    }
}

