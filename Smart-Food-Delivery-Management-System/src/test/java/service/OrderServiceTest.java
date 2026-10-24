package service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.Customer;
import domain.MenuItem;
import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Restaurant;
import domain.StandardOrder;

class OrderServiceTest {

	private OrderService orderService;
    private Customer customer;
    private Restaurant restaurant;
    private MenuItem validItem;
    private MenuItem unavailableItem;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
        customer = new Customer("C1", "Bailasan", "123", "b@test.com", "Camp", 3.0);
        validItem = new MenuItem("M1", "Burger", 20.0, true);
        unavailableItem = new MenuItem("M2", "Cola", 3.0, false);
        restaurant = new Restaurant("R1", "Grill", true, 5.0, 15.0, Collections.emptyList());
    }

    @Test
    void placeStandardOrderSuccessfully() {
        // Arrange
        List<OrderItem> items = Collections.singletonList(new OrderItem(validItem, 1));
        Order order = new StandardOrder("ORD-1", customer, restaurant, items);

        // Act
        Order placed = orderService.placeOrder(order);

        // Assert
        assertNotNull(placed);
        assertEquals(OrderStatus.PENDING, placed.getStatus());
        assertEquals(20.0, placed.getTotalAmount());
    }

    @Test
    void placeOrderThrowsExceptionForUnavailableItem() {
        // Arrange
        List<OrderItem> items = Collections.singletonList(new OrderItem(unavailableItem, 1));
        Order order = new StandardOrder("ORD-2", customer, restaurant, items);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(order));
    }

    @Test
    void cancelPendingOrderSuccessfully() {
        // Arrange
        List<OrderItem> items = Collections.singletonList(new OrderItem(validItem, 1));
        Order order = new StandardOrder("ORD-3", customer, restaurant, items);
        orderService.placeOrder(order);

        // Act
        orderService.cancelOrder(order);

        // Assert
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

}
