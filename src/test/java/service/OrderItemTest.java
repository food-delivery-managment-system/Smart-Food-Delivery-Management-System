package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import domain.MenuItem;
import domain.OrderItem;

class OrderItemTest {

	@Test
	void testOrderItemTotalPriceCalculation() {
        // Arrange
        MenuItem menuItem = new MenuItem("M1", "Chicken Meal", 15.0, true);
        OrderItem orderItem = new OrderItem(menuItem, 3);

        // Act
        double totalPrice = orderItem.getTotalPrice();

        // Assert
        assertEquals(menuItem, orderItem.getMenuItem());
        assertEquals(3, orderItem.getQuantity());
        assertEquals(45.0, totalPrice); // 15.0 * 3
    }

}
