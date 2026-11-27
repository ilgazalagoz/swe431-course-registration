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
    private Student ali;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        course = new Course("SWE431", 2);
        service.addCourse(course);
        ali = new Student("20230001", "Ali");
        service.addStudent(ali);
        service.addStudent(new Student("20230002", "Ayse"));
    }

    @Test
    void withdrawingEnrolledStudentFreesTheSeat() {
        service.enroll("20230001", "SWE431");

        service.withdraw("20230001", "SWE431");

        assertFalse(course.isEnrolled(ali));
        assertEquals(0, course.getEnrolledCount());
        assertEquals(2, course.getAvailableSeats());
    }

    // EXCEPTION ASSERTION: withdrawing from a course you never registered for must fail.
    @Test
    void withdrawingWhenNotEnrolledThrows() {
        NotEnrolledException ex = assertThrows(NotEnrolledException.class,
                () -> service.withdraw("20230002", "SWE431"));

        assertTrue(ex.getMessage().contains("20230002"));
        assertEquals(0, course.getEnrolledCount());
    }

    // TODO (Member 4): ideas for more tests
    //  - Waitlisted student withdraws -> removed from waitlist, enrolled list unchanged, nobody promoted
    //  - withdraw with invalid course code "swe431" -> InvalidCourseCodeException
    //  - Withdraw and enroll again -> ENROLLED (seat really became free)
    //  - Withdrawing twice -> second call throws NotEnrolledException
}
