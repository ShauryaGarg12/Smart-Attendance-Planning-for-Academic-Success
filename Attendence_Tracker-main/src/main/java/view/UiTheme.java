package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

public final class UiTheme {
    private UiTheme() {}

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_H1 = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);

    public static final Color BG = new Color(245, 246, 248);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(225, 228, 235);
    public static final Color TEXT_MUTED = new Color(90, 95, 110);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    public static final Color DANGER = new Color(220, 38, 38);

    public static void apply() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }

        UIManager.put("control", new ColorUIResource(BG));
        UIManager.put("info", new ColorUIResource(BG));
        UIManager.put("nimbusBase", new ColorUIResource(PRIMARY.darker()));
        UIManager.put("nimbusBlueGrey", new ColorUIResource(new Color(220, 223, 230)));
        UIManager.put("nimbusLightBackground", new ColorUIResource(CARD));
        UIManager.put("text", new ColorUIResource(Color.DARK_GRAY));

        UIManager.put("defaultFont", FONT_BODY);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BUTTON);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BODY_BOLD);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
    }

    public static JPanel screenRoot() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        return p;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(compoundBorder(14, 14, 14, 14));
        return p;
    }

    public static Border compoundBorder(int top, int left, int bottom, int right) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(top, left, bottom, right)
        );
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BUTTON);
        b.setForeground(Color.WHITE);
        b.setBackground(PRIMARY);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("Nimbus.Overrides.InheritDefaults", true);
        b.addChangeListener(e -> {
            ButtonModel m = b.getModel();
            b.setBackground(m.isRollover() ? PRIMARY_HOVER : PRIMARY);
        });
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BUTTON);
        b.setForeground(Color.WHITE);
        b.setBackground(DANGER);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BUTTON);
        b.setForeground(Color.DARK_GRAY);
        b.setBackground(new Color(235, 236, 240));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(32);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(235, 238, 244));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(Color.DARK_GRAY);
        t.getTableHeader().setReorderingAllowed(false);
    }
}

