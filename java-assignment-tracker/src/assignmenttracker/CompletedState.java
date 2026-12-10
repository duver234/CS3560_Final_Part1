package assignmenttracker;

import java.text.*;
import java.util.*;

public class CompletedState implements AssignmentState {
    public String getName() { return "Completed"; }
    public void markComplete(Assignment a) { /* Already complete. */ }
    public void reopen(Assignment a) { a.setState(new InProgressState()); }
}
