package com.example.dance.web;

import com.example.dance.core.SearchService;
import com.example.dance.core.Studio;
import com.example.dance.model.*;
import com.example.dance.payment.PaymentMethod;
import com.example.dance.payment.PaymentResult;
import com.example.dance.util.NoSeatsAvailableException;

import java.time.Duration;
import java.util.*;

/** Minimal interactive runner that demonstrates most Java 21 features required by the assignment.
 *  Now includes a simple admin login + menu for demo purposes and student cancel functionality.
 */
public class Main {
    public static void main(String[] args) {
        var studio = new Studio(10);

        var inst = new Instructor("i1", "Ava", "Contemporary teacher");
        var c1 = new DanceClass("Contemporary Basics", Level.BEGINNER, inst.getId(), 2, Duration.ofMinutes(60), "contemporary", "basics");
        var c2 = new DanceClass("HipHop Intermediate", Level.INTERMEDIATE, inst.getId(), 3, Duration.ofMinutes(50), "hiphop");

        studio.addClasses(c1, c2);

        var search = new SearchService(studio);
        System.out.println("Welcome to the Studio demo interactive session.");
        System.out.println("We currently have the following classes:");

        // show indexed list (from classes copy)
        printIndexedClasses(studio);

        // --- Simple admin credentials (DEMO only) ---
        // In production: do NOT hardcode; store hashed passwords in secure storage.
        final Map<String, String> admins = Map.of("admin", "password123");

        try (Scanner scanner = new Scanner(System.in)) {
            // 1) Ask for basic user info
            System.out.print("Enter your id (e.g. s1): ");
            var userId = scanner.nextLine().trim();
            if (userId.isEmpty()) userId = "s_" + System.currentTimeMillis();

            System.out.print("Enter your name: ");
            var userName = scanner.nextLine().trim();
            if (userName.isEmpty()) userName = "Guest";

            // Ask role (Student/Instructor/Admin)
            System.out.print("Are you a student, instructor or admin? (S/I/A) [default S]: ");
            var roleInput = scanner.nextLine().trim();
            boolean isStudent = roleInput.isEmpty() || roleInput.equalsIgnoreCase("S") || roleInput.equalsIgnoreCase("Student");
            boolean isAdmin = roleInput.equalsIgnoreCase("A") || roleInput.equalsIgnoreCase("Admin");

            if (isAdmin) {
                // Admin authentication
                System.out.print("Admin username: ");
                var adminUser = scanner.nextLine().trim();
                System.out.print("Admin password: ");
                var adminPass = scanner.nextLine().trim();

                if (authenticateAdmin(admins, adminUser, adminPass)) {
                    System.out.println("Admin login successful. Welcome, " + adminUser + "!");
                    runAdminMenu(scanner, studio);
                } else {
                    System.out.println("Admin authentication failed. Exiting.");
                }
                System.out.println("Demo session finished.");
                return;
            }

            // create a User object that we can operate with
            Student student = null;
            Instructor userInstructor = null;
            if (isStudent) {
                student = new Student(userId, userName);
                System.out.println("Hello Student: " + student.getDisplayName());
                runStudentMenu(scanner, studio, student);
            } else {
                userInstructor = new Instructor(userId, userName, "Interactive instructor");
                System.out.println("Hello Instructor: " + userInstructor.getDisplayName());
                // Instructor flow unchanged
                System.out.println("As an instructor you can list your classes or search by tag.");
                System.out.print("Enter tag to search (e.g. hiphop) or leave blank to list all: ");
                var tag = scanner.nextLine().trim();
                List<DanceClass> found;
                if (tag.isBlank()) found = search.findClasses();
                else found = search.findClasses().stream().filter(dc -> dc.getTags().contains(tag)).toList();

                System.out.println("Found " + found.size() + " classes:");
                found.forEach(System.out::println);

                System.out.println("Thank you, instructor. Demo complete.");
            }
        } catch (Exception ex) {
            System.err.println("Unexpected error: " + ex.getMessage());
            ex.printStackTrace();
        }

        System.out.println("Demo session finished.");
    }

