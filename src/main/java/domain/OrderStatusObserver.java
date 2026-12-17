package domain;

/** Receives notifications after an order makes a valid status transition. */
public interface OrderStatusObserver {
    void onStatusChanged(Order order, OrderStatus previousStatus, OrderStatus currentStatus);
}
