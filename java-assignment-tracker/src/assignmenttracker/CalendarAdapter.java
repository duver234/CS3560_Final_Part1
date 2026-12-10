package assignmenttracker;

import java.text.*;
import java.util.*;

public class CalendarAdapter {
    public CalendarEvent toEvent(Assignment assignment) {
        Date start=assignment.getDueDate();
        Calendar calendar=Calendar.getInstance(); calendar.setTime(start); calendar.add(Calendar.HOUR_OF_DAY,1);
        return new CalendarEvent(assignment.getTitle(),start,calendar.getTime());
    }
}
