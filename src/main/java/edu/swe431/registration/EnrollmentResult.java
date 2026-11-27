package edu.swe431.registration;

/** Outcome of an enrollment request. */
public enum EnrollmentResult {
    ENROLLED,
    WAITLISTED,
    REJECTED_DUPLICATE,
    REJECTED_NOT_ELIGIBLE,
    REJECTED_WAITLIST_FULL
}
