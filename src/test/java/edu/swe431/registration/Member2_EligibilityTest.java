
package edu.swe431.registration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Member 2 - Eligibility and prerequisites")
class Member2_EligibilityTest {

    private static final String STUDENT = "20230001";
    private static final String TARGET = "SWE431";
    private static final String PREREQ = "SWE201";

    private RegistrationService createRuleService(
            boolean active,
            boolean prereqDone,
            int coursesAlreadyTaken,
            boolean seatAvailable,
            boolean waitlistSpace) {

        RegistrationService service = new RegistrationService();

        Student student = new Student(STUDENT, "Test Student", active,
                prereqDone ? Set.of(PREREQ) : Set.of());

        service.addStudent(student);
        service.addCourse(new Course(TARGET, 1, 1, Set.of(PREREQ)));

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

        return service;
    }

    private void fillWithOtherStudent(RegistrationService service, String id) {
        service.addStudent(new Student(id, "Other", true, Set.of(PREREQ)));
        service.enroll(id, TARGET);
    }

    // TEST 1: Enrollment decision table
    @ParameterizedTest(name = "{0}: active={1}, prereq={2}, taken={3}, seat={4}, waitlist={5} -> {6}")
    @CsvSource({
            "R1, false, true,  0, true,  true,  REJECTED_NOT_ELIGIBLE",
            "R2, true,  false, 0, true,  true,  REJECTED_NOT_ELIGIBLE",
            "R3, true,  true,  6, true,  true,  REJECTED_NOT_ELIGIBLE",
            "R4, true,  true,  5, true,  true,  ENROLLED",
            "R5, true,  true,  0, false, true,  WAITLISTED",
            "R6, true,  true,  0, false, false, REJECTED_WAITLIST_FULL"
    })
    void enrollmentDecisionTable(String rule, boolean active, boolean prereq, int taken,
                                 boolean seat, boolean waitlist, EnrollmentResult expected) {

        RegistrationService service =
                createRuleService(active, prereq, taken, seat, waitlist);

        Student student = service.getStudent(STUDENT);
        Course target = service.getCourse(TARGET);

        int enrolledBefore = service.getEnrolledCourseCount(student);
        int availableSeatsBefore = target.getAvailableSeats();
        int waitlistBefore = target.getWaitlist().size();

        EnrollmentResult result = service.enroll(STUDENT, TARGET);

        assertEquals(expected, result, "Rule " + rule);

        if (expected == EnrollmentResult.ENROLLED) {
            assertTrue(target.isEnrolled(student));
            assertEquals(enrolledBefore + 1,
                    service.getEnrolledCourseCount(student));
            assertEquals(availableSeatsBefore - 1,
                    target.getAvailableSeats());

        } else if (expected == EnrollmentResult.WAITLISTED) {
            assertTrue(target.isWaitlisted(student));
            assertEquals(enrolledBefore,
                    service.getEnrolledCourseCount(student));
            assertEquals(availableSeatsBefore,
                    target.getAvailableSeats());
            assertEquals(waitlistBefore + 1,
                    target.getWaitlist().size());

        } else {
            assertFalse(target.isEnrolled(student));
            assertFalse(target.isWaitlisted(student));
            assertEquals(enrolledBefore,
                    service.getEnrolledCourseCount(student));
            assertEquals(availableSeatsBefore,
                    target.getAvailableSeats());
            assertEquals(waitlistBefore,
                    target.getWaitlist().size());
        }
    }

    // TEST 2: Course limit boundary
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

    // TEST 3: Multiple prerequisites
    @Test
    void multiplePrerequisitesRequireAllToBeCompleted() {
        RegistrationService service = new RegistrationService();
        Student student = new Student(STUDENT, "Test Student", true, Set.of(PREREQ));
        Course target = new Course(TARGET, 10, 5, Set.of(PREREQ, "SWE202"));

        service.addStudent(student);
        service.addCourse(target);

        assertEquals(Eligibility.MISSING_PREREQUISITE,
                service.checkEligibility(student, target));
    }

    // TEST 4: Inactive student and prerequisite check order
    @Test
    void inactiveStudentIsRejectedBeforePrerequisiteCheck() {
        RegistrationService service = new RegistrationService();
        Student student = new Student(STUDENT, "Test Student", false, Set.of());
        Course target = new Course(TARGET, 10, 5, Set.of(PREREQ));

        service.addStudent(student);
        service.addCourse(target);

        assertEquals(Eligibility.INACTIVE_STUDENT,
                service.checkEligibility(student, target));
    }
}
