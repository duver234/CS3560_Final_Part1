package assignmenttracker;

import java.text.*;
import java.util.*;

public class ProgressReport {
    private final int assigned;
    private final int completed;
    ProgressReport(int assigned, int completed) { this.assigned=assigned; this.completed=completed; }
    public int getAssigned() { return assigned; }
    public int getCompleted() { return completed; }
    public double getCompletionRate() { return assigned == 0 ? 0.0 : (double)completed/assigned; }
    public String toString() { return completed + "/" + assigned + " assignments complete (" + Math.round(getCompletionRate()*100) + "%)"; }
}
