package service;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;

public class OrderService {

    public Order placeOrder(Order order) {
        if (order == null || order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order cannot be null or empty");
        }

        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Invalid quantity");
            }
            if (!item.getMenuItem().isAvailable()) {
                throw new IllegalArgumentException("Contains unavailable items");
            }
        }

        if (order.getCustomer().getDistanceToRestaurantKm() > order.getRestaurant().getMaxDeliveryDistanceKm()) {
            throw new IllegalStateException("Outside delivery zone");
        }

        double subtotal = order.getItems().stream().mapToDouble(OrderItem::getTotalPrice).sum();
        if (subtotal < order.getRestaurant().getMinOrderValue()) {
            throw new IllegalStateException("Below minimum order value");
        }

        order.setStatus(OrderStatus.PENDING);
        return order;
    }

    public void cancelOrder(Order order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Cannot cancel order after preparation started");
        }
        order.setStatus(OrderStatus.CANCELLED);
    }
}