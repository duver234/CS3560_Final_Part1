package assignmenttracker;

import java.text.*;
import java.util.*;

public class NotStartedState implements AssignmentState {
    public String getName() { return "Not Started"; }
    public void markComplete(Assignment a) { a.setState(new CompletedState()); }
    public void reopen(Assignment a) { /* Already open. */ }
}
