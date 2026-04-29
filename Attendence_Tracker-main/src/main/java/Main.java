import view.LoginScreen;
import view.UiTheme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        UiTheme.apply();

        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
        });
    }
}