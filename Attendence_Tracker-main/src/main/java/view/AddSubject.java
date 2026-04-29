package view;

import model.Subject;

import javax.swing.*;
import java.awt.*;

public class AddSubject extends JDialog {

    private JTextField nameField;
    private JTextField classesPerWeekField;
    private JTextField totalField;
    private JTextField attendedField;
    private Subject createdSubject = null;

    public AddSubject(JFrame parent) {
        super(parent, "Add New Subject", true);
        setSize(540, 430);
        setLocationRelativeTo(parent);

        JPanel root = UiTheme.screenRoot();
        setContentPane(root);

        JPanel card = UiTheme.card(new GridBagLayout());
        root.add(card, BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;

        JLabel title = new JLabel("Add Subject");
        title.setFont(UiTheme.FONT_H1);
        card.add(title, gc);

        gc.gridwidth = 1;
        gc.gridy++;
        gc.gridx = 0;
        card.add(label("Subject Name"), gc);
        gc.gridx = 1;
        nameField = field();
        card.add(nameField, gc);

        gc.gridy++;
        gc.gridx = 0;
        card.add(label("Classes / Week"), gc);
        gc.gridx = 1;
        classesPerWeekField = field();
        card.add(classesPerWeekField, gc);

        gc.gridy++;
        gc.gridx = 0;
        card.add(label("Total Held"), gc);
        gc.gridx = 1;
        totalField = field();
        card.add(totalField, gc);

        gc.gridy++;
        gc.gridx = 0;
        card.add(label("Attended"), gc);
        gc.gridx = 1;
        attendedField = field();
        card.add(attendedField, gc);

        gc.gridy++;
        gc.gridx = 0;
        gc.gridwidth = 2;
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton cancelButton = UiTheme.secondaryButton("Cancel");
        JButton saveButton = UiTheme.primaryButton("Save");
        cancelButton.setPreferredSize(new Dimension(110, 38));
        saveButton.setPreferredSize(new Dimension(110, 38));
        saveButton.addActionListener(e -> saveSubject());
        cancelButton.addActionListener(e -> dispose());
        actions.add(cancelButton);
        actions.add(saveButton);
        card.add(actions, gc);

        getRootPane().setDefaultButton(saveButton);
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.FONT_BODY_BOLD);
        l.setForeground(Color.DARK_GRAY);
        return l;
    }

    private static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(UiTheme.FONT_BODY);
        f.setPreferredSize(new Dimension(260, 36));
        return f;
    }

    private void saveSubject() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Subject Name cannot be empty!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int classesPerWeek = Integer.parseInt(classesPerWeekField.getText().trim());
            int total = Integer.parseInt(totalField.getText().trim());
            int attended = Integer.parseInt(attendedField.getText().trim());

            if (classesPerWeek <= 0) {
                JOptionPane.showMessageDialog(this, "Classes per week must be at least 1.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (total < 0 || attended < 0) {
                JOptionPane.showMessageDialog(this, "Classes cannot be negative numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (attended > total) {
                JOptionPane.showMessageDialog(this, "You cannot attend more classes than were held!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            createdSubject = new Subject(name, total, attended, classesPerWeek);
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in the numeric fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Subject getCreatedSubject() {
        return createdSubject;
    }
}