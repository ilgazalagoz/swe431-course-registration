package edu.swe431.registration;

import edu.swe431.registration.exception.InvalidCourseCodeException;
import edu.swe431.registration.exception.InvalidStudentIdException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 1 - Student ID and course code validation.
 * Rule: student ID = exactly 8 digits, first digit not 0. Course code = 3 uppercase letters + 3 digits.
 */
@DisplayName("Member 1 - ID and course code validation")
class Member1_ValidationTest {

    // Boundary values: smallest (10000000) and largest (99999999) valid 8-digit IDs.
    @ParameterizedTest(name = "valid student ID: \"{0}\"")
    @ValueSource(strings = {"10000000", "99999999"})
    void validStudentIdsAreAccepted(String id) {
        assertTrue(Validator.isValidStudentId(id));
    }

    // One value per invalid class: null, length boundaries 7 and 9, leading zero, non-digit.
    // Digit-range boundary: in ASCII '/' is just below '0' and ':' is just above '9',
    // so these catch an off-by-one in the check (c < '0' || c > '9').
    @ParameterizedTest(name = "invalid student ID: \"{0}\"")
    @NullSource
    @ValueSource(strings = {"1234567", "123456789", "01234567", "1234567a", "1234567/", "1234567:"})
    void invalidStudentIdsAreRejected(String id) {
        assertFalse(Validator.isValidStudentId(id));
    }

    // Equivalence classes and boundaries of the course code format (V2).
    @ParameterizedTest(name = "course code \"{0}\" valid? {1}")
    @CsvSource({
            "ABC000, true",    // lower boundary of both ranges
            "ZZZ999, true",    // upper boundary of both ranges
            ", false",         // null (empty CSV value is read as null)
            "swe431, false",   // lowercase letters
            "SW431,  false",   // only 2 letters
            "SWEE431, false",  // 4 letters
            "SWE43,  false",   // only 2 digits
            "SWE4310, false",  // 4 digits
            "SWE4A1, false"    // letter in digit part
    })
    void courseCodeFormat(String code, boolean expected) {
        assertEquals(expected, Validator.isValidCourseCode(code));
    }

    // CFG basis path P1: D1 = F (7-digit ID) -> InvalidStudentIdException, and no state change.
    @Test
    void enrollWithMalformedStudentIdThrowsAndChangesNoState() {
        RegistrationService service = new RegistrationService();
        Course swe431 = new Course("SWE431", 2);
        service.addCourse(swe431);
        service.addStudent(new Student("20230001", "Ali"));

        assertThrows(InvalidStudentIdException.class, () -> service.enroll("1234567", "SWE431"));
        assertTrue(swe431.getEnrolledStudents().isEmpty(), "enrolled list must stay empty");
        assertTrue(swe431.getWaitlist().isEmpty(), "waitlist must stay empty");
    }

    // CFG basis path P2: D1 = T, D2 = F (lowercase code) -> InvalidCourseCodeException, and no state change.
    @Test
    void enrollWithMalformedCourseCodeThrowsAndChangesNoState() {
        RegistrationService service = new RegistrationService();
        Course swe431 = new Course("SWE431", 2);
        service.addCourse(swe431);
        service.addStudent(new Student("20230001", "Ali"));

        assertThrows(InvalidCourseCodeException.class, () -> service.enroll("20230001", "swe431"));
        assertTrue(swe431.getEnrolledStudents().isEmpty(), "enrolled list must stay empty");
        assertTrue(swe431.getWaitlist().isEmpty(), "waitlist must stay empty");
    }
}
