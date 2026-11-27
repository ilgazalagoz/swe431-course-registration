package edu.swe431.registration;

/**
 * Format rules for identifiers.
 * <ul>
 *   <li>Student ID: exactly 8 ASCII digits, first digit is not 0 (e.g. 20231234).</li>
 *   <li>Course code: exactly 3 uppercase ASCII letters followed by 3 ASCII digits (e.g. SWE431).</li>
 * </ul>
 */
public final class Validator {

    public static final int STUDENT_ID_LENGTH = 8;

    private Validator() {
    }

    public static boolean isValidStudentId(String id) {
        if (id == null || id.length() != STUDENT_ID_LENGTH) {
            return false;
        }
        if (id.charAt(0) == '0') {
            return false;
        }
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidCourseCode(String code) {
        return code != null && code.matches("[A-Z]{3}[0-9]{3}");
    }
}
