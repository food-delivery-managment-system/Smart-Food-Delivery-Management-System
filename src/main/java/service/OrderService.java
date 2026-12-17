package service;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.OrderStatusObserver;

public class OrderService {

    private final OrderStatusObserver statusObserver;

    public OrderService() {
        this(null);
    }

    public OrderService(OrderStatusObserver statusObserver) {
        this.statusObserver = statusObserver;
    }

    public Order placeOrder(Order order) {
        validateOrderBasics(order);
        double deliveryDistanceKm = validateDeliveryDetails(order);
        validateOrderItems(order);
        validateRestaurantRequirements(order, deliveryDistanceKm);

        if (statusObserver != null) {
            order.addStatusObserver(statusObserver);
        }
        return order;
    }

    private void validateOrderBasics(Order order) {
        if (order == null || order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order cannot be null or empty");
        }

        if (order.getCustomer() == null || order.getRestaurant() == null) {
            throw new IllegalArgumentException("Order must have a customer and restaurant");
        }
    }

    private double validateDeliveryDetails(Order order) {
        String deliveryAddress = order.getCustomer().getDeliveryAddress();
        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new IllegalArgumentException("A delivery address is required");
        }

        double deliveryDistanceKm = order.getCustomer().getDistanceToRestaurantKm();
        if (!Double.isFinite(deliveryDistanceKm) || deliveryDistanceKm < 0) {
            throw new IllegalArgumentException("Delivery distance must be a non-negative number");
        }
        return deliveryDistanceKm;
    }

    private void validateOrderItems(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item == null || item.getMenuItem() == null) {
                throw new IllegalArgumentException("Order items must include a menu item");
            }
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Invalid quantity");
            }
            if (!item.getMenuItem().isAvailable()) {
                throw new IllegalArgumentException("Contains unavailable items");
            }
        }
    }

    private void validateRestaurantRequirements(Order order, double deliveryDistanceKm) {
        if (deliveryDistanceKm > order.getRestaurant().getMaxDeliveryDistanceKm()) {
            throw new IllegalStateException("Outside delivery zone");
        }

        double subtotal = order.getItems().stream().mapToDouble(OrderItem::getTotalPrice).sum();
        if (subtotal < order.getRestaurant().getMinOrderValue()) {
            throw new IllegalStateException("Below minimum order value");
        }
    }

    public void updateOrderStatus(Order order, OrderStatus newStatus) {
        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }
        order.transitionTo(newStatus);
    }

    public void cancelOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Cannot cancel order after preparation started");
        }
        order.transitionTo(OrderStatus.CANCELLED);
    }
}
