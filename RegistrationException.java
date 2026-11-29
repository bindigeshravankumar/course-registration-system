package com.crs.exception;

/** Thrown when an operation breaks a rule (bad ID, duplicate, not found...). */
public class RegistrationException extends Exception {
    private static final long serialVersionUID = 1L;

    public RegistrationException(String message) { super(message); }
}
