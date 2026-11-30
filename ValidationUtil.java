package utils;

/**
 * Validation utilities for form inputs and database queries.
 */
public class ValidationUtil {

    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static boolean isValidUsername(String username) {
        if (isEmpty(username)) return false;
        String trimmed = username.trim();
        return trimmed.length() >= 3 && trimmed.length() <= 50;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }

    public static boolean isValidStudentId(String studentId) {
        if (isEmpty(studentId)) return false;
        String trimmed = studentId.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 30;
    }

    public static boolean isValidRoomNumber(String room) {
        if (isEmpty(room)) return false;
        String trimmed = room.trim();
        return trimmed.length() >= 1 && trimmed.length() <= 20;
    }

    public static boolean isValidDescription(String desc) {
        if (isEmpty(desc)) return false;
        String trimmed = desc.trim();
        return trimmed.length() >= 5;
    }

    public static String sanitize(String input) {
        if (input == null) return "";
        return input.trim();
    }
}
