package edu.swe431.registration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 2 - Enrollment eligibility and prerequisites.
 * Contains the enrollment DECISION TABLE (see docs/TEST_DESIGN.md, section 3).
 */
@DisplayName("Member 2 - Eligibility and prerequisites")
class Member2_EligibilityTest {

    private static final String STUDENT = "20230001";
    private static final String TARGET = "SWE431";
    private static final String PREREQ = "SWE201";

    /**
     * Builds the situation described by one decision-table column and calls enroll().
     * Target course: capacity 1, waitlist capacity 1, prerequisite SWE201.
     */
    private EnrollmentResult runRule(boolean active, boolean prereqDone, int coursesAlreadyTaken,
                                     boolean seatAvailable, boolean waitlistSpace) {
        RegistrationService service = new RegistrationService();
        Student student = new Student(STUDENT, "Test Student", true,
                prereqDone ? Set.of(PREREQ) : Set.of());
        service.addStudent(student);
        service.addCourse(new Course(TARGET, 1, 1, Set.of(PREREQ)));

        // Put the student into N other courses (FIL101, FIL102, ...).
        for (int i = 1; i <= coursesAlreadyTaken; i++) {
            String code = "FIL10" + i;
            service.addCourse(new Course(code, 10));
            service.enroll(STUDENT, code);
        }
        if (!seatAvailable) {
            fillWithOtherStudent(service, "20239001");
        }
        if (!waitlistSpace) {
            fillWithOtherStudent(service, "20239002");
        }
        student.setActive(active);
        return service.enroll(STUDENT, TARGET);
    }

    private void fillWithOtherStudent(RegistrationService service, String id) {
        service.addStudent(new Student(id, "Other", true, Set.of(PREREQ)));
        service.enroll(id, TARGET);
    }

    @ParameterizedTest(name = "{0}: active={1}, prereq={2}, taken={3}, seat={4}, waitlist={5} -> {6}")
    @CsvSource({
            // rule, active, prereq, taken, seat,  waitlist, expected
            "R1, false, true,  0, true,  true,  REJECTED_NOT_ELIGIBLE",
            "R2, true,  false, 0, true,  true,  REJECTED_NOT_ELIGIBLE",
            "R3, true,  true,  6, true,  true,  REJECTED_NOT_ELIGIBLE",
            "R4, true,  true,  5, true,  true,  ENROLLED",
            "R5, true,  true,  0, false, true,  WAITLISTED",
            "R6, true,  true,  0, false, false, REJECTED_WAITLIST_FULL"
    })
    void enrollmentDecisionTable(String rule, boolean active, boolean prereq, int taken,
                                 boolean seat, boolean waitlist, EnrollmentResult expected) {
        assertEquals(expected, runRule(active, prereq, taken, seat, waitlist), "Rule " + rule);
    }

    // Boundary of the course limit (MAX = 6): 5 courses -> still eligible, 6 -> limit reached.
    @ParameterizedTest(name = "{0} courses taken -> {1}")
    @CsvSource({"0, ELIGIBLE", "5, ELIGIBLE", "6, COURSE_LIMIT_REACHED"})
    void courseLimitBoundary(int taken, Eligibility expected) {
        RegistrationService service = new RegistrationService();
        Student student = new Student(STUDENT, "Test Student");
        service.addStudent(student);
        for (int i = 1; i <= taken; i++) {
            service.addCourse(new Course("FIL10" + i, 10));
            service.enroll(STUDENT, "FIL10" + i);
        }
        Course target = new Course(TARGET, 10);
        service.addCourse(target);

        assertEquals(expected, service.checkEligibility(student, target));
    }

    // TODO (Member 2): ideas for more tests
    //  - Course with 2 prerequisites, student completed only 1 -> MISSING_PREREQUISITE
    //  - Inactive student who also misses a prerequisite -> INACTIVE_STUDENT (check order matters)
    //  - Rejected student: course enrolled count stays 0 (state check)
    //  - CFG basis path tests for enroll() -> map them in docs/TEST_DESIGN.md section 4
}
