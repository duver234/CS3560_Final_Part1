package assignmenttracker;

import java.text.*;
import java.util.*;

public class CalendarEvent {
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
