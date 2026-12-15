package domain;

import java.time.LocalDateTime;
import java.util.List;

public class ScheduledOrder extends Order {
    private LocalDateTime scheduledDeliveryTime;

    public ScheduledOrder(String orderId, Customer customer, Restaurant restaurant, List<OrderItem> items, LocalDateTime scheduledDeliveryTime) {
        super(orderId, customer, restaurant, items);
        if (scheduledDeliveryTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Scheduled time must be in the future");
        }
        this.scheduledDeliveryTime = scheduledDeliveryTime;
    }

    public LocalDateTime getScheduledDeliveryTime() { return scheduledDeliveryTime; }
}