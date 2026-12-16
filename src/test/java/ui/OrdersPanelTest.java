package ui;

import domain.Customer;
import domain.Manager;
import domain.OrderStatus;
import domain.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.*;

class OrdersPanelTest {
    @BeforeEach
    void silenceDialogsForAutomatedInteraction() {
        System.setProperty("fooddelivery.silentUi", "true");
        System.setProperty("fooddelivery.confirmCheckout", "true");
    }

    @AfterEach
    void restoreDialogSetting() {
        System.clearProperty("fooddelivery.silentUi");
        System.clearProperty("fooddelivery.confirmCheckout");
    }

    @Test
    void customerCanPlaceTrackAssignAndPayForAnOrder() throws Exception {
        AppContext app = new AppContext();
        Customer customer = customer();
        OrdersPanel[] panel = new OrdersPanel[1];

        onEdt(() -> {
            panel[0] = new OrdersPanel(app, customer, () -> { });
            click(panel[0], "Add to cart");
            assertTrue(findLabel(panel[0], "تمت إضافة") != null);
            click(panel[0], "Review cart & checkout");
            assertEquals(1, app.orders().size());

            selectFirstOrder(panel[0]);
            click(panel[0], "Assign fastest driver");
            assertTrue(app.assignedDrivers().containsKey(app.orders().get(0)));

            for (int index = 0; index < 5; index++) {
                selectFirstOrder(panel[0]);
                click(panel[0], "Advance status");
            }
            assertEquals(OrderStatus.DELIVERED, app.orders().get(0).getStatus());

            selectFirstOrder(panel[0]);
            click(panel[0], "Record cash payment");
            assertEquals(1, app.paymentService().getPayments().size());

            CatalogPanel catalog = new CatalogPanel(app);
            ActivityPanel activity = new ActivityPanel(app);
            activity.refresh();
            assertEquals(1, findTables(activity).get(1).getRowCount());
        });
    }

    @Test
    void pendingOrderCanBeCancelled() throws Exception {
        AppContext app = new AppContext();
        OrdersPanel[] panel = new OrdersPanel[1];
        onEdt(() -> {
            panel[0] = new OrdersPanel(app, customer(), () -> { });
            click(panel[0], "Add to cart");
            click(panel[0], "Review cart & checkout");
            selectFirstOrder(panel[0]);
            click(panel[0], "Cancel pending");
            assertEquals(OrderStatus.CANCELLED, app.orders().get(0).getStatus());
        });
    }

    @Test
    void managerCannotCreateCustomerOrders() throws Exception {
        AppContext app = new AppContext();
        OrdersPanel[] panel = new OrdersPanel[1];
        User manager = new Manager("M-1", "Manager", "password", "manager@example.com", "REST-1");
        onEdt(() -> {
            panel[0] = new OrdersPanel(app, manager, () -> { });
            assertFalse(findButton(panel[0], "Review cart & checkout").isEnabled());
        });
    }

    @Test
    void emptyActionsCartRestaurantSwitchAndNoEligibleDriverAreHandled() throws Exception {
        AppContext app = new AppContext();
        OrdersPanel[] panel = new OrdersPanel[1];
        onEdt(() -> {
            panel[0] = new OrdersPanel(app, customer(), () -> { });

            click(panel[0], "Review cart & checkout");
            click(panel[0], "Advance status");
            click(panel[0], "Cancel pending");
            click(panel[0], "Assign fastest driver");
            click(panel[0], "Record cash payment");
            assertTrue(app.orders().isEmpty());

            click(panel[0], "Add to cart");
            click(panel[0], "Green Plate");
            click(panel[0], "Add to cart");
            assertTrue(findLabel(panel[0], "تمت إضافة") != null);
            click(panel[0], "Clear cart");

            find(panel[0], JSpinner.class).setValue(21);
            click(panel[0], "Add to cart");
            click(panel[0], "Review cart & checkout");
            assertEquals(1, app.orders().size());

            app.driverService().getDrivers().forEach(driver ->
                    driver.setStatus(domain.driver.DriverStatus.BUSY));
            selectFirstOrder(panel[0]);
            click(panel[0], "Assign fastest driver");
            assertFalse(app.assignedDrivers().containsKey(app.orders().get(0)));

            click(panel[0], "Cancel pending");
            selectFirstOrder(panel[0]);
            click(panel[0], "Advance status");
            click(panel[0], "Assign fastest driver");
            click(panel[0], "Record cash payment");
            click(panel[0], "Cancel pending");
            assertEquals(OrderStatus.CANCELLED, app.orders().get(0).getStatus());
        });
    }

    private static Customer customer() {
        return new Customer("C-TEST", "Test Customer", "password", "customer@example.com", "Home", 3.0);
    }

    private static void onEdt(Runnable action) throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(action);
    }

    private static void click(Container root, String label) {
        JButton button = findButton(root, label);
        assertNotNull(button, "Button not found: " + label);
        button.doClick();
    }

    private static <T extends Component> T find(Container root, Class<T> type) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) return type.cast(component);
            if (component instanceof Container child) {
                T nested = find(child, type);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static JButton findButton(Container root, String label) {
        for (Component component : root.getComponents()) {
            if (component instanceof JButton button && label.equals(button.getText())) return button;
            if (component instanceof Container child) {
                JButton nested = findButton(child, label);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static JTable table(Container root) {
        java.util.List<JTable> tables = findTables(root);
        return tables.isEmpty() ? null : tables.get(tables.size() - 1);
    }

    private static java.util.List<JTable> findTables(Container root) {
        java.util.List<JTable> tables = new java.util.ArrayList<>();
        for (Component component : root.getComponents()) {
            if (component instanceof JTable table) tables.add(table);
            if (component instanceof Container child) tables.addAll(findTables(child));
        }
        return tables;
    }

    private static void selectFirstOrder(OrdersPanel panel) {
        JTable orders = table(panel);
        assertNotNull(orders);
        assertTrue(orders.getRowCount() > 0);
        orders.setRowSelectionInterval(0, 0);
    }

    private static javax.swing.JLabel findLabel(Container root, String prefix) {
        for (Component component : root.getComponents()) {
            if (component instanceof javax.swing.JLabel label && label.getText().startsWith(prefix)) return label;
            if (component instanceof Container child) {
                javax.swing.JLabel nested = findLabel(child, prefix);
                if (nested != null) return nested;
            }
        }
        return null;
    }
}
