package edu.swe431.registration;

import edu.swe431.registration.exception.NotEnrolledException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 4 - Course withdrawal.
 *
 * Test design summary (capacity of SWE431 = 1):
 *
 * | #  | Input class | Scenario                                              |
 * |----|-------------|-------------------------------------------------------|
 * | 1  | valid       | enrolled student withdraws -> seat freed              |
 * | 2  | invalid     | not enrolled / not waitlisted -> NotEnrolledException |
 * | 3  | valid       | withdrawal promotes the waitlisted student            |
 * | 4  | valid       | waitlisted student withdraws -> no promotion          |
 * | 5  | boundary    | 2 waitlisted, one seat opens -> only FIRST promoted   |
 * | 6  | boundary    | ineligible waitlist head is skipped, keeps its place  |
 */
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

    // TEST 1 [valid]
    // Why: withdrawing removes the student from the enrolled list, so
    // enrolledCount = 1 - 1 = 0 and availableSeats = capacity(1) - 0 = 1.
    // The waitlist is empty, so withdraw() must return Optional.empty().
    @Test
    @DisplayName("T1: Enrolled student withdraws -> seat is freed")
    void withdrawingEnrolledStudentFreesTheSeat() {
        service.enroll("20241021", "SWE431");

        Optional<Student> promoted = service.withdraw("20241021", "SWE431");

        assertTrue(promoted.isEmpty());
        assertFalse(course.isEnrolled(ecem));
        assertEquals(0, course.getEnrolledCount());
        assertEquals(1, course.getAvailableSeats());
    }

    // TEST 2 [invalid + exception assertion]
    // Why: Ecrin never enrolled nor joined the waitlist, so there is nothing
    // to withdraw from. The system must reject it with NotEnrolledException
    // and must not change any state (enrolledCount stays 0).
    @Test
    @DisplayName("T2: Not enrolled student withdraws -> NotEnrolledException")
    void withdrawingWhenNotEnrolledThrowsException() {
        assertThrows(
                NotEnrolledException.class,
                () -> service.withdraw("20241022", "SWE431")
        );

        assertEquals(0, course.getEnrolledCount());
        assertEquals(1, course.getAvailableSeats());
    }

    // TEST 3 [valid]
    // Why: capacity 1 -> Ecem takes the only seat, Ecrin goes to the waitlist.
    // When Ecem leaves, a seat opens and the waitlist head (Ecrin) must be
    // promoted automatically and returned by withdraw(). Seat count returns
    // to full (0 available) and the waitlist becomes empty.
    @Test
    @DisplayName("T3: Withdrawal promotes the waitlisted student")
    void withdrawingPromotesWaitlistedStudent() {
        service.enroll("20241021", "SWE431");
        service.enroll("20241022", "SWE431");

        Optional<Student> promoted = service.withdraw("20241021", "SWE431");

        assertEquals(Optional.of(ecrin), promoted);
        assertFalse(course.isEnrolled(ecem));
        assertTrue(course.isEnrolled(ecrin));
        assertFalse(course.isWaitlisted(ecrin));

        assertEquals(1, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
        assertTrue(course.getWaitlist().isEmpty());
    }

    // TEST 4 [valid]
    // Why: a waitlisted student does not occupy a seat. Leaving the waitlist
    // must only remove that student; the enrolled student (Ecem) keeps the
    // seat, so enrolledCount stays 1, availableSeats stays 0 and nobody is
    // promoted (Optional.empty()).
    @Test
    @DisplayName("T4: Waitlisted student withdraws -> removed, nobody promoted")
    void withdrawingWaitlistedStudentRemovesThemFromWaitlist() {
        service.enroll("20241021", "SWE431");
        service.enroll("20241023", "SWE431");

        Optional<Student> promoted = service.withdraw("20241023", "SWE431");

        assertTrue(promoted.isEmpty());
        assertTrue(course.isEnrolled(ecem));
        assertFalse(course.isWaitlisted(selin));
        assertFalse(course.isEnrolled(selin));

        assertEquals(1, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
        assertTrue(course.getWaitlist().isEmpty());
    }

    // TEST 5 [boundary: waitlist size 2, exactly one seat opens]
    // Why: one seat opens, so exactly ONE student may be promoted. FIFO says
    // the earliest waitlisted student (Ecrin) wins; Selin must stay on the
    // waitlist. This detects a defect where everyone or the wrong student is
    // promoted.
    @Test
    @DisplayName("T5: Only the FIRST of several waitlisted students is promoted")
    void onlyFirstWaitlistedStudentIsPromoted() {
        service.enroll("20241021", "SWE431"); // enrolled
        service.enroll("20241022", "SWE431"); // waitlist #1
        service.enroll("20241023", "SWE431"); // waitlist #2

        Optional<Student> promoted = service.withdraw("20241021", "SWE431");

        assertEquals(Optional.of(ecrin), promoted);
        assertTrue(course.isEnrolled(ecrin));
        assertFalse(course.isEnrolled(selin));
        assertTrue(course.isWaitlisted(selin));

        assertEquals(1, course.getEnrolledCount());
        assertEquals(0, course.getAvailableSeats());
        assertEquals(1, course.getWaitlist().size());
    }

    // TEST 6 [boundary: ineligible student at the head of the waitlist]
    // Why: promoteFromWaitlist() skips students who are no longer eligible and
    // they keep their place. Ecrin (waitlist #1) becomes inactive, so Selin
    // (waitlist #2) must be promoted instead, and Ecrin must remain on the
    // waitlist. This is the most rule-heavy part of withdrawal.
    @Test
    @DisplayName("T6: Inactive waitlist head is skipped, next student promoted")
    void ineligibleWaitlistHeadIsSkippedAndKeepsItsPlace() {
        service.enroll("20241021", "SWE431"); // enrolled
        service.enroll("20241022", "SWE431"); // waitlist #1
        service.enroll("20241023", "SWE431"); // waitlist #2
        ecrin.setActive(false);

        Optional<Student> promoted = service.withdraw("20241021", "SWE431");

        assertEquals(Optional.of(selin), promoted);
        assertTrue(course.isEnrolled(selin));
        assertEquals(List.of(ecrin), course.getWaitlist());
        assertEquals(1, course.getEnrolledCount());
    }
}