package domain;

import java.util.List;

public class ExpressOrder extends Order {
    private double expressFee;

    public ExpressOrder(String orderId, Customer customer, Restaurant restaurant, List<OrderItem> items, double expressFee) {
        super(orderId, customer, restaurant, items);
        this.expressFee = expressFee;
        this.totalAmount += expressFee;
    }

    public double getExpressFee() { return expressFee; }
}