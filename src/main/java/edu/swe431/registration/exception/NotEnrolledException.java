package edu.swe431.registration.exception;

/** Thrown when a student tries to withdraw from a course they are neither enrolled in nor waitlisted for. */
public class NotEnrolledException extends RegistrationException {
    public NotEnrolledException(String studentId, String courseCode) {
        super("Student " + studentId + " is not enrolled in or waitlisted for " + courseCode);
    }
}
