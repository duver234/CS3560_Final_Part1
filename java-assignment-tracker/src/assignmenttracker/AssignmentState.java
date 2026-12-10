package assignmenttracker;

import java.text.*;
import java.util.*;

public interface AssignmentState {
    String getName();
    void markComplete(Assignment assignment);
    void reopen(Assignment assignment);
}
