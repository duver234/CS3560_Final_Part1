# Java Assignment Tracker

Dependency-free command-line assignment tracker modeled on the UML class diagram. Each top-level class and interface is in its own Java file under `src/assignmenttracker/`.

## Run

From this folder, with a JDK installed:

```sh
javac -d out src/assignmenttracker/*.java
java -cp out assignmenttracker.Driver
```

The driver demonstrates course management, assignment building, reminders, sorting strategies, completion and undo commands, calendar adaptation, and semester progress analytics.

## Pattern mapping

- **Builder:** `AssignmentBuilder`
- **Command:** `Command`, `AddCourseCommand`, `RescheduleAssignmentCommand`, `MarkCompleteCommand`
- **Observer:** `ReminderObserver`, `ReminderScheduler`, `NotificationHandler`
- **Strategy:** `SortStrategy`, `DeadlineSortStrategy`, `PrioritySortStrategy`
- **State:** `AssignmentState`, `NotStartedState`, `InProgressState`, `CompletedState`
- **Adapter:** `CalendarAdapter`, `CalendarEvent`
- **Composite:** `ProgressComponent`, `Semester`, `Course`, `Assignment`