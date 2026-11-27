package edu.swe431.registration.exception;

/** Thrown when a well-formed student ID or course code is not registered in the system. */
public class EntityNotFoundException extends RegistrationException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
