package edu.swe431.registration.exception;

/** Base class for all domain errors of the registration system. */
public class RegistrationException extends RuntimeException {
    public RegistrationException(String message) {
        super(message);
    }
}
