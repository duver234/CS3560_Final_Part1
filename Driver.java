import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/** Entry point for the command-line assignment tracker demonstration. */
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
                    + "] — " + format(assignment.getDueDate()) + " — " + assignment.getStatus());
        }
    }
}

enum Priority { LOW, MEDIUM, HIGH }

/** Shared interface for the Semester > Course > Assignment progress tree. */
interface ProgressComponent {
    int getAssignedCount();
    int getCompletedCount();
}

class AssignmentTracker {
    private final List<Course> courses = new ArrayList<Course>();
    private final Semester semester;

    AssignmentTracker(Semester semester) {
        if (semester == null) throw new IllegalArgumentException("Semester is required");
        this.semester = semester;
        this.courses.addAll(semester.getCourses());
    }

    public void addCourse(Course course) {
        if (course == null) throw new IllegalArgumentException("Course is required");
        if (!courses.contains(course)) {
            courses.add(course);
            semester.addCourse(course);
        }
    }

    void removeCourse(Course course) {
        courses.remove(course);
        semester.removeCourse(course);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public Semester getSemester() { return semester; }

    public List<Assignment> getAssignments() {
        List<Assignment> assignments = new ArrayList<Assignment>();
        for (Course course : courses) assignments.addAll(course.getAssignments());
        return assignments;
    }
}

class Student {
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

class Semester implements ProgressComponent {
    private final String name;
    private final List<Course> courses = new ArrayList<Course>();

    Semester(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Semester name is required");
        this.name = name;
    }

    public String getName() { return name; }
    public void addCourse(Course course) { if (!courses.contains(course)) courses.add(course); }
    public List<Course> getCourses() { return Collections.unmodifiableList(courses); }
    public ProgressReport getProgress() { return new ProgressAnalytics().calculate(this); }
    void removeCourse(Course course) { courses.remove(course); }
    public int getAssignedCount() { int n=0; for (Course c:courses) n+=c.getAssignedCount(); return n; }
    public int getCompletedCount() { int n=0; for (Course c:courses) n+=c.getCompletedCount(); return n; }
}

class Course implements ProgressComponent {
    private final String code;
    private final String title;
    private final List<Assignment> assignments = new ArrayList<Assignment>();

    Course(String code, String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Course title is required");
        this.code = code == null ? "" : code.trim();
        this.title = title.trim();
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public void addAssignment(Assignment assignment) {
        if (assignment == null) throw new IllegalArgumentException("Assignment is required");
        if (assignment.getCourse() != this) throw new IllegalArgumentException("Assignment belongs to a different course");
        if (!assignments.contains(assignment)) assignments.add(assignment);
    }
    public List<Assignment> getAssignments() { return Collections.unmodifiableList(assignments); }
    public ProgressReport getProgress() { return new ProgressAnalytics().calculate(this); }
    public int getAssignedCount() { return assignments.size(); }
    public int getCompletedCount() { int n=0; for (Assignment a:assignments) if (a.isCompleted()) n++; return n; }
}

class Assignment implements ProgressComponent {
    private final String title;
    private final Course course;
    private Date dueDate;
    private final Priority priority;
    private final Reminder reminder;
    private AssignmentState state = new NotStartedState();

    Assignment(String title, Course course, Date dueDate, Priority priority, Reminder reminder) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Assignment title is required");
        if (course == null) throw new IllegalArgumentException("Course is required");
        if (dueDate == null) throw new IllegalArgumentException("Due date is required");
        this.title=title.trim(); this.course=course; this.dueDate=new Date(dueDate.getTime());
        this.priority=priority == null ? Priority.MEDIUM : priority; this.reminder=reminder;
    }

    public String getTitle() { return title; }
    public Course getCourse() { return course; }
    public Date getDueDate() { return new Date(dueDate.getTime()); }
    void setDueDate(Date dueDate) { if (dueDate == null) throw new IllegalArgumentException("Due date is required"); this.dueDate=new Date(dueDate.getTime()); }
    public Priority getPriority() { return priority; }
    public Reminder getReminder() { return reminder; }
    public String getStatus() { return state.getName(); }
    public AssignmentState getState() { return state; }
    void setState(AssignmentState state) { if (state == null) throw new IllegalArgumentException("State is required"); this.state=state; }
    public void markComplete() { state.markComplete(this); }
    public void reopen() { state.reopen(this); }
    public boolean isCompleted() { return state instanceof CompletedState; }
    public boolean isOverdue() { return !isCompleted() && dueDate.before(new Date()); }
    public int getAssignedCount() { return 1; }
    public int getCompletedCount() { return isCompleted() ? 1 : 0; }
}

class Reminder {
    private final Date reminderTime;
    private final String message;
    private boolean fired;

