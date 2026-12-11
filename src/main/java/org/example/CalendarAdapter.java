package org.example;

import java.text.*;
import java.util.*;

public class CalendarAdapter {
    public CalendarEvent toEvent(Assignment assignment) {
        Date start=assignment.getDueDate();
        Date end = new Date(start.getTime() + 60L * 60L * 1000L);
        return new CalendarEvent(assignment.getTitle(),start,end);
    }
}
