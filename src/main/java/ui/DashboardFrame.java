package ui;

import domain.User;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Window shell for DashboardPanel. */
public final class DashboardFrame extends JFrame {
    private final AppContext app;

    public DashboardFrame(AppContext app, User user) {
        super("Smart Food Delivery");
        this.app = app;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 740);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setContentPane(new DashboardPanel(app, user, this::signOut));
    }

    private void signOut() {
        app.authService().logout();
        new LoginFrame(app).setVisible(true);
        dispose();
    }
}
