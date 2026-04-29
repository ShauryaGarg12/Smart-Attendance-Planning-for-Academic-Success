package view;

import model.Subject;
import model.StorageManager;
import model.AttendanceCalculator;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class MainDashboard extends JFrame {

    private List<Subject> subjects;
    private DefaultTableModel tableModel;
    private JTable subjectTable;
    private JLabel statusLabel;
    private JLabel totalAttendanceLabel;
    private JLabel daysLabel;

    public MainDashboard() {
        subjects = StorageManager.loadSubjects();

        setTitle("Attendance Dashboard");
        setSize(980, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        JPanel root = UiTheme.screenRoot();
        setContentPane(root);

        setJMenuBar(createMenuBar());

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout(10, 10));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(UiTheme.FONT_H1);
        titles.add(titleLabel);

        JLabel subtitle = new JLabel("Track attendance, plan timetable, and manage academic events.");
        subtitle.setFont(UiTheme.FONT_BODY);
        subtitle.setForeground(UiTheme.TEXT_MUTED);
        titles.add(Box.createRigidArea(new Dimension(0, 4)));
        titles.add(subtitle);

        headerPanel.add(titles, BorderLayout.WEST);

        int totalDays = StorageManager.totalWorkingWeeks * 6;

        JPanel stats = UiTheme.card(new GridLayout(1, 3, 12, 0));

        JLabel userLabel = new JLabel("User: " + StorageManager.currentUser);
        userLabel.setFont(UiTheme.FONT_BODY_BOLD);

        daysLabel = new JLabel("Working Days: " + totalDays + " (" + StorageManager.totalWorkingWeeks + " weeks)", SwingConstants.CENTER);
        daysLabel.setFont(UiTheme.FONT_BODY_BOLD);

        totalAttendanceLabel = new JLabel("Total Attendance: N/A", SwingConstants.RIGHT);
        totalAttendanceLabel.setFont(UiTheme.FONT_BODY_BOLD);

        stats.add(userLabel);
        stats.add(daysLabel);
        stats.add(totalAttendanceLabel);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(headerPanel, BorderLayout.NORTH);
        north.add(stats, BorderLayout.SOUTH);
        root.add(north, BorderLayout.NORTH);

        String[] columnNames = {"Subject Name", "Total Held", "Attended", "Attendance %", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        subjectTable = new JTable(tableModel);
        UiTheme.styleTable(subjectTable);
        subjectTable.setFont(UiTheme.FONT_BODY);

        subjectTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                Subject sub = subjects.get(row);
                int maxClasses = sub.getMaxSemesterClasses(StorageManager.totalWorkingWeeks);

                if (maxClasses > 0) {
                    int remainingClasses = maxClasses - sub.getTotalClassesHeld();
                    int maxPossibleAttended = sub.getClassesAttended() + remainingClasses;
                    double maxPossiblePercentage = ((double) maxPossibleAttended / maxClasses) * 100;

                    if (!isSelected) {
                        if (maxPossiblePercentage < 75.0) {
                            c.setBackground(new Color(255, 200, 200));
                        } else {
                            c.setBackground(UiTheme.CARD);
                        }
                    }
                }
                return c;
            }
        });

        refreshTable();

        subjectTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateStatusMessage();
            }
        });

        JPanel centerCard = UiTheme.card(new BorderLayout());
        centerCard.add(new JScrollPane(subjectTable), BorderLayout.CENTER);
        root.add(centerCard, BorderLayout.CENTER);

        JPanel southPanel = new JPanel();
        southPanel.setOpaque(false);
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));

        statusLabel = new JLabel("Select a subject to see your status.", SwingConstants.CENTER);
        statusLabel.setFont(UiTheme.FONT_BODY_BOLD);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        southPanel.add(statusLabel);
        southPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel actionBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionBtnPanel.setOpaque(false);
        JButton btnMarkAttended = UiTheme.primaryButton("Mark Attended (+1)");
        JButton btnMarkMissed = UiTheme.secondaryButton("Mark Missed (+1)");
        btnMarkAttended.setPreferredSize(new Dimension(180, 38));
        btnMarkMissed.setPreferredSize(new Dimension(180, 38));

        btnMarkAttended.addActionListener(e -> updateSelectedSubject(true));
        btnMarkMissed.addActionListener(e -> updateSelectedSubject(false));

        actionBtnPanel.add(btnMarkAttended);
        actionBtnPanel.add(btnMarkMissed);
        southPanel.add(actionBtnPanel);

        southPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel managementBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        managementBtnPanel.setOpaque(false);

        JButton btnAddSubject = UiTheme.primaryButton("Add Subject");
        JButton btnEdit = UiTheme.secondaryButton("Edit");
        JButton btnDelete = UiTheme.dangerButton("Delete");
        JButton btnConfig = UiTheme.secondaryButton("Semester Config");

        btnAddSubject.setPreferredSize(new Dimension(150, 38));
        btnEdit.setPreferredSize(new Dimension(110, 38));
        btnDelete.setPreferredSize(new Dimension(110, 38));
        btnConfig.setPreferredSize(new Dimension(160, 38));

        managementBtnPanel.add(btnAddSubject);
        managementBtnPanel.add(btnEdit);
        managementBtnPanel.add(btnDelete);
        managementBtnPanel.add(btnConfig);

        btnAddSubject.addActionListener(e -> openAddSubjectDialog());
        btnDelete.addActionListener(e -> deleteSelectedSubject());
        btnEdit.addActionListener(e -> editSelectedSubject());
        btnConfig.addActionListener(e -> {
            SemesterConfig config = new SemesterConfig(this);
            config.setVisible(true);
            if (config.isConfigSaved()) {
                int newTotalDays = StorageManager.totalWorkingWeeks * 6;
                daysLabel.setText("Total Working Days: " + newTotalDays + " ("+StorageManager.totalWorkingWeeks+ " weeks)");
                refreshTable();
            }
            subjectTable.repaint();
        });

        southPanel.add(managementBtnPanel);
        root.add(southPanel, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                StorageManager.saveSubjects(subjects);
            }
        });
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu tools = new JMenu("Tools");
        JMenuItem calendar = new JMenuItem("Academic Calendar");
        JMenuItem timetable = new JMenuItem("Weekly Timetable");

        calendar.addActionListener(e -> {
            AcademicCalendarFrame f = new AcademicCalendarFrame();
            f.setVisible(true);
        });

        timetable.addActionListener(e -> {
            WeeklyTimetableFrame f = new WeeklyTimetableFrame();
            f.setVisible(true);
        });

        tools.add(calendar);
        tools.add(timetable);
        bar.add(tools);

        return bar;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        int grandTotalHeld = 0;
        int grandTotalAttended = 0;

        for (Subject sub : subjects) {
            double percentage = sub.getAttendancePercentage();
            String status = (percentage >= 75.0) ? "Safe" : "Shortfall";

            Object[] rowData = {
                    sub.getName(),
                    sub.getTotalClassesHeld(),
                    sub.getClassesAttended(),
                    String.format("%.2f%%", percentage),
                    status
            };
            tableModel.addRow(rowData);

            grandTotalHeld += sub.getTotalClassesHeld();
            grandTotalAttended += sub.getClassesAttended();
        }

        if (totalAttendanceLabel != null) {
            if (grandTotalHeld == 0) {
                totalAttendanceLabel.setText("Total Attendance: N/A");
            } else {
                double overallPercentage = ((double) grandTotalAttended / grandTotalHeld) * 100;
                totalAttendanceLabel.setText(String.format("Total Attendance: %.2f%%", overallPercentage));

                if (overallPercentage < 75.0) {
                    totalAttendanceLabel.setForeground(Color.RED);
                } else {
                    totalAttendanceLabel.setForeground(new Color(0, 150, 0));
                }
            }
        }
    }

    private void updateStatusMessage() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow == -1) {
            statusLabel.setText("Click on a subject to see your exact attendance status.");
            return;
        }

        Subject selected = subjects.get(selectedRow);
        int total = selected.getTotalClassesHeld();
        int attended = selected.getClassesAttended();

        if (total == 0) {
            statusLabel.setText("No classes have been held for " + selected.getName() + " yet.");
            return;
        }

        double percentage = selected.getAttendancePercentage();

        if (percentage >= 75.0) {
            int canSkip = AttendanceCalculator.getClassesCanSkip(total, attended);
            statusLabel.setText("<html>Status: <font color='green'>SAFE</font> | You can safely miss <b>" + canSkip + "</b> upcoming classes.</html>");
        } else {
            int required = AttendanceCalculator.getRequiredClasses(total, attended);
            statusLabel.setText("<html>Status: <font color='red'>WARNING</font> | You must attend the next <b>" + required + "</b> classes to reach 75%.</html>");
        }
    }

    private void updateSelectedSubject(boolean attended) {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a subject from the table first!", "No Subject Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Subject selectedSubject = subjects.get(selectedRow);
        if (attended) {
            selectedSubject.markAttended();
        } else {
            selectedSubject.markMissed();
        }

        refreshTable();
        subjectTable.setRowSelectionInterval(selectedRow, selectedRow);
        updateStatusMessage();
    }

    private void openAddSubjectDialog() {
        AddSubject dialog = new AddSubject(this);
        dialog.setVisible(true);

        Subject newSubject = dialog.getCreatedSubject();

        if (newSubject != null) {
            subjects.add(newSubject);
            refreshTable();
            StorageManager.saveSubjects(subjects);
        }
    }

    private void deleteSelectedSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a subject to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this subject?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            subjects.remove(selectedRow);
            refreshTable();
            StorageManager.saveSubjects(subjects);
            statusLabel.setText("Subject deleted.");
        }
    }

    private void editSelectedSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a subject to edit.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Subject sub = subjects.get(selectedRow);

        String newName = JOptionPane.showInputDialog(this, "Edit Subject Name:", sub.getName());

        if (newName != null && !newName.trim().isEmpty()) {
            sub.setName(newName.trim());
            refreshTable();
            StorageManager.saveSubjects(subjects);
            subjectTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }
}