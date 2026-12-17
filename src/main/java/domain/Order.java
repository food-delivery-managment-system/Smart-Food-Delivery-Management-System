package domain;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class Order {
    private String orderId;
    private Customer customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private double totalAmount;
    private OrderStatus status;
    private final List<OrderStatusObserver> statusObservers = new ArrayList<>();

    public Order(String orderId, Customer customer, Restaurant restaurant, List<OrderItem> items) {
        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = items;
        this.status = OrderStatus.PENDING;
        calculateTotal();
    }

    private void calculateTotal() {
        this.totalAmount = items.stream().mapToDouble(OrderItem::getTotalPrice).sum();
    }

    protected void addChargeToTotalAmount(double charge) {
        if (!Double.isFinite(charge) || charge < 0) {
            throw new IllegalArgumentException("Order charge must be a non-negative number");
        }
        totalAmount += charge;
    }

    public String getOrderId() { return orderId; }
    public Customer getCustomer() { return customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public List<OrderItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }

    public void addStatusObserver(OrderStatusObserver observer) {
        OrderStatusObserver requiredObserver = Objects.requireNonNull(observer, "observer is required");
        if (!statusObservers.contains(requiredObserver)) {
            statusObservers.add(requiredObserver);
        }
    }

    public void removeStatusObserver(OrderStatusObserver observer) {
        statusObservers.remove(observer);
    }

    public void transitionTo(OrderStatus nextStatus) {
        if (nextStatus == null) {
            throw new IllegalArgumentException("Next order status is required");
        }
        if (status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Delivered orders cannot be modified");
        }

        boolean validTransition = switch (status) {
            case PENDING -> nextStatus == OrderStatus.CONFIRMED || nextStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> nextStatus == OrderStatus.PREPARING;
            case PREPARING -> nextStatus == OrderStatus.READY;
            case READY -> nextStatus == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> nextStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid order status transition: " + status + " -> " + nextStatus);
        }
        OrderStatus previousStatus = status;
        status = nextStatus;
        for (OrderStatusObserver observer : List.copyOf(statusObservers)) {
            observer.onStatusChanged(this, previousStatus, nextStatus);
        }
    }
}