    Reminder(Date reminderTime, String message) {
        if (reminderTime == null) throw new IllegalArgumentException("Reminder time is required");
        this.reminderTime = new Date(reminderTime.getTime());
        this.message = message == null ? "Assignment reminder" : message;
    }
    public Date getReminderTime() { return new Date(reminderTime.getTime()); }
    public String getMessage() { return message; }
    public boolean isFired() { return fired; }
    void markFired() { fired = true; }
}

interface ReminderObserver { void update(Reminder reminder); }

class ReminderScheduler {
    private final List<ReminderObserver> observers = new ArrayList<ReminderObserver>();
    private final List<Reminder> reminders = new ArrayList<Reminder>();
    public void addObserver(ReminderObserver observer) { if (observer != null && !observers.contains(observer)) observers.add(observer); }
    public void removeObserver(ReminderObserver observer) { observers.remove(observer); }
    public void schedule(Reminder reminder) { if (reminder != null && !reminders.contains(reminder)) reminders.add(reminder); }
    public void fireDueReminders() { fireDueReminders(new Date()); }
    public void fireDueReminders(Date now) {
        for (Reminder reminder : reminders) {
            if (!reminder.isFired() && !reminder.getReminderTime().after(now)) {
                reminder.markFired();
                for (ReminderObserver observer : new ArrayList<ReminderObserver>(observers)) observer.update(reminder);
            }
        }
    }
}

class NotificationHandler implements ReminderObserver {
    private final Student student;
    NotificationHandler(Student student) { this.student=student; }
    public void update(Reminder reminder) {
        System.out.println("[Reminder for " + student.getName() + "] " + reminder.getMessage());
    }
}

class CalendarEvent {
    private final String title;
    private final Date start;
    private final Date end;
    CalendarEvent(String title, Date start, Date end) {
        this.title=title; this.start=new Date(start.getTime()); this.end=new Date(end.getTime());
    }
    public String getTitle() { return title; }
    public Date getStart() { return new Date(start.getTime()); }
    public Date getEnd() { return new Date(end.getTime()); }
}

class CalendarAdapter {
    public CalendarEvent toEvent(Assignment assignment) {
        Date start=assignment.getDueDate();
        Calendar calendar=Calendar.getInstance(); calendar.setTime(start); calendar.add(Calendar.HOUR_OF_DAY,1);
        return new CalendarEvent(assignment.getTitle(),start,calendar.getTime());
    }
}

class ProgressReport {
    private final int assigned;
    private final int completed;
    ProgressReport(int assigned, int completed) { this.assigned=assigned; this.completed=completed; }
    public int getAssigned() { return assigned; }
    public int getCompleted() { return completed; }
    public double getCompletionRate() { return assigned == 0 ? 0.0 : (double)completed/assigned; }
    public String toString() { return completed + "/" + assigned + " assignments complete (" + Math.round(getCompletionRate()*100) + "%)"; }
}

class ProgressAnalytics {
    public ProgressReport calculate(ProgressComponent component) {
        if (component == null) throw new IllegalArgumentException("Progress component is required");
        return new ProgressReport(component.getAssignedCount(),component.getCompletedCount());
    }
}

class AssignmentBuilder {
    private String title;
    private Course course;
    private Date dueDate;
    private Priority priority = Priority.MEDIUM;
    private Reminder reminder;
    public AssignmentBuilder withTitle(String title) { this.title=title; return this; }
    public AssignmentBuilder forCourse(Course course) { this.course=course; return this; }
    public AssignmentBuilder due(Date dueDate) { this.dueDate=dueDate; return this; }
    public AssignmentBuilder priority(Priority priority) { this.priority=priority; return this; }
    public AssignmentBuilder reminder(Reminder reminder) { this.reminder=reminder; return this; }
    public Assignment build() { return new Assignment(title,course,dueDate,priority,reminder); }
}

interface Command { void execute(); void undo(); }

class AddCourseCommand implements Command {
    private final AssignmentTracker receiver;
    private final Course course;
    AddCourseCommand(AssignmentTracker receiver, Course course) { this.receiver=receiver; this.course=course; }
    public void execute() { receiver.addCourse(course); }
    public void undo() { receiver.removeCourse(course); }
}

class RescheduleAssignmentCommand implements Command {
    private final Assignment assignment;
    private final Date newDate;
    private Date previousDate;
    RescheduleAssignmentCommand(Assignment assignment, Date newDate) { this.assignment=assignment; this.newDate=new Date(newDate.getTime()); }
    public void execute() { previousDate=assignment.getDueDate(); assignment.setDueDate(newDate); }
    public void undo() { if (previousDate != null) assignment.setDueDate(previousDate); }
}

class MarkCompleteCommand implements Command {
    private final Assignment assignment;
    private AssignmentState previousState;
    MarkCompleteCommand(Assignment assignment) { this.assignment=assignment; }
    public void execute() { previousState=assignment.getState(); assignment.markComplete(); }
    public void undo() { if (previousState != null) assignment.setState(previousState); }
}

interface SortStrategy { void sort(List<Assignment> assignments); }

class DeadlineSortStrategy implements SortStrategy {
    public void sort(List<Assignment> assignments) {
        Collections.sort(assignments,new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) { return a.getDueDate().compareTo(b.getDueDate()); }
        });
    }
}

class PrioritySortStrategy implements SortStrategy {
    public void sort(List<Assignment> assignments) {
        Collections.sort(assignments,new Comparator<Assignment>() {
            public int compare(Assignment a, Assignment b) {
                int rank=Integer.compare(b.getPriority().ordinal(),a.getPriority().ordinal());
                return rank != 0 ? rank : a.getDueDate().compareTo(b.getDueDate());
            }
        });
    }
}

interface AssignmentState {
    String getName();
    void markComplete(Assignment assignment);
    void reopen(Assignment assignment);
}

class NotStartedState implements AssignmentState {
    public String getName() { return "Not Started"; }
    public void markComplete(Assignment a) { a.setState(new CompletedState()); }
    public void reopen(Assignment a) { /* Already open. */ }
}

class InProgressState implements AssignmentState {
    public String getName() { return "In Progress"; }
    public void markComplete(Assignment a) { a.setState(new CompletedState()); }
    public void reopen(Assignment a) { /* Already open. */ }
}

class CompletedState implements AssignmentState {
    public String getName() { return "Completed"; }
    public void markComplete(Assignment a) { /* Already complete. */ }
    public void reopen(Assignment a) { a.setState(new InProgressState()); }
}

// Semester owns its course collection; this method is package-private for command undo.
// Kept outside Semester above to make the UML relationship's inverse operation explicit.
/*
 * The implementation is deliberately dependency-free and uses java.util.Date to mirror
 * the Date fields in the UML diagram.
 */

