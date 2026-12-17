package domain;

import java.util.List;

public class StandardOrder extends Order {
    public StandardOrder(String orderId, Customer customer, Restaurant restaurant, List<OrderItem> items) {
        super(orderId, customer, restaurant, items);
    }
}