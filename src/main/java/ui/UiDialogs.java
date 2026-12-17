package ui;

import javax.swing.JOptionPane;
import java.awt.Component;

final class UiDialogs {
    private UiDialogs() { }

    static void show(Component parent, String message, String title, int type) {
        if (!Boolean.getBoolean("fooddelivery.silentUi")) {
            JOptionPane.showMessageDialog(parent, message, title, type);
        }
    }

    static boolean confirm(Component parent, String message, String title) {
        if (Boolean.getBoolean("fooddelivery.silentUi")) {
            return Boolean.getBoolean("fooddelivery.confirmCheckout");
        }
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION;
    }
}
