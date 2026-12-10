package assignmenttracker;

import java.text.*;
import java.util.*;

public class MarkCompleteCommand implements Command {
    private final Assignment assignment;
    private AssignmentState previousState;
    MarkCompleteCommand(Assignment assignment) { this.assignment=assignment; }
    public void execute() { previousState=assignment.getState(); assignment.markComplete(); }
    public void undo() { if (previousState != null) assignment.setState(previousState); }
}
