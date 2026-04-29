package view;

import model.StorageManager;

import javax.swing.*;
import java.awt.*;

public class LoginScreen extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginScreen() {
        setTitle("Attendance Tracker");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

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

        JLabel title = new JLabel("Login", SwingConstants.CENTER);
        title.setFont(UiTheme.FONT_TITLE);
        card.add(title, gc);

        gc.gridy++;
        JLabel subtitle = new JLabel("Sign in to manage attendance, calendar, and timetable.", SwingConstants.CENTER);
        subtitle.setFont(UiTheme.FONT_BODY);
        subtitle.setForeground(UiTheme.TEXT_MUTED);
        card.add(subtitle, gc);

        gc.gridwidth = 1;
        gc.gridy++;
        gc.gridx = 0;
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(UiTheme.FONT_BODY_BOLD);
        card.add(userLabel, gc);

        gc.gridx = 1;
        usernameField = new JTextField();
        usernameField.setFont(UiTheme.FONT_BODY);
        usernameField.setPreferredSize(new Dimension(240, 36));
        card.add(usernameField, gc);

        gc.gridy++;
        gc.gridx = 0;
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UiTheme.FONT_BODY_BOLD);
        card.add(passLabel, gc);

        gc.gridx = 1;
        passwordField = new JPasswordField();
        passwordField.setFont(UiTheme.FONT_BODY);
        passwordField.setPreferredSize(new Dimension(240, 36));
        card.add(passwordField, gc);

        gc.gridy++;
        gc.gridx = 0;
        gc.gridwidth = 2;
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actions.setOpaque(false);

        JButton loginButton = UiTheme.primaryButton("Login");
        JButton registerButton = UiTheme.secondaryButton("Create Account");
        loginButton.setPreferredSize(new Dimension(130, 40));
        registerButton.setPreferredSize(new Dimension(160, 40));

        loginButton.addActionListener(e -> attemptLogin());
        registerButton.addActionListener(e -> attemptRegister());

        actions.add(loginButton);
        actions.add(registerButton);
        card.add(actions, gc);

        getRootPane().setDefaultButton(loginButton);
    }

    private void attemptLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (StorageManager.loginUser(user, pass)) {
            this.dispose();

            if (!StorageManager.loadConfig()) {
                SemesterConfig config = new SemesterConfig(null);
                config.setVisible(true);
            }

            MainDashboard dashboard = new MainDashboard();
            dashboard.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void attemptRegister() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (StorageManager.registerUser(user, pass)) {
            JOptionPane.showMessageDialog(this, "Account created successfully! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists. Try another one.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}