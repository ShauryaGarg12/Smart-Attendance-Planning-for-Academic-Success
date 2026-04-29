package view;

import model.StorageManager;
import model.TimetableEntry;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WeeklyTimetableFrame extends JFrame {

    private final List<TimetableEntry> entries;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public WeeklyTimetableFrame() {
        this.entries = new ArrayList<>(StorageManager.loadWeeklyTimetable());

        setTitle("Weekly Timetable");
        setSize(900, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel root = UiTheme.screenRoot();
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Weekly Timetable");
        title.setFont(UiTheme.FONT_H1);
        header.add(title, BorderLayout.WEST);
        JLabel hint = new JLabel("Tip: time format HH:MM (e.g., 09:30)");
        hint.setFont(UiTheme.FONT_BODY);
        hint.setForeground(UiTheme.TEXT_MUTED);
        header.add(hint, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        String[] cols = {"Day", "Start (HH:MM)", "End (HH:MM)", "Subject", "Location"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UiTheme.styleTable(table);
        JPanel tableCard = UiTheme.card(new BorderLayout());
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(tableCard, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton addBtn = UiTheme.primaryButton("Add Slot");
        JButton editBtn = UiTheme.secondaryButton("Edit");
        JButton delBtn = UiTheme.dangerButton("Delete");
        addBtn.setPreferredSize(new Dimension(130, 38));
        editBtn.setPreferredSize(new Dimension(110, 38));
        delBtn.setPreferredSize(new Dimension(110, 38));
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(delBtn);
        root.add(actions, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        delBtn.addActionListener(e -> onDelete());

        refresh();

        if (entries.isEmpty()) {
            int res = JOptionPane.showConfirmDialog(
                    this,
                    "No timetable slots found.\nDo you want to add one now?",
                    "Weekly Timetable",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (res == JOptionPane.YES_OPTION) onAdd();
        }
    }

    private void refresh() {
        entries.sort(
                Comparator.comparingInt((TimetableEntry t) -> t.getDay().getValue())
                        .thenComparing(TimetableEntry::getStartTime)
                        .thenComparing(TimetableEntry::getSubject, String.CASE_INSENSITIVE_ORDER)
        );
        tableModel.setRowCount(0);
        for (TimetableEntry t : entries) {
            tableModel.addRow(new Object[]{
                    prettyDay(t.getDay()),
                    t.getStartTime().toString(),
                    t.getEndTime().toString(),
                    t.getSubject(),
                    t.getLocation()
            });
        }
    }

    private void persist() {
        StorageManager.saveWeeklyTimetable(entries);
    }

    private static String prettyDay(DayOfWeek day) {
        String s = day.name().toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void onAdd() {
        TimetableEntry created = promptEntry(null);
        if (created == null) return;
        entries.add(created);
        persist();
        refresh();
        selectFirstMatch(created);
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a slot to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TimetableEntry current = entries.get(row);
        TimetableEntry updated = promptEntry(current);
        if (updated == null) return;

        current.setDay(updated.getDay());
        current.setStartTime(updated.getStartTime());
        current.setEndTime(updated.getEndTime());
        current.setSubject(updated.getSubject());
        current.setLocation(updated.getLocation());

        persist();
        refresh();
        selectFirstMatch(current);
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a slot to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected slot?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        entries.remove(row);
        persist();
        refresh();
    }

    private void selectFirstMatch(TimetableEntry entry) {
        for (int i = 0; i < entries.size(); i++) {
            TimetableEntry e = entries.get(i);
            if (e.getDay() == entry.getDay() &&
                    e.getStartTime().equals(entry.getStartTime()) &&
                    e.getEndTime().equals(entry.getEndTime()) &&
                    e.getSubject().equals(entry.getSubject())) {
                table.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private TimetableEntry promptEntry(TimetableEntry existing) {
        DayOfWeek[] days = new DayOfWeek[]{
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY
        };

        while (true) {
            DayOfWeek day = (DayOfWeek) JOptionPane.showInputDialog(
                    this,
                    "Select day:",
                    existing == null ? "Add Timetable Slot" : "Edit Timetable Slot",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    days,
                    existing == null ? DayOfWeek.MONDAY : existing.getDay()
            );
            if (day == null) return null;

            String startStr = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter start time (HH:MM):",
                    existing == null ? "Add Timetable Slot" : "Edit Timetable Slot",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getStartTime().toString()
            );
            if (startStr == null) return null;
            startStr = startStr.trim();

            String endStr = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter end time (HH:MM):",
                    existing == null ? "Add Timetable Slot" : "Edit Timetable Slot",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getEndTime().toString()
            );
            if (endStr == null) return null;
            endStr = endStr.trim();

            String subject = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter subject name:",
                    existing == null ? "Add Timetable Slot" : "Edit Timetable Slot",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getSubject()
            );
            if (subject == null) return null;
            subject = subject.trim();

            String location = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter location (optional):",
                    existing == null ? "Add Timetable Slot" : "Edit Timetable Slot",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getLocation()
            );
            if (location == null) return null;
            location = location.trim();

            if (startStr.isEmpty() || endStr.isEmpty() || subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Start, End, and Subject are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            try {
                LocalTime start = LocalTime.parse(startStr);
                LocalTime end = LocalTime.parse(endStr);
                if (!end.isAfter(start)) {
                    JOptionPane.showMessageDialog(this, "End time must be after start time.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                if (hasOverlap(day, start, end, existing)) {
                    JOptionPane.showMessageDialog(this, "This slot overlaps an existing slot on the same day.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                return new TimetableEntry(day, start, end, subject, location);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid time format. Use HH:MM (e.g., 09:30).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean hasOverlap(DayOfWeek day, LocalTime start, LocalTime end, TimetableEntry ignore) {
        for (TimetableEntry e : entries) {
            if (ignore != null && e == ignore) continue;
            if (e.getDay() != day) continue;
            boolean overlaps = start.isBefore(e.getEndTime()) && end.isAfter(e.getStartTime());
            if (overlaps) return true;
        }
        return false;
    }
}

