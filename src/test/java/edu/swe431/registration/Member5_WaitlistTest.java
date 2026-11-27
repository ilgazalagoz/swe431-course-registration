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

    // TODO (Member 5): ideas for more tests
    //  - Waitlist full (3 waiting) -> 4th request returns REJECTED_WAITLIST_FULL, size stays 3
    //  - Withdrawal with empty waitlist -> Optional.empty(), seat stays free
    //  - Nobody on the waitlist eligible -> Optional.empty(), waitlist unchanged
    //  - FIFO order kept: three students waitlisted, check getWaitlist() order
}
