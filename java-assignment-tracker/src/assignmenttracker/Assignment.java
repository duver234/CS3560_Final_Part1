package assignmenttracker;

import java.text.*;
import java.util.*;

public class Assignment implements ProgressComponent {
    private final String title;
    private final Course course;
    private Date dueDate;
    private final Priority priority;
    private final Reminder reminder;
    private AssignmentState state = new NotStartedState();

    Assignment(String title, Course course, Date dueDate, Priority priority, Reminder reminder) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Assignment title is required");
        if (course == null) throw new IllegalArgumentException("Course is required");
        if (dueDate == null) throw new IllegalArgumentException("Due date is required");
        this.title=title.trim(); this.course=course; this.dueDate=new Date(dueDate.getTime());
        this.priority=priority == null ? Priority.MEDIUM : priority; this.reminder=reminder;
    }

    public String getTitle() { return title; }
    public Course getCourse() { return course; }
    public Date getDueDate() { return new Date(dueDate.getTime()); }
    void setDueDate(Date dueDate) { if (dueDate == null) throw new IllegalArgumentException("Due date is required"); this.dueDate=new Date(dueDate.getTime()); }
    public Priority getPriority() { return priority; }
    public Reminder getReminder() { return reminder; }
    public String getStatus() { return state.getName(); }
    public AssignmentState getState() { return state; }
    void setState(AssignmentState state) { if (state == null) throw new IllegalArgumentException("State is required"); this.state=state; }
    public void markComplete() { state.markComplete(this); }
    public void reopen() { state.reopen(this); }
    public boolean isCompleted() { return state instanceof CompletedState; }
    public boolean isOverdue() { return !isCompleted() && dueDate.before(new Date()); }
    public int getAssignedCount() { return 1; }
    public int getCompletedCount() { return isCompleted() ? 1 : 0; }
}
