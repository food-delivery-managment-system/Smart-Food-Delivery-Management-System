package service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import domain.Customer;
import domain.Restaurant;
import domain.ScheduledOrder;

class ScheduledOrderTest {

	@Test
	void testScheduledOrderWithFutureTimeSuccess() {
        // Arrange
        Customer customer = new Customer("C1", "Bailasan", "123", "b@test.com", "Camp", 2.0);
        Restaurant restaurant = new Restaurant("R1", "Rest", true, 5.0, 10.0, Collections.emptyList());
        LocalDateTime futureTime = LocalDateTime.now().plusHours(3);

        // Act
        ScheduledOrder order = new ScheduledOrder("ORD-S1", customer, restaurant, Collections.emptyList(), futureTime);

        // Assert
        assertNotNull(order);
        assertEquals(futureTime, order.getScheduledDeliveryTime());
    }

    @Test
    void testScheduledOrderWithPastTimeThrowsException() {
        // Arrange
        Customer customer = new Customer("C1", "Bailasan", "123", "b@test.com", "Camp", 2.0);
        Restaurant restaurant = new Restaurant("R1", "Rest", true, 5.0, 10.0, Collections.emptyList());
        LocalDateTime pastTime = LocalDateTime.now().minusHours(1);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new ScheduledOrder("ORD-S2", customer, restaurant, Collections.emptyList(), pastTime);
        });
    }

}
