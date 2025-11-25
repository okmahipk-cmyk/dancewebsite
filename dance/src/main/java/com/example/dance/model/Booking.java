package com.example.dance.model;

import java.time.LocalDateTime;

public record Booking(String id, String studentId, String classId, LocalDateTime bookedAt) {}

