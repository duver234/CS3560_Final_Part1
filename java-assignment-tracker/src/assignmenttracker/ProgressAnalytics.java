package assignmenttracker;

import java.text.*;
import java.util.*;

public class ProgressAnalytics {
    public ProgressReport calculate(ProgressComponent component) {
        if (component == null) throw new IllegalArgumentException("Progress component is required");
        return new ProgressReport(component.getAssignedCount(),component.getCompletedCount());
    }
}
