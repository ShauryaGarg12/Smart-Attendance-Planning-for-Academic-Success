package view;

import model.AcademicEvent;
import model.StorageManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AcademicCalendarFrame extends JFrame {

    private final List<AcademicEvent> events;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AcademicCalendarFrame() {
        this.events = new ArrayList<>(StorageManager.loadAcademicEvents());

        setTitle("Academic Calendar");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel root = UiTheme.screenRoot();
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Academic Calendar");
        title.setFont(UiTheme.FONT_H1);
        header.add(title, BorderLayout.WEST);
        JLabel hint = new JLabel("Tip: use YYYY-MM-DD for dates");
        hint.setFont(UiTheme.FONT_BODY);
        hint.setForeground(UiTheme.TEXT_MUTED);
        header.add(hint, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        String[] cols = {"Date (YYYY-MM-DD)", "Title", "Notes"};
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
        JButton addBtn = UiTheme.primaryButton("Add Event");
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

        if (events.isEmpty()) {
            int res = JOptionPane.showConfirmDialog(
                    this,
                    "No academic events found.\nDo you want to add one now?",
                    "Academic Calendar",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (res == JOptionPane.YES_OPTION) onAdd();
        }
    }

    private void refresh() {
        events.sort(Comparator.comparing(AcademicEvent::getDate).thenComparing(AcademicEvent::getTitle, String.CASE_INSENSITIVE_ORDER));
        tableModel.setRowCount(0);
        for (AcademicEvent ev : events) {
            tableModel.addRow(new Object[]{ev.getDate().toString(), ev.getTitle(), ev.getNotes()});
        }
    }

    private void persist() {
        StorageManager.saveAcademicEvents(events);
    }

    private void onAdd() {
        AcademicEvent ev = promptEvent(null);
        if (ev == null) return;
        events.add(ev);
        persist();
        refresh();
        selectLastByDate(ev.getDate());
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an event to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        AcademicEvent current = events.get(row);
        AcademicEvent updated = promptEvent(current);
        if (updated == null) return;

        current.setDate(updated.getDate());
        current.setTitle(updated.getTitle());
        current.setNotes(updated.getNotes());

        persist();
        refresh();
        selectLastByDate(current.getDate());
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an event to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected event?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        events.remove(row);
        persist();
        refresh();
    }

    private void selectLastByDate(LocalDate date) {
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getDate().equals(date)) {
                table.setRowSelectionInterval(i, i);
            }
        }
    }

    private AcademicEvent promptEvent(AcademicEvent existing) {
        while (true) {
            String dateStr = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter date (YYYY-MM-DD):",
                    existing == null ? "Add Academic Event" : "Edit Academic Event",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getDate().toString()
            );
            if (dateStr == null) return null;
            dateStr = dateStr.trim();

            String title = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter title:",
                    existing == null ? "Add Academic Event" : "Edit Academic Event",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getTitle()
            );
            if (title == null) return null;
            title = title.trim();

            String notes = (String) JOptionPane.showInputDialog(
                    this,
                    "Enter notes (optional):",
                    existing == null ? "Add Academic Event" : "Edit Academic Event",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    existing == null ? "" : existing.getNotes()
            );
            if (notes == null) return null;
            notes = notes.trim();

            if (dateStr.isEmpty() || title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Date and Title are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            try {
                LocalDate date = LocalDate.parse(dateStr);
                return new AcademicEvent(date, title, notes);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

