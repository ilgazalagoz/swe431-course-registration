package edu.swe431.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 3 - Course capacity and duplicate enrollment.
 * Course under test: SWE431 with capacity 2.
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

    // Boundary: capacity - 1 seats taken, the last seat must still be given out.
    @Test
    void lastFreeSeatIsGivenToStudent() {
        service.enroll("20230001", "SWE431");

        assertEquals(EnrollmentResult.ENROLLED, service.enroll("20230002", "SWE431"));
        assertEquals(2, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
    }

    /**
     * REGRESSION TEST (see docs/REGRESSION.md).
     * Defect: Course.isFull() used "enrolled.size() > capacity", so a full course accepted one extra student.
     * Boundary: capacity + 1 -> the third student must go to the waitlist, never above capacity.
     */
    @Test
    @Tag("regression")
    void studentIsWaitlistedWhenCourseIsExactlyFull() {
        service.enroll("20230001", "SWE431");
        service.enroll("20230002", "SWE431");

        assertEquals(EnrollmentResult.WAITLISTED, service.enroll("20230003", "SWE431"));
        assertEquals(2, course.getEnrolledCount());
        assertEquals(1, course.getWaitlist().size());
    }

    @Test
    void enrollingTwiceInSameCourseIsRejectedAndStateUnchanged() {
        service.enroll("20230001", "SWE431");

        assertEquals(EnrollmentResult.REJECTED_DUPLICATE, service.enroll("20230001", "SWE431"));
        assertEquals(1, course.getEnrolledCount());
        assertTrue(course.getWaitlist().isEmpty());
    }

    // TODO (Member 3): ideas for more tests
    //  - new Course("SWE431", 0) throws IllegalArgumentException (capacity boundary 0 / 1)
    //  - Waitlisted student enrolls again -> REJECTED_DUPLICATE, waitlist size unchanged
    //  - Course with capacity 1 (minimum valid) accepts exactly one student
}
