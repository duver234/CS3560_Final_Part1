package assignmenttracker;

import java.text.*;
import java.util.*;

public class Driver {
    public static void main(String[] args) {
        Date now = new Date();
        Date biologyDue = plusDays(now, 2);
        Date historyDue = plusDays(now, 5);

        Semester semester = new Semester("Fall semester");
        AssignmentTracker tracker = new AssignmentTracker(semester);
        Student student = new Student("Alex", tracker);

        Course biology = new Course("BIO 101", "Biology");
        Course history = new Course("HIST 202", "World History");

        Command addBiology = new AddCourseCommand(tracker, biology);
        Command addHistory = new AddCourseCommand(tracker, history);
        addBiology.execute();
        addHistory.execute();

        Reminder biologyReminder = new Reminder(now, "Biology worksheet is due soon");
        Assignment worksheet = new AssignmentBuilder()
                .withTitle("Cell structure worksheet")
                .forCourse(biology)
                .due(biologyDue)
                .priority(Priority.HIGH)
                .reminder(biologyReminder)
                .build();
        Assignment reading = new AssignmentBuilder()
                .withTitle("Read and annotate chapter 4")
                .forCourse(history)
                .due(historyDue)
                .build();

        biology.addAssignment(worksheet);
        history.addAssignment(reading);

        // Observer: the scheduler notifies the student's handler when a reminder is due.
        ReminderScheduler scheduler = new ReminderScheduler();
        scheduler.addObserver(new NotificationHandler(student));
        scheduler.schedule(biologyReminder);
        scheduler.fireDueReminders(now);

        // Strategy: select either deadline-first or priority-first sorting.
        student.setSortStrategy(new DeadlineSortStrategy());
        System.out.println("Assignments sorted by deadline:");
        printAssignments(student.getSortedAssignments());
        student.setSortStrategy(new PrioritySortStrategy());
        System.out.println("\nAssignments sorted by priority:");
        printAssignments(student.getSortedAssignments());

        // State + Command: complete an assignment, then demonstrate undo.
        Command complete = new MarkCompleteCommand(worksheet);
        complete.execute();
        System.out.println("\nAfter completing one assignment: " + worksheet.getStatus());
        complete.undo();
        System.out.println("After undo: " + worksheet.getStatus());

        // Command: reschedule and undo an accidental date change.
        Command reschedule = new RescheduleAssignmentCommand(worksheet, plusDays(biologyDue, 1));
        reschedule.execute();
        System.out.println("Rescheduled to: " + format(worksheet.getDueDate()));
        reschedule.undo();

        // Adapter: convert domain assignments into calendar-specific events.
        System.out.println("\nCalendar events:");
        for (CalendarEvent event : student.viewCalendar()) {
            System.out.println("- " + event.getTitle() + " | " + format(event.getStart())
                    + " to " + format(event.getEnd()));
        }

        // Composite + Analytics: aggregate assignments through Course and Semester.
        ProgressReport report = new ProgressAnalytics().calculate(semester);
        System.out.println("\n" + semester.getName() + " progress: " + report);

        // State: completed work can be reopened.
        worksheet.markComplete();
        worksheet.reopen();
        System.out.println("Reopened assignment status: " + worksheet.getStatus());
        System.out.println("Is worksheet overdue? " + worksheet.isOverdue());
    }

    private static Date plusDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    private static String format(Date date) {
        return new SimpleDateFormat("EEE, MMM d 'at' h:mm a").format(date);
    }

    private static void printAssignments(List<Assignment> assignments) {
        for (Assignment assignment : assignments) {
            System.out.println("- " + assignment.getTitle() + " [" + assignment.getPriority()
                    + "] | " + format(assignment.getDueDate()) + " | " + assignment.getStatus());
        }
    }
}
