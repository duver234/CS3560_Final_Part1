package assignmenttracker;

import java.text.*;
import java.util.*;

public class RescheduleAssignmentCommand implements Command {
    private final Assignment assignment;
    private final Date newDate;
    private Date previousDate;
    RescheduleAssignmentCommand(Assignment assignment, Date newDate) { this.assignment=assignment; this.newDate=new Date(newDate.getTime()); }
    public void execute() { previousDate=assignment.getDueDate(); assignment.setDueDate(newDate); }
    public void undo() { if (previousDate != null) assignment.setDueDate(previousDate); }
}
