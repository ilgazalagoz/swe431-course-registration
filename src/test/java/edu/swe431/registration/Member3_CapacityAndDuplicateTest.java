package edu.swe431.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 3 - Course capacity and duplicate enrollment.
 * Course under test: SWE431 with capacity 2.
 *
 * Techniques: boundary value analysis on the enrolled count (capacity - 1, capacity) and on the capacity
 * argument itself (0, 1), and equivalence partitioning of the duplicate case (student enrolled / waitlisted).
 * Rules: C1, C2, C3 (see docs/TEST_DESIGN.md).
 */
@DisplayName("Member 3 - Capacity and duplicate enrollment")
class Member3_CapacityAndDuplicateTest {

    private RegistrationService service;
    private Course course;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        course = new Course("SWE431", 2);
        service.addCourse(course);
        for (String id : new String[]{"20230001", "20230002", "20230003"}) {
            service.addStudent(new Student(id, "Student " + id));
        }
    }

    /**
     * Boundary value analysis: enrolled count = capacity - 1 (on the boundary, below full).
     * Expected: the last free seat is given out (rule C2), so the course becomes exactly full.
     */
    @Test
    @DisplayName("C2: last free seat (capacity - 1 enrolled) -> ENROLLED")
    void lastFreeSeatIsGivenToStudent() {
        // Arrange
        service.enroll("20230001", "SWE431");

        // Act
        EnrollmentResult result = service.enroll("20230002", "SWE431");

        // Assert
        assertEquals(EnrollmentResult.ENROLLED, result);
        assertEquals(2, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
    }

    /**
     * REGRESSION TEST (see docs/REGRESSION.md).
     * Defect: Course.isFull() used "enrolled.size() > capacity", so a full course accepted one extra student.
     * Boundary value analysis: enrolled count = capacity -> the next student must go to the waitlist,
     * never above capacity.
     */
    @Test
    @Tag("regression")
    @DisplayName("C2 regression: course exactly full (enrolled = capacity) -> WAITLISTED")
    void studentIsWaitlistedWhenCourseIsExactlyFull() {
        // Arrange
        service.enroll("20230001", "SWE431");
        service.enroll("20230002", "SWE431");

        // Act
        EnrollmentResult result = service.enroll("20230003", "SWE431");

        // Assert
        assertEquals(EnrollmentResult.WAITLISTED, result);
        assertEquals(2, course.getEnrolledCount());
        assertEquals(1, course.getWaitlist().size());
    }

    /**
     * Equivalence partitioning (duplicate class 1: student already enrolled).
     * Expected: REJECTED_DUPLICATE (rule C3) and no state change.
     */
    @Test
    @DisplayName("C3: already enrolled student enrolling again -> REJECTED_DUPLICATE, state unchanged")
    void enrollingTwiceInSameCourseIsRejectedAndStateUnchanged() {
        // Arrange
        service.enroll("20230001", "SWE431");

        // Act
        EnrollmentResult result = service.enroll("20230001", "SWE431");

        // Assert
        assertEquals(EnrollmentResult.REJECTED_DUPLICATE, result);
        assertEquals(1, course.getEnrolledCount());
        assertTrue(course.getWaitlist().isEmpty());
    }

    /**
     * Equivalence partitioning (duplicate class 2: student already waitlisted).
     * Expected: REJECTED_DUPLICATE (rule C3); the student keeps exactly one waitlist entry.
     */
    @Test
    @DisplayName("C3: already waitlisted student enrolling again -> REJECTED_DUPLICATE, waitlist unchanged")
    void waitlistedStudentEnrollingAgainIsRejectedAndWaitlistUnchanged() {
        // Arrange
        service.enroll("20230001", "SWE431");
        service.enroll("20230002", "SWE431");
        assertEquals(EnrollmentResult.WAITLISTED, service.enroll("20230003", "SWE431"));

        // Act
        EnrollmentResult result = service.enroll("20230003", "SWE431");

        // Assert
        assertEquals(EnrollmentResult.REJECTED_DUPLICATE, result);
        assertEquals(2, course.getEnrolledCount());
        assertEquals(1, course.getWaitlist().size());
    }

    /**
     * Boundary value analysis on the capacity argument: 1 is the smallest valid value (rule C1).
     * Expected: exactly one student is enrolled, the second goes to the waitlist.
     */
    @Test
    @DisplayName("C1/C2: minimum capacity 1 accepts exactly one student")
    void courseWithMinimumCapacityAcceptsExactlyOneStudent() {
        // Arrange
        Course tiny = new Course("SWE101", 1);
        service.addCourse(tiny);

        // Act
        EnrollmentResult first = service.enroll("20230001", "SWE101");
        EnrollmentResult second = service.enroll("20230002", "SWE101");

        // Assert
        assertEquals(EnrollmentResult.ENROLLED, first);
        assertEquals(EnrollmentResult.WAITLISTED, second);
        assertEquals(1, tiny.getEnrolledCount());
    }

    /**
     * Boundary value analysis on the capacity argument: 0 is the largest invalid value (rule C1).
     * Exception assertion: construction must fail.
     */
    @Test
    @DisplayName("C1: capacity 0 -> IllegalArgumentException")
    void courseWithZeroCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Course("SWE101", 0));
    }
}