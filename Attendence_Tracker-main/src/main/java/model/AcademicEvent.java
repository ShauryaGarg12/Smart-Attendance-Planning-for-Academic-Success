package model;

import java.time.LocalDate;
import java.util.Objects;

public class AcademicEvent {
    private LocalDate date;
    private String title;
    private String notes;

    public AcademicEvent(LocalDate date, String title, String notes) {
        this.date = Objects.requireNonNull(date, "date");
        this.title = title == null ? "" : title;
        this.notes = notes == null ? "" : notes;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = Objects.requireNonNull(date, "date");
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }
}
