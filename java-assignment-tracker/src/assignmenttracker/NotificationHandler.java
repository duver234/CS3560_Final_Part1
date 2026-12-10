package assignmenttracker;

import java.text.*;
import java.util.*;

public class NotificationHandler implements ReminderObserver {
    private final Student student;
    NotificationHandler(Student student) { this.student=student; }
    public void update(Reminder reminder) {
        System.out.println("[Reminder for " + student.getName() + "] " + reminder.getMessage());
    }
}
