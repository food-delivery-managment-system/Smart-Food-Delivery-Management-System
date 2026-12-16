package ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Font;

final class UiStyle {
    static final Color ORANGE = new Color(239, 155, 91);
    static final Color DARK = new Color(47, 48, 45);
    static final Color MUTED = new Color(112, 114, 109);
    static final Color BACKGROUND = new Color(248, 247, 244);
    static final Color WHITE = Color.WHITE;
    static final Color BORDER = new Color(224, 222, 216);

    private UiStyle() { }

    static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ORANGE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 15f));
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(177, 91, 35), 2),
                javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        return button;
    }

    static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(WHITE);
        button.setForeground(DARK);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(BORDER),
                javax.swing.BorderFactory.createEmptyBorder(9, 13, 9, 13)));
        return button;
    }
}
