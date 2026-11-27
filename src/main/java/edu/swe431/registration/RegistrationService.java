package edu.swe431.registration;

import edu.swe431.registration.exception.EntityNotFoundException;
import edu.swe431.registration.exception.InvalidCourseCodeException;
import edu.swe431.registration.exception.InvalidStudentIdException;
import edu.swe431.registration.exception.NotEnrolledException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Entry point of the course registration system. */
public class RegistrationService {

    /** A student may be enrolled (not waitlisted) in at most this many courses at once. */
    public static final int MAX_COURSES_PER_STUDENT = 6;

    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Course> courses = new HashMap<>();

    public void addStudent(Student student) {
        if (students.containsKey(student.getId())) {
            throw new IllegalArgumentException("Student already exists: " + student.getId());
        }
        students.put(student.getId(), student);
    }

    public void addCourse(Course course) {
        if (courses.containsKey(course.getCode())) {
            throw new IllegalArgumentException("Course already exists: " + course.getCode());
        }
        courses.put(course.getCode(), course);
    }

    public Student getStudent(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new EntityNotFoundException("Student not found: " + studentId);
        }
        return student;
    }

    public Course getCourse(String courseCode) {
        Course course = courses.get(courseCode);
        if (course == null) {
            throw new EntityNotFoundException("Course not found: " + courseCode);
        }
        return course;
    }

    /** Number of courses the student is enrolled in. Waitlist places are not counted. */
    public int getEnrolledCourseCount(Student student) {
        int count = 0;
        for (Course course : courses.values()) {
            if (course.isEnrolled(student)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Eligibility rules, checked in this order:
     * 1. the student must be active,
     * 2. the student must have completed every prerequisite of the course,
     * 3. the student must be enrolled in fewer than {@link #MAX_COURSES_PER_STUDENT} courses.
     */
    public Eligibility checkEligibility(Student student, Course course) {
        if (!student.isActive()) {
            return Eligibility.INACTIVE_STUDENT;
        }
        if (!student.getCompletedCourses().containsAll(course.getPrerequisites())) {
            return Eligibility.MISSING_PREREQUISITE;
        }
        if (getEnrolledCourseCount(student) >= MAX_COURSES_PER_STUDENT) {
            return Eligibility.COURSE_LIMIT_REACHED;
        }
        return Eligibility.ELIGIBLE;
    }

    /**
     * Enrolls a student in a course. This is the method analysed with a control-flow graph
     * in docs/TEST_DESIGN.md (decisions D1..D6).
     *
     * @throws InvalidStudentIdException  if the ID is malformed
     * @throws InvalidCourseCodeException if the course code is malformed
     * @throws EntityNotFoundException    if the student or course is not registered
     */
    public EnrollmentResult enroll(String studentId, String courseCode) {
        if (!Validator.isValidStudentId(studentId)) {                     // D1
            throw new InvalidStudentIdException(studentId);
        }
        if (!Validator.isValidCourseCode(courseCode)) {                   // D2
            throw new InvalidCourseCodeException(courseCode);
        }
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);

        if (course.hasStudent(student)) {                                 // D3
            return EnrollmentResult.REJECTED_DUPLICATE;
        }
        if (checkEligibility(student, course) != Eligibility.ELIGIBLE) {  // D4
            return EnrollmentResult.REJECTED_NOT_ELIGIBLE;
        }
        if (!course.isFull()) {                                           // D5
            course.addEnrolled(student);
            return EnrollmentResult.ENROLLED;
        }
        if (!course.isWaitlistFull()) {                                   // D6
            course.addToWaitlist(student);
            return EnrollmentResult.WAITLISTED;
        }
        return EnrollmentResult.REJECTED_WAITLIST_FULL;
    }

    /**
     * Withdraws a student from a course.
     * <ul>
     *   <li>If the student is enrolled, the seat is freed and the first eligible waitlisted
     *       student is promoted. The promoted student (if any) is returned.</li>
     *   <li>If the student is only waitlisted, they are removed from the waitlist; nobody is promoted.</li>
     *   <li>Otherwise a {@link NotEnrolledException} is thrown.</li>
     * </ul>
     */
    public Optional<Student> withdraw(String studentId, String courseCode) {
        if (!Validator.isValidStudentId(studentId)) {
            throw new InvalidStudentIdException(studentId);
        }
        if (!Validator.isValidCourseCode(courseCode)) {
            throw new InvalidCourseCodeException(courseCode);
        }
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);

        if (course.isEnrolled(student)) {
            course.removeEnrolled(student);
            return promoteFromWaitlist(course);
        }
        if (course.isWaitlisted(student)) {
            course.removeFromWaitlist(student);
            return Optional.empty();
        }
        throw new NotEnrolledException(studentId, courseCode);
    }

    /**
     * Promotes the first eligible student on the waitlist (FIFO order) into a free seat.
     * Students who are no longer eligible are skipped and keep their place on the waitlist.
     */
    Optional<Student> promoteFromWaitlist(Course course) {
        if (course.isFull()) {
            return Optional.empty();
        }
        for (Student candidate : new ArrayList<>(course.getWaitlist())) {
            if (checkEligibility(candidate, course) == Eligibility.ELIGIBLE) {
                course.removeFromWaitlist(candidate);
                course.addEnrolled(candidate);
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }
}
