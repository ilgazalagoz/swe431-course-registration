package edu.swe431.registration.exception;

/** Thrown when a course code does not follow the format rule (3 uppercase letters + 3 digits). */
public class InvalidCourseCodeException extends RegistrationException {
    public InvalidCourseCodeException(String code) {
        super("Invalid course code: " + code);
    }
}
