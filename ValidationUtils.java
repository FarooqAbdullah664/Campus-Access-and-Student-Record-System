import java.util.regex.*;

public class ValidationUtils {

    // Student ID: ST + 6 digits
    public static boolean isValidStudentID(String id) {
        if (id == null) return false;
        return id.matches("ST\\d{6}");
    }

    // Staff ID: SF + 5 digits
    public static boolean isValidStaffID(String id) {
        if (id == null) return false;
        return id.matches("SF\\d{5}");
    }

    // Name contains digits?
    public static boolean nameHasDigits(String name) {
        if (name == null) return true;
        return name.matches(".*\\d.*");
    }

    // Empty or blank name
    public static boolean isEmptyName(String name) {
        return name == null || name.trim().isEmpty();
    }

    // Repeated characters (e.g., "AAAAA" or same char >= 4 times in a row)
    public static boolean hasRepeatedChars(String name) {
        if (name == null) return false;
        // check for any character repeated 4 or more times consecutively
        return Pattern.compile("(.)\\1{3,}").matcher(name).find();
    }

    // Time format HH:MM (24-hour)
    public static boolean isValidTimeFormat(String time) {
        if (time == null) return false;
        return time.matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    // Convert "HH:MM" -> total minutes
    public static int timeToMinutes(String time) {
        if (!isValidTimeFormat(time)) return -1;
        String[] parts = time.split(":");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        return h * 60 + m;
    }

    // Case-insensitive department comparison
    public static boolean equalsDept(String a, String b) {
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }
}
