package org.example;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AssignmentTrackerTest {
    private Semester semester;
    private AssignmentTracker tracker;
    private Course biology;
    private Course history;

    @BeforeEach
    void setUp() {
        semester = new Semester("Fall 2026");
        tracker = new AssignmentTracker(semester);
        biology = new Course("BIO 101", "Biology");
        history = new Course("HIST 202", "History");
        tracker.addCourse(biology);
        tracker.addCourse(history);
    }

    @Test
    void builderUsesOptionalDefaultsAndAcceptsReminder() {
        Date due = daysFromNow(3);
        Reminder reminder = new Reminder(daysFromNow(2), "Start the reading");
        Assignment assignment = new AssignmentBuilder().withTitle("Reading notes")
                .forCourse(biology).due(due).reminder(reminder).build();

        assertEquals(Priority.MEDIUM, assignment.getPriority());
        assertSame(reminder, assignment.getReminder());
        assertEquals("Not Started", assignment.getStatus());
    }

    @Test
    void stateCanCompleteReopenAndCalculateOverdue() {
        Assignment assignment = assignment("Lab report", biology, daysFromNow(-1), Priority.HIGH);
        assertTrue(assignment.isOverdue());
        assignment.markComplete();
        assertEquals("Completed", assignment.getStatus());
        assertFalse(assignment.isOverdue());
        assignment.reopen();
        assertEquals("In Progress", assignment.getStatus());
        assertTrue(assignment.isOverdue());
    }

    @Test
    void compositeAggregatesProgressFromSemesterThroughCourses() {
        Assignment first = assignment("Worksheet", biology, daysFromNow(1), Priority.LOW);
        assignment("Essay", history, daysFromNow(4), Priority.MEDIUM);
        first.markComplete();

        ProgressReport report = new ProgressAnalytics().calculate(semester);
        assertEquals(2, report.getAssigned());
        assertEquals(1, report.getCompleted());
        assertEquals(0.5, report.getCompletionRate(), 0.0001);
        assertEquals(1, biology.getProgress().getCompleted());
    }

    @Test
    void deadlineAndPriorityStrategiesSortSameAssignments() {
        Assignment soonLow = assignment("Soon low", biology, daysFromNow(1), Priority.LOW);
        Assignment laterHigh = assignment("Later high", history, daysFromNow(5), Priority.HIGH);
        List<Assignment> items = new ArrayList<Assignment>(Arrays.asList(laterHigh, soonLow));

        new DeadlineSortStrategy().sort(items);
        assertSame(soonLow, items.get(0));
        new PrioritySortStrategy().sort(items);
        assertSame(laterHigh, items.get(0));
    }

    @Test
    void commandsExecuteAndUndoCourseCompletionAndReschedule() {
        Course chemistry = new Course("CHEM 101", "Chemistry");
        Command addCourse = new AddCourseCommand(tracker, chemistry);
        addCourse.execute();
        assertTrue(tracker.getCourses().contains(chemistry));
        addCourse.undo();
        assertFalse(tracker.getCourses().contains(chemistry));

        Assignment assignment = assignment("Quiz", biology, daysFromNow(2), Priority.MEDIUM);
        Command complete = new MarkCompleteCommand(assignment);
        complete.execute();
        assertEquals("Completed", assignment.getStatus());
        complete.undo();
        assertEquals("Not Started", assignment.getStatus());

        Date original = assignment.getDueDate();
        Command reschedule = new RescheduleAssignmentCommand(assignment, daysFromNow(8));
        reschedule.execute();
        assertNotEquals(original, assignment.getDueDate());
        reschedule.undo();
        assertEquals(original, assignment.getDueDate());
    }

    @Test
    void schedulerNotifiesObserversOnceWhenReminderIsDue() {
        Reminder reminder = new Reminder(daysFromNow(-1), "Assignment due soon");
        final List<Reminder> received = new ArrayList<Reminder>();
        ReminderScheduler scheduler = new ReminderScheduler();
        scheduler.addObserver(received::add);

        scheduler.schedule(reminder);
        scheduler.fireDueReminders(new Date());
        scheduler.fireDueReminders(new Date());

        assertEquals(1, received.size());
        assertSame(reminder, received.get(0));
    }

    @Test
    void calendarAdapterProducesOneHourCalendarEvent() {
        Assignment assignment = assignment("Chapter review", biology, daysFromNow(3), Priority.MEDIUM);
        CalendarEvent event = new CalendarAdapter().toEvent(assignment);

        assertEquals(assignment.getTitle(), event.getTitle());
        assertEquals(assignment.getDueDate(), event.getStart());
        assertEquals(60 * 60 * 1000L, event.getEnd().getTime() - event.getStart().getTime());
    }

    private Assignment assignment(String title, Course course, Date due, Priority priority) {
        Assignment assignment = new AssignmentBuilder().withTitle(title).forCourse(course)
                .due(due).priority(priority).build();
        course.addAssignment(assignment);
        return assignment;
    }

    private Date daysFromNow(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }
}