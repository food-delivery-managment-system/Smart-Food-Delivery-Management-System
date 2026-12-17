package service;
import integration.OrderDeliveryView;
import integration.OrderAdapter;
import domain.Order;
import domain.OrderStatus;
import domain.OrderStatusObserver;
import notification.Notification;
import notification.NotificationSender;
import notification.SmtpEmailSender;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/** Creates notifications and delegates delivery to a pluggable sender. */
public class NotificationService implements OrderStatusObserver {
    private final NotificationSender sender;
    private final List<Notification> history = new ArrayList<>();
    public NotificationService(NotificationSender sender) {
        if (sender == null) throw new IllegalArgumentException("Notification sender is required");
        this.sender = sender;
    }
    public void notifyDriverAssigned(OrderDeliveryView order, String driverName) {
        if (order == null || driverName == null || driverName.isBlank()) throw new IllegalArgumentException("Order and driver are required");
        send(order.getCustomerEmail(), "Driver assigned to order " + order.getOrderId(),
            "Hello " + safe(order.getCustomerName()) + ", driver " + driverName + " has been assigned to your order.");
    }
    public void notifyOrderPlaced(OrderDeliveryView order) {
        if (order == null) throw new IllegalArgumentException("Order is required");
        send(order.getCustomerEmail(), "We received your order " + order.getOrderId(),
                "Hello " + safe(order.getCustomerName()) + ", we received your order. "
                        + "We will notify you when it is out for delivery.");
    }
    public void notifyOutForDelivery(OrderDeliveryView order) {
        notifyOrderEvent(order, "Your order is out for delivery.");
    }
    public void notifyDelivered(OrderDeliveryView order) {
        notifyOrderEvent(order, "Your order has been delivered.");
    }
    public void notifyOrderStatusChanged(OrderDeliveryView order, String status) {
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Status is required");
        notifyOrderEvent(order, "Your order status is now: " + status + ".");
    }
    @Override
    public void onStatusChanged(Order order, OrderStatus previousStatus, OrderStatus currentStatus) {
        OrderDeliveryView view = new OrderAdapter(order);
        if (currentStatus == OrderStatus.OUT_FOR_DELIVERY) {
            notifyOutForDelivery(view);
        } else if (currentStatus == OrderStatus.DELIVERED) {
            notifyDelivered(view);
        } else {
            notifyOrderStatusChanged(view, currentStatus.name());
        }
    }
    private void notifyOrderEvent(OrderDeliveryView order, String message) {
        if (order == null) throw new IllegalArgumentException("Order is required");
        send(order.getCustomerEmail(), "Order update: " + order.getOrderId(), message);
    }
    private void send(String recipient, String subject, String message) {
        sender.send(recipient, subject, message);
        history.add(new Notification(recipient, subject, message, LocalDateTime.now()));
    }
    private String safe(String name) { return name == null || name.isBlank() ? "Customer" : name; }
    public List<Notification> getHistory() { return Collections.unmodifiableList(history); }
    public boolean isUsingSmtp() { return sender instanceof SmtpEmailSender; }
}
