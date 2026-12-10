package assignmenttracker;

import java.text.*;
import java.util.*;

public class Reminder {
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
