package com.airtribe.meditrack.exception;


public class InvalidDataException extends Exception {

    private final String fieldName;

    public InvalidDataException(String message) {
        super(message);
        this.fieldName = "Unknown";
    }

    public InvalidDataException(String fieldName, String message) {
        super(fieldName + ": " + message);
        this.fieldName = fieldName;
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
        this.fieldName = "Unknown";
    }

    public String getFieldName() {
        return fieldName;
    }
}
