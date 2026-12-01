package com.hostel.config;

import java.util.List;

/**
 * Fixed lists used in dropdowns.
 * They match the CHECK constraints in Database/01_CreateTables.sql.
 */
public final class AppConstants {

    private AppConstants() {
        // only constants, no objects
    }

    public static final List<String> GENDERS = List.of("Male", "Female");

    public static final List<String> DEPARTMENTS = List.of(
            "Computer Science", "Software Engineering", "Artificial Intelligence", "Data Science",
            "Cyber Security", "Electrical Engineering", "Business Administration");

    public static final List<String> ROOM_TYPES = List.of("Single", "Double", "Triple");

    public static final List<String> DESIGNATIONS = List.of(
            "Warden", "Cook", "Security Guard", "Cleaner", "Electrician", "Accountant");

    public static final List<String> SHIFTS = List.of("Morning", "Evening", "Night");

    public static final List<String> FEE_STATUSES = List.of("Unpaid", "Paid");

    /** Room type decides how many beds a room has. */
    public static int capacityOf(String roomType) {
        return switch (roomType) {
            case "Single" -> 1;
            case "Double" -> 2;
            default -> 3;
        };
    }
}
