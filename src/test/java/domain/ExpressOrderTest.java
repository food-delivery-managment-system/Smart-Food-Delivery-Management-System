package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class ExpressOrderTest {

    @Test
    void addsExpressFeeToFoodTotal() {
        Customer customer = new Customer("C1", "Sam", "pw", "sam@example.com", "Main Street", 2.0);
        Restaurant restaurant = new Restaurant("R1", "Grill", true, 5.0, 10.0, List.of());
        MenuItem burger = new MenuItem("M1", "Burger", 20.0, true);

        ExpressOrder order = new ExpressOrder(
                "ORD-E1", customer, restaurant, List.of(new OrderItem(burger, 2)), 5.0);

        assertEquals(5.0, order.getExpressFee());
        assertEquals(45.0, order.getTotalAmount());
    }

    @Test
    void rejectsNegativeExpressFee() {
        Customer customer = new Customer("C1", "Sam", "pw", "sam@example.com", "Main Street", 2.0);
        Restaurant restaurant = new Restaurant("R1", "Grill", true, 5.0, 10.0, List.of());
        MenuItem burger = new MenuItem("M1", "Burger", 20.0, true);

        assertThrows(IllegalArgumentException.class, () -> new ExpressOrder(
                "ORD-E2", customer, restaurant, List.of(new OrderItem(burger, 1)), -1.0));
    }
}
