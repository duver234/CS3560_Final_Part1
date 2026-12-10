package assignmenttracker;

import java.text.*;
import java.util.*;

public class Course implements ProgressComponent {
    private final String code;
    private final String title;
    private final List<Assignment> assignments = new ArrayList<Assignment>();

    Course(String code, String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Course title is required");
        this.code = code == null ? "" : code.trim();
        this.title = title.trim();
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public void addAssignment(Assignment assignment) {
        if (assignment == null) throw new IllegalArgumentException("Assignment is required");
        if (assignment.getCourse() != this) throw new IllegalArgumentException("Assignment belongs to a different course");
        if (!assignments.contains(assignment)) assignments.add(assignment);
    }
    public List<Assignment> getAssignments() { return Collections.unmodifiableList(assignments); }
    public ProgressReport getProgress() { return new ProgressAnalytics().calculate(this); }
    public int getAssignedCount() { return assignments.size(); }
    public int getCompletedCount() { int n=0; for (Assignment a:assignments) if (a.isCompleted()) n++; return n; }
}
