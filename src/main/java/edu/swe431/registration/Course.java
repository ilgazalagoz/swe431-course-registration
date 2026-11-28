package edu.swe431.registration;

import edu.swe431.registration.exception.InvalidCourseCodeException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A course with a fixed capacity, a set of prerequisite course codes and a FIFO waitlist.
 * Capacity must be at least 1; waitlist capacity must be at least 0.
 */
public class Course {

    public static final int DEFAULT_WAITLIST_CAPACITY = 5;

    private final String code;
    private final int capacity;
    private final int waitlistCapacity;
    private final Set<String> prerequisites;
    private final List<Student> enrolled = new ArrayList<>();
    private final List<Student> waitlist = new ArrayList<>();

    public Course(String code, int capacity, int waitlistCapacity, Set<String> prerequisites) {
        if (!Validator.isValidCourseCode(code)) {
            throw new InvalidCourseCodeException(code);
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1, was " + capacity);
        }
        if (waitlistCapacity < 0) {
            throw new IllegalArgumentException("Waitlist capacity must be at least 0, was " + waitlistCapacity);
        }
        this.code = code;
        this.capacity = capacity;
        this.waitlistCapacity = waitlistCapacity;
        this.prerequisites = new HashSet<>(prerequisites);
    }

    /** Creates a course with the default waitlist capacity and no prerequisites. */
    public Course(String code, int capacity) {
        this(code, capacity, DEFAULT_WAITLIST_CAPACITY, Set.of());
    }

    public String getCode() {
        return code;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getWaitlistCapacity() {
        return waitlistCapacity;
    }

    public Set<String> getPrerequisites() {
        return Collections.unmodifiableSet(prerequisites);
    }

    public List<Student> getEnrolledStudents() {
        return Collections.unmodifiableList(enrolled);
    }

    /** Waitlist in FIFO order: index 0 is the first student to be promoted. */
    public List<Student> getWaitlist() {
        return Collections.unmodifiableList(waitlist);
    }

    public int getEnrolledCount() {
        return enrolled.size();
    }

    public int getAvailableSeats() {
        return capacity - enrolled.size();
    }

    /** A course is full when the number of enrolled students has reached its capacity. */
    public boolean isFull() {
        return enrolled.size() >= capacity;
    }

    public boolean isWaitlistFull() {
        return waitlist.size() >= waitlistCapacity;
    }

    public boolean isEnrolled(Student student) {
        return enrolled.contains(student);
    }

    public boolean isWaitlisted(Student student) {
        return waitlist.contains(student);
    }

    /** True when the student is either enrolled or on the waitlist. */
    public boolean hasStudent(Student student) {
        return isEnrolled(student) || isWaitlisted(student);
    }

    void addEnrolled(Student student) {
        enrolled.add(student);
    }

    void removeEnrolled(Student student) {
        enrolled.remove(student);
    }

    void addToWaitlist(Student student) {
        waitlist.add(student);
    }

    void removeFromWaitlist(Student student) {
        waitlist.remove(student);
    }
}
