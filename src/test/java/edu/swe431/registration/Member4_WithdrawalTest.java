package edu.swe431.registration;

import edu.swe431.registration.exception.NotEnrolledException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Member 4 - Course withdrawal. */
@DisplayName("Member 4 - Withdrawal")
class Member4_WithdrawalTest {

    private RegistrationService service;
    private Course course;
    private Student ecem;
    private Student ecrin;
    private Student selin;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();

        course = new Course("SWE431", 1);
        service.addCourse(course);

        ecem = new Student("20241021", "Ecem");
        ecrin = new Student("20241022", "Ecrin");
        selin = new Student("20241023", "Selin");

        service.addStudent(ecem);
        service.addStudent(ecrin);
        service.addStudent(selin);
    }

    // TEST 1: Withdrawing an enrolled student frees the seat.
    @Test
    void withdrawingEnrolledStudentFreesTheSeat() {
        service.enroll("20241021", "SWE431");

        service.withdraw("20241021", "SWE431");

        assertFalse(course.isEnrolled(ecem));
        assertEquals(0, course.getEnrolledCount());
        assertEquals(1, course.getAvailableSeats());
    }

    // TEST 2: Withdrawing when not enrolled or waitlisted throws an exception.
    @Test
    void withdrawingWhenNotEnrolledThrowsException() {
        assertThrows(
                NotEnrolledException.class,
                () -> service.withdraw("20241022", "SWE431")
        );

        assertEquals(0, course.getEnrolledCount());
    }

    // TEST 3: The first waitlisted student is promoted after withdrawal.
    @Test
    void withdrawingPromotesFirstWaitlistedStudent() {
        service.enroll("20241021", "SWE431");
        service.enroll("20241022", "SWE431");

        service.withdraw("20241021", "SWE431");

        assertFalse(course.isEnrolled(ecem));
        assertTrue(course.isEnrolled(ecrin));
        assertFalse(course.isWaitlisted(ecrin));

        assertEquals(1, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
        assertTrue(course.getWaitlist().isEmpty());
    }

    // TEST 4: Withdrawing a waitlisted student removes them without promoting anyone.
    @Test
    void withdrawingWaitlistedStudentRemovesThemFromWaitlist() {
        service.enroll("20241021", "SWE431");
        service.enroll("20241023", "SWE431");

        service.withdraw("20241023", "SWE431");

        assertTrue(course.isEnrolled(ecem));
        assertFalse(course.isWaitlisted(selin));

        assertEquals(1, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
        assertTrue(course.getWaitlist().isEmpty());
    }
}
