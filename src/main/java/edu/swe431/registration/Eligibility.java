package edu.swe431.registration;

/** Result of an eligibility check. Checks are applied in the order listed below. */
public enum Eligibility {
    ELIGIBLE,
    INACTIVE_STUDENT,
    MISSING_PREREQUISITE,
    COURSE_LIMIT_REACHED
}
