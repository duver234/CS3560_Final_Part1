# Java Assignment Tracker

A dependency-free, console-based assignment tracker based on the UML class diagram. `Driver.java` contains the `Driver` entry point and the named domain classes and interfaces.

## Run

With a JDK installed, run these commands from the folder containing `Driver.java`:

```sh
javac Driver.java
java Driver
```

The driver demonstrates course management, assignment building, reminders, sorting strategies, completion and undo commands, calendar adaptation, and semester progress analytics.

## UML pattern mapping

- **Builder:** `AssignmentBuilder`
- **Command:** `Command`, `AddCourseCommand`, `RescheduleAssignmentCommand`, `MarkCompleteCommand`
- **Observer:** `ReminderObserver`, `ReminderScheduler`, `NotificationHandler`
- **Strategy:** `SortStrategy`, `DeadlineSortStrategy`, `PrioritySortStrategy`
- **State:** `AssignmentState`, `NotStartedState`, `InProgressState`, `CompletedState`
- **Adapter:** `CalendarAdapter`, `CalendarEvent`
- **Composite:** `ProgressComponent`, `Semester`, `Course`, `Assignment`

