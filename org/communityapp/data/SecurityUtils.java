package org.communityapp.data;

public class SecurityUtils {

    // Checks that input is not null, not blank, and within safe length limits
    public static boolean isValidInput(String input, int maxLength) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        return input.trim().length() <= maxLength;
    }

    // Removes leading/trailing whitespace safely
    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input.trim();
    }
}