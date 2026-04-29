package model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

public class TimetableEntry {
    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;
    private String subject;
    private String location;

    public TimetableEntry(DayOfWeek day, LocalTime startTime, LocalTime endTime, String subject, String location) {
        this.day = Objects.requireNonNull(day, "day");
        this.startTime = Objects.requireNonNull(startTime, "startTime");
        this.endTime = Objects.requireNonNull(endTime, "endTime");
        this.subject = subject == null ? "" : subject;
        this.location = location == null ? "" : location;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public void setDay(DayOfWeek day) {
        this.day = Objects.requireNonNull(day, "day");
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = Objects.requireNonNull(startTime, "startTime");
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = Objects.requireNonNull(endTime, "endTime");
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject == null ? "" : subject;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location == null ? "" : location;
    }
}
