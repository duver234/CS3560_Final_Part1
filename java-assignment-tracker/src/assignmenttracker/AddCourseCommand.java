package assignmenttracker;

import java.text.*;
import java.util.*;

public class AddCourseCommand implements Command {
    private final AssignmentTracker receiver;
    private final Course course;
    AddCourseCommand(AssignmentTracker receiver, Course course) { this.receiver=receiver; this.course=course; }
    public void execute() { receiver.addCourse(course); }
    public void undo() { receiver.removeCourse(course); }
}
