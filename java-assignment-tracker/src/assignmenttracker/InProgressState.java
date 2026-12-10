package assignmenttracker;

import java.text.*;
import java.util.*;

public class InProgressState implements AssignmentState {
    public String getName() { return "In Progress"; }
    public void markComplete(Assignment a) { a.setState(new CompletedState()); }
    public void reopen(Assignment a) { /* Already open. */ }
}
