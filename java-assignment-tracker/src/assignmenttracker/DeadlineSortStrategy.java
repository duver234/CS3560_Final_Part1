package assignmenttracker;

import java.text.*;
import java.util.*;

public class DeadlineSortStrategy implements SortStrategy {
    public void sort(List<Assignment> assignments) {
        Collections.sort(assignments,new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) { return a.getDueDate().compareTo(b.getDueDate()); }
        });
    }
}
