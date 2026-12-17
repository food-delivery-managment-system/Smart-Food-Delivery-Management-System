package ui;

import domain.User;

import javax.swing.JFrame;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** Window shell for LoginPanel. */
public final class LoginFrame extends JFrame {
    private final AppContext app;

    public LoginFrame(AppContext app) {
        super("Smart Food Delivery");
        this.app = app;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 500);
        setMinimumSize(new Dimension(460, 440));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiStyle.BACKGROUND);
        setLayout(new BorderLayout());
        add(new LoginPanel(app, this::openDashboard), BorderLayout.CENTER);
    }

    private void openDashboard(User user) {
        new DashboardFrame(app, user).setVisible(true);
        dispose();
    }
}
