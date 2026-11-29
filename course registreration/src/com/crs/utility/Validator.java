package com.crs.utility;

import com.crs.exception.RegistrationException;

/** All input rules in one place. */
public final class Validator {
    private Validator() { }

    /** Trims and capitalises an ID, so " s101 " becomes "S101". */
    public static String cleanId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    public static String studentId(String id) throws RegistrationException {
        String clean = cleanId(id);
        if (!clean.matches("S[0-9]+"))
            throw new RegistrationException("Student ID must be S followed by digits, for example S101.");
        return clean;
    }

    public static String courseId(String id) throws RegistrationException {
        String clean = cleanId(id);
        if (!clean.matches("C[0-9]+"))
            throw new RegistrationException("Course ID must be C followed by digits, for example C101.");
        return clean;
    }

    public static String text(String value, String field) throws RegistrationException {
        String clean = value == null ? "" : value.replace('\r', ' ').replace('\n', ' ').trim();
        if (clean.isEmpty())
            throw new RegistrationException(field + " cannot be empty.");
        return clean;
    }

    public static int credits(String value) throws RegistrationException {
        String clean = value == null ? "" : value.trim();
        if (!clean.matches("[1-6]"))
            throw new RegistrationException("Credits must be a whole number from 1 to 6.");
        return Integer.parseInt(clean);
    }
}
