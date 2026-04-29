package view;

import model.StorageManager;
import javax.swing.*;
import java.awt.*;

public class SemesterConfig extends JDialog {

    private JTextField daysField;
    private boolean configSaved = false;

    public SemesterConfig(JFrame parent) {
        super(parent, "Initial Setup: Semester Configuration", true);
        setSize(560, 320);
        setLocationRelativeTo(parent);

        JPanel root = UiTheme.screenRoot();
        setContentPane(root);
        JPanel card = UiTheme.card(new BorderLayout(0, 12));
        root.add(card, BorderLayout.CENTER);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Semester Setup");
        title.setFont(UiTheme.FONT_H1);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);

        JLabel instructions = new JLabel("<html>Enter the total number of <b>working days</b> in this semester.<br><span style='color: #5a5f6e'>Max 150 days</span></html>");
        instructions.setFont(UiTheme.FONT_BODY);
        instructions.setForeground(UiTheme.TEXT_MUTED);
        instructions.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(Box.createRigidArea(new Dimension(0, 6)));
        top.add(instructions);

        card.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        center.setOpaque(false);
        JLabel label = new JLabel("Working days");
        label.setFont(UiTheme.FONT_BODY_BOLD);
        label.setPreferredSize(new Dimension(120, 36));
        center.add(label);

        daysField = new JTextField();
        daysField.setFont(UiTheme.FONT_BODY);
        daysField.setPreferredSize(new Dimension(220, 36));
        center.add(daysField);

        card.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton saveButton = UiTheme.primaryButton("Save");
        saveButton.setPreferredSize(new Dimension(120, 38));
        saveButton.addActionListener(e -> saveConfiguration());
        actions.add(saveButton);
        card.add(actions, BorderLayout.SOUTH);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        getRootPane().setDefaultButton(saveButton);
    }

    private void saveConfiguration() {
        try {
            int days = Integer.parseInt(daysField.getText().trim());

            if (days <= 0 || days > 150) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number of days (1 - 150).", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int weeks = days / 6;

            StorageManager.saveConfig(weeks);
            configSaved = true;
            this.dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfigSaved() {
        return configSaved;
    }
}