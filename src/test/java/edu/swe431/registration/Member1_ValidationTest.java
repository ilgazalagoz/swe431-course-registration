package edu.swe431.registration;

import edu.swe431.registration.exception.InvalidCourseCodeException;
import edu.swe431.registration.exception.InvalidStudentIdException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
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
    @ValueSource(strings = {"10000000", "99999999", "20231234"})
    void validStudentIdsAreAccepted(String id) {
        assertTrue(Validator.isValidStudentId(id));
    }

    // Length boundaries 7 and 9, leading zero, non-digit, whitespace, null and empty string.
    @ParameterizedTest(name = "invalid student ID: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"1234567", "123456789", "01234567", "1234567a", " 1234567", "1234 567"})
    void invalidStudentIdsAreRejected(String id) {
        assertFalse(Validator.isValidStudentId(id));
    }

    @ParameterizedTest(name = "course code \"{0}\" valid? {1}")
    @CsvSource({
            "SWE431, true",
            "ABC000, true",
            "swe431, false",   // lowercase letters
            "SW431,  false",   // only 2 letters
            "SWEE431, false",  // 4 letters
            "SWE43,  false",   // only 2 digits
            "SWE4310, false",  // 4 digits
            "431SWE, false"    // wrong order
    })
    void courseCodeFormat(String code, boolean expected) {
        assertEquals(expected, Validator.isValidCourseCode(code));
    }

    @Test
    void creatingStudentWithInvalidIdThrows() {
        assertThrows(InvalidStudentIdException.class, () -> new Student("0123", "Ali"));
    }

    // TODO (Member 1): ideas for more tests
    //  - Course constructor with invalid code throws InvalidCourseCodeException
    //  - service.enroll("1234567", "SWE431") throws InvalidStudentIdException and changes no state
    //  - null course code -> isValidCourseCode returns false
}
