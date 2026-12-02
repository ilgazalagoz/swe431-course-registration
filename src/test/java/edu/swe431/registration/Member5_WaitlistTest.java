package edu.swe431.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 5 - Waitlist and promotion.
 * Course under test: SWE431, capacity 1, waitlist capacity 3.
 */
@DisplayName("Member 5 - Waitlist and promotion")
class Member5_WaitlistTest {

    private RegistrationService service;
    private Course course;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        course = new Course("SWE431", 1, 3, Set.of());
        service.addCourse(course);
        for (String id : new String[]{"20230001", "20230002", "20230003", "20230004"}) {
            service.addStudent(new Student(id, "Student " + id));
        }
        service.enroll("20230001", "SWE431");   // takes the only seat
    }

    @Test
    void firstWaitlistedStudentIsPromotedAfterWithdrawal() {
        service.enroll("20230002", "SWE431");   // waitlist position 1
        service.enroll("20230003", "SWE431");   // waitlist position 2

        Optional<Student> promoted = service.withdraw("20230001", "SWE431");

        assertEquals("20230002", promoted.orElseThrow().getId());
        assertTrue(course.isEnrolled(service.getStudent("20230002")));
        assertEquals(List.of(service.getStudent("20230003")), course.getWaitlist());
    }

    @Test
    void ineligibleWaitlistedStudentIsSkipped() {
        service.enroll("20230002", "SWE431");
        service.enroll("20230003", "SWE431");
        service.getStudent("20230002").setActive(false);   // first in line is no longer eligible

        Optional<Student> promoted = service.withdraw("20230001", "SWE431");

        assertEquals("20230003", promoted.orElseThrow().getId());
        assertTrue(course.isWaitlisted(service.getStudent("20230002")), "skipped student keeps place");
    }

    @Test
    void requestWhenWaitlistIsFullIsRejected() {
        service.enroll("20230002", "SWE431");
        service.enroll("20230003", "SWE431");
        service.enroll("20230004", "SWE431");   // waitlist is now at its capacity of 3
        service.addStudent(new Student("20230005", "Student 20230005"));

        EnrollmentResult result = service.enroll("20230005", "SWE431");

        assertEquals(EnrollmentResult.REJECTED_WAITLIST_FULL, result);
        assertEquals(3, course.getWaitlist().size());
        assertFalse(course.hasStudent(service.getStudent("20230005")));
    }

    @Test
    void withdrawalWithEmptyWaitlistLeavesSeatFree() {
        Optional<Student> promoted = service.withdraw("20230001", "SWE431");

        assertTrue(promoted.isEmpty());
        assertFalse(course.isEnrolled(service.getStudent("20230001")));
        assertEquals(1, course.getAvailableSeats());
    }

    // promoteFromWaitlist basis path B1: D1 = T (no free seat).
    // withdraw() always frees a seat first, so the method is called directly.
    @Test
    void noPromotionWhenCourseIsStillFull() {
        service.enroll("20230002", "SWE431");

        Optional<Student> promoted = service.promoteFromWaitlist(course);

        assertTrue(promoted.isEmpty());
        assertEquals(List.of(service.getStudent("20230001")), course.getEnrolledStudents());
        assertEquals(List.of(service.getStudent("20230002")), course.getWaitlist());
    }

    // promoteFromWaitlist basis path B4: D3 = F, then the loop ends with nobody promoted.
    @Test
    void nobodyIsPromotedWhenNoWaitlistedStudentIsEligible() {
        service.enroll("20230002", "SWE431");
        service.getStudent("20230002").setActive(false);

        Optional<Student> promoted = service.withdraw("20230001", "SWE431");

        assertTrue(promoted.isEmpty());
        assertEquals(List.of(service.getStudent("20230002")), course.getWaitlist());
        assertEquals(1, course.getAvailableSeats());
    }
}
