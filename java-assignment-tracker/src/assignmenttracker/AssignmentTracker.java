package assignmenttracker;

import java.text.*;
import java.util.*;

public class AssignmentTracker {
    private final List<Course> courses = new ArrayList<Course>();
    private final Semester semester;

    AssignmentTracker(Semester semester) {
        if (semester == null) throw new IllegalArgumentException("Semester is required");
        this.semester = semester;
        this.courses.addAll(semester.getCourses());
    }

    public void addCourse(Course course) {
        if (course == null) throw new IllegalArgumentException("Course is required");
        if (!courses.contains(course)) {
            courses.add(course);
            semester.addCourse(course);
        }
    }

    void removeCourse(Course course) {
        courses.remove(course);
        semester.removeCourse(course);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public Semester getSemester() { return semester; }

    public List<Assignment> getAssignments() {
        List<Assignment> assignments = new ArrayList<Assignment>();
        for (Course course : courses) assignments.addAll(course.getAssignments());
        return assignments;
    }
}
