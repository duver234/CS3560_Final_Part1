package assignmenttracker;

import java.text.*;
import java.util.*;

public class PrioritySortStrategy implements SortStrategy {
    public void sort(List<Assignment> assignments) {
        Collections.sort(assignments,new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) {
                int rank=Integer.compare(b.getPriority().ordinal(),a.getPriority().ordinal());
                return rank != 0 ? rank : a.getDueDate().compareTo(b.getDueDate());
            }
        });
    }
}
