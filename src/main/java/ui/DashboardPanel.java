package ui;

import domain.Customer;
import domain.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/** Testable dashboard content; it composes the existing catalog and services. */
final class DashboardPanel extends JPanel {
    private final SummaryPanel summary;
    private final OrdersPanel orders;
    private final ActivityPanel activity;

    DashboardPanel(AppContext app, User user, Runnable onSignOut) {
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);
        add(createHeader(user, onSignOut), BorderLayout.NORTH);

        summary = new SummaryPanel(app, user);
        orders = new OrdersPanel(app, user, this::refresh);
        activity = new ActivityPanel(app);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Restaurants & menu", orders);
        tabs.addTab("Overview", summary);
        tabs.addTab("Payments & notifications", activity);
        tabs.setFont(tabs.getFont().deriveFont(Font.PLAIN, 13f));
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    private JPanel createHeader(User user, Runnable onSignOut) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.BORDER),
                BorderFactory.createEmptyBorder(16, 22, 16, 22)));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("● ");
        mark.setForeground(UiStyle.ORANGE);
        JLabel name = new JLabel("Smart Food Delivery");
        name.setFont(name.getFont().deriveFont(Font.BOLD, 17f));
        name.setForeground(UiStyle.DARK);
        brand.add(mark);
        brand.add(name);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel greeting = new JLabel("Welcome, " + user.getUsername());
        greeting.setForeground(UiStyle.MUTED);
        JButton logout = UiStyle.secondaryButton("Sign out");
        logout.addActionListener(event -> onSignOut.run());
        right.add(greeting);
        right.add(logout);
        header.add(brand, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void refresh() {
        summary.refresh();
        orders.refresh();
        activity.refresh();
    }

    private static final class SummaryPanel extends JPanel {
        private final AppContext app;
        private final User user;
        private final JLabel orderCount = new JLabel();
        private final JLabel activeCount = new JLabel();
        private final JLabel paymentCount = new JLabel();

        private SummaryPanel(AppContext app, User user) {
            this.app = app;
            this.user = user;
            setLayout(new BorderLayout(0, 18));
            setBackground(UiStyle.BACKGROUND);
            setBorder(BorderFactory.createEmptyBorder(26, 30, 28, 30));
            JLabel heading = new JLabel("Your delivery overview");
            heading.setFont(heading.getFont().deriveFont(Font.BOLD, 23f));
            heading.setForeground(UiStyle.DARK);
            JPanel metrics = new JPanel(new java.awt.GridLayout(1, 3, 14, 0));
            metrics.setOpaque(false);
            metrics.add(metric("Orders", orderCount));
            metrics.add(metric("In progress", activeCount));
            metrics.add(metric("Cash payments", paymentCount));
            JPanel top = new JPanel(new BorderLayout(0, 18));
            top.setOpaque(false);
            top.add(heading, BorderLayout.NORTH);
            top.add(metrics, BorderLayout.CENTER);
            JLabel note = new JLabel("Catalog and delivery data are provided by the current in-memory demo setup.");
            note.setForeground(UiStyle.MUTED);
            note.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 0));
            add(top, BorderLayout.NORTH);
            add(note, BorderLayout.CENTER);
        }

        private JPanel metric(String caption, JLabel value) {
            JPanel panel = new JPanel(new BorderLayout(0, 8));
            panel.setBackground(UiStyle.WHITE);
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiStyle.BORDER),
                    BorderFactory.createEmptyBorder(16, 18, 16, 18)));
            JLabel label = new JLabel(caption);
            label.setForeground(UiStyle.MUTED);
            value.setFont(value.getFont().deriveFont(Font.BOLD, 26f));
            value.setForeground(UiStyle.DARK);
            panel.add(label, BorderLayout.NORTH);
            panel.add(value, BorderLayout.CENTER);
            return panel;
        }

        private void refresh() {
            long count = app.orders().stream().filter(this::belongsToUser).count();
            long active = app.orders().stream().filter(this::belongsToUser)
                    .filter(order -> order.getStatus() != domain.OrderStatus.DELIVERED
                            && order.getStatus() != domain.OrderStatus.CANCELLED).count();
            orderCount.setText(Long.toString(count));
            activeCount.setText(Long.toString(active));
            paymentCount.setText(Integer.toString(app.paymentService().getPayments().size()));
        }

        private boolean belongsToUser(domain.Order order) {
            return user instanceof Customer customer
                    && order.getCustomer().getUserId().equals(customer.getUserId());
        }
    }
}
