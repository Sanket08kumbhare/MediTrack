package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.regex.Pattern;


public final class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    private Validator() {}

    public static void requireNonBlank(String value, String fieldName)
            throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName, "must not be blank.");
        }
    }

    public static void requirePositive(int value, String fieldName)
            throws InvalidDataException {
        if (value <= 0) {
            throw new InvalidDataException(fieldName, "must be a positive integer. Got: " + value);
        }
    }

    public static void requirePositiveDouble(double value, String fieldName)
            throws InvalidDataException {
        if (value <= 0) {
            throw new InvalidDataException(fieldName, "must be positive. Got: " + value);
        }
    }

    public static void validateEmail(String email) throws InvalidDataException {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidDataException("Email", "invalid format: " + email);
        }
    }

    public static void validatePhone(String phone) throws InvalidDataException {
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new InvalidDataException("Phone", "must be 10 digits. Got: " + phone);
        }
    }

    
    public static void validateDateString(String date) throws InvalidDataException {
        requireNonBlank(date, "Date");
    }
}
