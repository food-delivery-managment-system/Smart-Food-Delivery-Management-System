package service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;

import org.junit.jupiter.api.Test;

import domain.Restaurant;

class RestaurantTest {

	@Test
	void testRestaurantGettersAndSetters() {
        // Arrange
        Restaurant restaurant = new Restaurant("R1", "Al-Quds Grill", false, 10.0, 20.0, Collections.emptyList());

        // Act
        restaurant.setOpen(true);

        // Assert
        assertEquals("R1", restaurant.getRestaurantId());
        assertEquals("Al-Quds Grill", restaurant.getName());
        assertTrue(restaurant.isOpen());
        assertEquals(10.0, restaurant.getMaxDeliveryDistanceKm());
        assertEquals(20.0, restaurant.getMinOrderValue());
        assertNotNull(restaurant.getMenuItems());
    }

}
