package domain;

import java.util.List;

public class ExpressOrder extends Order {
    private final double expressFee;

    public ExpressOrder(String orderId, Customer customer, Restaurant restaurant, List<OrderItem> items, double expressFee) {
        super(orderId, customer, restaurant, items);
        this.expressFee = expressFee;
        addChargeToTotalAmount(expressFee);
    }

    public double getExpressFee() { return expressFee; }
}
