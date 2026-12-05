package util;

import exceptions.EmptyInputException;
import java.util.regex.Pattern;

public final class Validator {
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final int MAX_LOCATION_LENGTH = 200;
    public static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validator() {
    }

    public static String requireNonEmpty(String value, String fieldName) throws EmptyInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new EmptyInputException(fieldName + " is required and cannot be empty.");
        }
        return value.trim();
    }

    public static void requireNonEmptyChars(char[] value, String fieldName) throws EmptyInputException {
        if (value == null || value.length == 0) {
            throw new EmptyInputException(fieldName + " is required and cannot be empty.");
        }
        boolean hasNonSpace = false;
        for (char c : value) {
            if (!Character.isWhitespace(c)) {
                hasNonSpace = true;
                break;
            }
        }
        if (!hasNonSpace) {
            throw new EmptyInputException(fieldName + " is required and cannot be empty.");
        }
    }

    public static String validateEmail(String email) throws EmptyInputException {
        String trimmed = requireNonEmpty(email, "Email address").toLowerCase();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address (e.g., user@example.com).");
        }
        return trimmed;
    }

    public static void validatePassword(char[] password) throws EmptyInputException {
        requireNonEmptyChars(password, "Password");
        if (password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }
    }

    public static void validateMaxLength(String value, int maxLength, String fieldName) {
        if (value != null && value.trim().length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " cannot exceed " + maxLength + " characters.");
        }
    }
}
