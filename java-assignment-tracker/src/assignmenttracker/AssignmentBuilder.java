package assignmenttracker;

import java.text.*;
import java.util.*;

public class AssignmentBuilder {
    private String title;
    private Course course;
    private Date dueDate;
    private Priority priority = Priority.MEDIUM;
    private Reminder reminder;
    public AssignmentBuilder withTitle(String title) { this.title=title; return this; }
    public AssignmentBuilder forCourse(Course course) { this.course=course; return this; }
    public AssignmentBuilder due(Date dueDate) { this.dueDate=dueDate; return this; }
    public AssignmentBuilder priority(Priority priority) { this.priority=priority; return this; }
    public AssignmentBuilder reminder(Reminder reminder) { this.reminder=reminder; return this; }
    public Assignment build() { return new Assignment(title,course,dueDate,priority,reminder); }
}
