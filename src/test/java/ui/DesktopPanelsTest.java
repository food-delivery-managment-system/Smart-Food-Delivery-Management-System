package ui;

import domain.Customer;
import domain.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AuthService;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class DesktopPanelsTest {
    @BeforeEach
    void silenceDialogs() { System.setProperty("fooddelivery.silentUi", "true"); }

    @AfterEach
    void restoreDialogs() { System.clearProperty("fooddelivery.silentUi"); }

    @Test
    void loginPanelAuthenticatesThroughAuthService() throws Exception {
        AuthService auth = new AuthService((recipient, subject, body) -> true,
                Path.of("target", "ui-test-users.txt"));
        Customer customer = new Customer("C-LOGIN", "Customer", "secret", "login@example.com", "Home", 3);
        auth.register(customer);
        AppContext app = new AppContext(auth);
        AtomicReference<User> authenticated = new AtomicReference<>();

        onEdt(() -> {
            LoginPanel panel = new LoginPanel(app, authenticated::set);
            find(panel, JTextField.class).setText("login@example.com");
            find(panel, JPasswordField.class).setText("secret");
            click(panel, "Sign in");
        });

        assertNotNull(authenticated.get());
        assertEquals(customer.getEmail(), authenticated.get().getEmail());
        assertEquals(customer.getUsername(), authenticated.get().getUsername());
    }

    @Test
    void dashboardComposesScreensAndSignOutAction() throws Exception {
        AppContext app = new AppContext(new AuthService((recipient, subject, body) -> true,
                Path.of("target", "ui-dashboard-users.txt")));
        Customer customer = new Customer("C-DASH", "Customer", "secret", "dash@example.com", "Home", 3);
        AtomicReference<Boolean> signedOut = new AtomicReference<>(false);

        onEdt(() -> {
            DashboardPanel dashboard = new DashboardPanel(app, customer, () -> signedOut.set(true));
            click(dashboard, "Sign out");
        });

        assertTrue(signedOut.get());
    }

    private static void onEdt(Runnable action) throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(action);
    }

    private static void click(Container root, String label) {
        JButton button = find(root, JButton.class, component -> label.equals(component.getText()));
        assertNotNull(button, "Button not found: " + label);
        button.doClick();
    }

    private static <T extends Component> T find(Container root, Class<T> type) {
        return find(root, type, component -> true);
    }

    private static <T extends Component> T find(Container root, Class<T> type,
                                                 java.util.function.Predicate<T> predicate) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component) && predicate.test(type.cast(component))) return type.cast(component);
            if (component instanceof Container child) {
                T nested = find(child, type, predicate);
                if (nested != null) return nested;
            }
        }
        return null;
    }
}
