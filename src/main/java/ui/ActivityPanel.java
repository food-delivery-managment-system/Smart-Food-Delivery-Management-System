package ui;

import notification.Notification;
import domain.payment.Payment;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

/** Displays notification history and cash payments recorded by their services. */
final class ActivityPanel extends JPanel {
    private final AppContext app;
    private final DefaultTableModel notifications = model("Time", "Recipient", "Subject", "Message");
    private final DefaultTableModel payments = model("Payment ID", "Order", "Amount", "Method", "Status");

    ActivityPanel(AppContext app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        JTabbedPane records = new JTabbedPane();
        records.addTab("Notifications", tablePanel(new JTable(notifications)));
        records.addTab("Payments", tablePanel(new JTable(payments)));
        add(records, BorderLayout.CENTER);
        refresh();
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private JPanel tablePanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        JLabel note = new JLabel("Notifications are sent through the configured sender; the local fallback writes to the console.");
        note.setForeground(UiStyle.MUTED);
        table.setRowHeight(30);
        table.getTableHeader().setReorderingAllowed(false);
        panel.add(note, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    void refresh() {
        notifications.setRowCount(0);
        for (Notification notification : app.notificationService().getHistory()) {
            notifications.addRow(new Object[]{notification.createdAt(), notification.recipient(),
                    notification.subject(), notification.message()});
        }
        payments.setRowCount(0);
        for (Payment payment : app.paymentService().getPayments()) {
            payments.addRow(new Object[]{payment.getPaymentId(), payment.getOrderId(),
                    String.format("%.2f", payment.getAmount()), payment.getMethod(), payment.getStatus()});
        }
    }
}
