package assignmenttracker;

import java.text.*;
import java.util.*;

public class Student {
    private final String name;
    private final AssignmentTracker tracker;
    private SortStrategy sortStrategy = new DeadlineSortStrategy();

    Student(String name, AssignmentTracker tracker) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Student name is required");
        if (tracker == null) throw new IllegalArgumentException("Assignment tracker is required");
        this.name = name;
        this.tracker = tracker;
    }

    public String getName() { return name; }
    public AssignmentTracker getTracker() { return tracker; }
    public void setSortStrategy(SortStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Sort strategy is required");
        sortStrategy = strategy;
    }

    public List<Assignment> getSortedAssignments() {
        List<Assignment> result = new ArrayList<Assignment>(tracker.getAssignments());
        sortStrategy.sort(result);
        return result;
    }

    public List<CalendarEvent> viewCalendar() {
        List<CalendarEvent> events = new ArrayList<CalendarEvent>();
        CalendarAdapter adapter = new CalendarAdapter();
        for (Assignment assignment : tracker.getAssignments()) events.add(adapter.toEvent(assignment));
        Collections.sort(events, new Comparator<CalendarEvent>() {
            public int compare(CalendarEvent a, CalendarEvent b) { return a.getStart().compareTo(b.getStart()); }
        });
        return events;
    }
}
