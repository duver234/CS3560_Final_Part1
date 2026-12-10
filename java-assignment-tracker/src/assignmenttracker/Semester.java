package assignmenttracker;

import java.text.*;
import java.util.*;

public class Semester implements ProgressComponent {
    private final String name;
    private final List<Course> courses = new ArrayList<Course>();

    Semester(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Semester name is required");
        this.name = name;
    }

    public String getName() { return name; }
    public void addCourse(Course course) { if (!courses.contains(course)) courses.add(course); }
    public List<Course> getCourses() { return Collections.unmodifiableList(courses); }
    public ProgressReport getProgress() { return new ProgressAnalytics().calculate(this); }
    void removeCourse(Course course) { courses.remove(course); }
    public int getAssignedCount() { int n=0; for (Course c:courses) n+=c.getAssignedCount(); return n; }
    public int getCompletedCount() { int n=0; for (Course c:courses) n+=c.getCompletedCount(); return n; }
}
