package foodDelivery;

import ui.AppContext;
import ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Desktop application entry point. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Swing's default look and feel is an acceptable fallback.
            }
            new LoginFrame(new AppContext()).setVisible(true);
        });
    }
}
