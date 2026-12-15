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
    void rejectsAnEmptyOrder() {
        Order order = new StandardOrder("ORD-4", customer, restaurant, Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(order));
    }

    @Test
    void rejectsAnInvalidQuantity() {
        Order order = new StandardOrder("ORD-5", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 0)));

        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(order));
    }

    @Test
    void rejectsAnOrderWithoutADeliveryAddress() {
        customer.setDeliveryAddress("  ");
        Order order = new StandardOrder("ORD-6", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));

        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(order));
    }

    @Test
    void rejectsAnOrderOutsideTheDeliveryZone() {
        customer.setDistanceToRestaurantKm(6.0);
        Order order = new StandardOrder("ORD-7", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));

        assertThrows(IllegalStateException.class, () -> orderService.placeOrder(order));
    }

    @Test
    void rejectsAnOrderBelowTheRestaurantMinimum() {
        MenuItem lowPriceItem = new MenuItem("M3", "Tea", 3.0, true);
        Order order = new StandardOrder("ORD-8", customer, restaurant,
                Collections.singletonList(new OrderItem(lowPriceItem, 1)));

        assertThrows(IllegalStateException.class, () -> orderService.placeOrder(order));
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

    @Test
    void acceptsTheRequiredOrderLifecycle() {
        Order order = new StandardOrder("ORD-10", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));
        orderService.placeOrder(order);

        orderService.updateOrderStatus(order, OrderStatus.CONFIRMED);
        orderService.updateOrderStatus(order, OrderStatus.PREPARING);
        orderService.updateOrderStatus(order, OrderStatus.READY);
        orderService.updateOrderStatus(order, OrderStatus.OUT_FOR_DELIVERY);
        orderService.updateOrderStatus(order, OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void rejectsSkippingAnOrderLifecycleStatus() {
        Order order = new StandardOrder("ORD-11", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));

        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(order, OrderStatus.PREPARING));
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void deliveredOrderCannotChangeStatusAgain() {
        Order order = new StandardOrder("ORD-12", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));
        orderService.updateOrderStatus(order, OrderStatus.CONFIRMED);
        orderService.updateOrderStatus(order, OrderStatus.PREPARING);
        orderService.updateOrderStatus(order, OrderStatus.READY);
        orderService.updateOrderStatus(order, OrderStatus.OUT_FOR_DELIVERY);
        orderService.updateOrderStatus(order, OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(order, OrderStatus.PREPARING));
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void rejectsNullOrderOrStatusUpdates() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(null, OrderStatus.CONFIRMED));

        Order order = new StandardOrder("ORD-13", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(order, null));
    }

    @Test
    void cannotCancelAnOrderAfterPreparationStarts() {
        Order order = new StandardOrder("ORD-9", customer, restaurant,
                Collections.singletonList(new OrderItem(validItem, 1)));
        orderService.updateOrderStatus(order, OrderStatus.CONFIRMED);
        orderService.updateOrderStatus(order, OrderStatus.PREPARING);

        assertThrows(IllegalStateException.class, () -> orderService.cancelOrder(order));
    }

}
