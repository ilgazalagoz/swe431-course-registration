package edu.swe431.registration.exception;

/** Thrown when a student ID does not follow the format rule (8 digits, first digit not 0). */
public class InvalidStudentIdException extends RegistrationException {
    public InvalidStudentIdException(String id) {
        super("Invalid student ID: " + id);
    }
}
