package integration;

import domain.Order;

import java.util.Objects;

/** Adapts the project's Order model to the delivery module's read-only contract. */
public final class OrderAdapter implements OrderDeliveryView {
    private final Order order;

    public OrderAdapter(Order order) {
        this.order = Objects.requireNonNull(order, "order is required");
    }

    @Override
    public String getOrderId() {
        return order.getOrderId();
    }

    @Override
    public double getDeliveryDistanceKm() {
        return order.getCustomer().getDistanceToRestaurantKm();
    }

    @Override
    public int getItemCount() {
        return order.getItems().stream().mapToInt(item -> item.getQuantity()).sum();
    }

    @Override
    public double getFoodSubtotal() {
        return order.getTotalAmount();
    }

    @Override
    public String getCustomerEmail() {
        return order.getCustomer().getEmail();
    }

    @Override
    public String getCustomerName() {
        return order.getCustomer().getUsername();
    }
}