    private static void runStudentMenu(Scanner scanner, Studio studio, Student student) {
        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1) View available classes");
            System.out.println("2) Book a class");
            System.out.println("3) View my bookings");
            System.out.println("4) Cancel a booking");
            System.out.println("5) Exit");
            System.out.print("Choose an option: ");
            var line = scanner.nextLine().trim();
            int opt;
            try { opt = Integer.parseInt(line); } catch (Exception e) { opt = -1; }

            switch (opt) {
                case 1 -> printIndexedClasses(studio);
                case 2 -> handleBookingFlow(scanner, studio, student);
                case 3 -> {
                    var bookings = studio.getBookingsCopy();
                    var myBookings = bookings.stream().filter(b -> b.studentId().equals(student.getId())).toList();
                    if (myBookings.isEmpty()) System.out.println("You have no bookings.");
                    else myBookings.forEach(b -> System.out.println(b));
                }
                case 4 -> {
                    // show student's bookings and allow cancellation
                    var bookings = studio.getBookingsCopy();
                    var myBookings = bookings.stream().filter(b -> b.studentId().equals(student.getId())).toList();
                    if (myBookings.isEmpty()) {
                        System.out.println("You have no bookings to cancel.");
                    } else {
                        System.out.println("Your bookings:");
                        for (int i = 0; i < myBookings.size(); i++) {
                            var b = myBookings.get(i);
                            System.out.printf("%d) classId=%s bookedAt=%s%n", i + 1, b.classId(), b.bookedAt());
                        }
                        System.out.print("Enter the booking number to cancel (or 0 to go back): ");
                        int choice;
                        try { choice = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception e) { choice = 0; }
                        if (choice <= 0 || choice > myBookings.size()) {
                            System.out.println("No cancellation performed.");
                        } else {
                            var toCancel = myBookings.get(choice - 1);
                            studio.cancelBooking(student.getId(), toCancel.classId());
                            System.out.println("Cancellation attempted for classId=" + toCancel.classId());
                        }
                    }
                }
                case 5 -> {
                    System.out.println("Exiting student menu.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void handleBookingFlow(Scanner scanner, Studio studio, Student student) {
        var classes = studio.getClassesCopy();
        System.out.println("Select a class number to book (or 0 to skip): ");
        for (int i = 0, displayIndex = 1; i < classes.length; i++) {
            var dc = classes[i];
            if (dc == null) continue;
            System.out.printf("%d) %s (seats left=%d, id=%s)%n", displayIndex++, dc.getTitle(), dc.seatsLeft(), dc.getId());
        }
        System.out.print("Your choice: ");
        int choice;
        try {
            var line = scanner.nextLine().trim();
            choice = line.isEmpty() ? 0 : Integer.parseInt(line);
        } catch (NumberFormatException nfe) {
            choice = 0;
        }

        // map choice to actual class (we iterate to skip nulls)
        int seen = 0;
        DanceClass selected = null;
        for (var dc : classes) {
            if (dc == null) continue;
            seen++;
            if (seen == choice) { selected = dc; break; }
        }

        if (selected == null) {
            System.out.println("No class selected or invalid choice. Exiting booking flow.");
            return;
        }

        System.out.println("Attempting to book: " + selected.getTitle());
        try {
            var bk = studio.bookClass(student.getId(), selected.getId());
            System.out.println("Booked successfully: " + bk);

            // Payment (optional)
            System.out.print("Pay now by card? Enter card number or leave blank to skip payment: ");
            var cardNumber = scanner.nextLine().trim();
            Money amount = new Money(1500); // fixed demo price
            PaymentResult paymentResult = null;
            if (!cardNumber.isBlank()) {
                var card = PaymentMethod.card(cardNumber);
                var res = card.payWithReceipt(amount);
                paymentResult = res;
                if (res instanceof PaymentResult.Success s) {
                    System.out.println("Payment success, txId=" + s.txId());
                } else if (res instanceof PaymentResult.Failure f) {
                    System.out.println("Payment failed: " + f.reason());
                }
            } else {
                System.out.println("Payment skipped.");
            }

            // Final summary
            System.out.println("\n--- Booking Summary ---");
            System.out.println("Student: " + student.getDisplayName());
            System.out.println("Class: " + selected.getTitle());
            System.out.println("Class ID: " + selected.getId());
            System.out.println("Seats left now: " + selected.seatsLeft());
            if (paymentResult instanceof PaymentResult.Success s) {
                System.out.println("Paid: yes, tx=" + s.txId());
            } else {
                System.out.println("Paid: no or failed");
            }
            System.out.println("-----------------------");

        } catch (NoSeatsAvailableException e) {
            System.err.println("Booking failed: " + e.getMessage());
        }
    }

    /**
     * @param admins
     * @param username
     * @param password
     * @return
     */
    private static boolean authenticateAdmin(Map<String, String> admins, String username, String password) {
        if (username == null || password == null) return false;
        return password.equals(admins.get(username));
    }

    private static void runAdminMenu(Scanner scanner, Studio studio) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1) List classes");
            System.out.println("2) View bookings");
            System.out.println("3) Cancel a booking (studentId + classId)");
            System.out.println("4) Add a new class");
            System.out.println("5) Exit admin menu");
            System.out.print("Choose an option: ");
            var line = scanner.nextLine().trim();
            int opt;
            try { opt = Integer.parseInt(line); } catch (Exception e) { opt = -1; }

            switch (opt) {
                case 1 -> {
                    printIndexedClasses(studio);
                }
                case 2 -> {
                    var bookings = studio.getBookingsCopy();
                    if (bookings.isEmpty()) {
                        System.out.println("No bookings yet.");
                    } else {
                        bookings.forEach(b -> System.out.println(b));
                    }
                }
                case 3 -> {
                    System.out.print("Enter studentId to cancel: ");
                    var studentId = scanner.nextLine().trim();
                    System.out.print("Enter classId to cancel: ");
                    var classId = scanner.nextLine().trim();
                    if (studentId.isBlank() || classId.isBlank()) {
                        System.out.println("Invalid input.");
                    } else {
                        studio.cancelBooking(studentId, classId);
                        System.out.println("Cancellation attempted (if existed).");
                    }
                }
                case 4 -> {
                    System.out.print("Enter title: ");
                    var title = scanner.nextLine().trim();
                    System.out.print("Enter level (BEGINNER/INTERMEDIATE/ADVANCED): ");
                    var lvl = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Enter instructorId: ");
                    var instructorId = scanner.nextLine().trim();
                    System.out.print("Enter capacity (number): ");
                    int capacity;
                    try { capacity = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception e) { capacity = 10; }
                    System.out.print("Enter duration minutes (e.g. 60): ");
                    int mins;
                    try { mins = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception e) { mins = 60; }
                    System.out.print("Enter tags separated by comma (optional): ");
                    var tagsLine = scanner.nextLine().trim();
                    var tags = tagsLine.isBlank() ? new String[0] : Arrays.stream(tagsLine.split(",")).map(String::trim).toArray(String[]::new);

                    Level level;
                    try { level = Level.valueOf(lvl); } catch (Exception e) { level = Level.BEGINNER; }

                    var newClass = new DanceClass(title, level, instructorId.isBlank() ? "i_sys" : instructorId, capacity, Duration.ofMinutes(mins), tags);
                    studio.addClasses(newClass);
                    System.out.println("Added class: " + newClass.getTitle() + " (id=" + newClass.getId() + ")");
                }
                case 5 -> {
                    System.out.println("Exiting admin menu.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void printIndexedClasses(Studio studio) {
        var classes = studio.getClassesCopy();
        for (int i = 0; i < classes.length; i++) {
            var dc = classes[i];
            if (dc == null) continue;
            System.out.printf("%d) %s (level=%s, seats left=%d, id=%s)%n",
                    i + 1, dc.getTitle(), dc.getLevel(), dc.seatsLeft(), dc.getId());
        }
    }
}
