package assignmenttracker;

import java.text.*;
import java.util.*;

public class ReminderScheduler {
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
