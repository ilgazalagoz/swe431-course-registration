package edu.swe431.registration;

import edu.swe431.registration.exception.InvalidStudentIdException;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** A student. Two students are equal when their IDs are equal. */
public class Student {

    private final String id;
    private final String name;
    private boolean active;
    private final Set<String> completedCourses;

    public Student(String id, String name, boolean active, Set<String> completedCourses) {
        if (!Validator.isValidStudentId(id)) {
            throw new InvalidStudentIdException(id);
        }
        this.id = id;
        this.name = name;
        this.active = active;
        this.completedCourses = new HashSet<>(completedCourses);
    }

    /** Creates an active student with no completed courses. */
    public Student(String id, String name) {
        this(id, name, true, Set.of());
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<String> getCompletedCourses() {
        return Collections.unmodifiableSet(completedCourses);
    }

    public void addCompletedCourse(String courseCode) {
        completedCourses.add(courseCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        return id.equals(((Student) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Student{" + id + ", " + name + "}";
    }
}
