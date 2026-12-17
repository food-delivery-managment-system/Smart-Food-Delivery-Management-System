package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import domain.Manager;

class ManagerTest {

	@Test
	void testManagerCreationAndGetters() {
        // Arrange
        String userId = "MGR-1";
        String username = "AhmadManager";
        String password = "password123";
        String email = "manager@restaurant.com";
        String restaurantId = "R1";

        // Act
        Manager manager = new Manager(userId, username, password, email, restaurantId);

        // Assert
        assertNotNull(manager);
        assertEquals(userId, manager.getUserId());
        assertEquals(username, manager.getUsername());
        assertEquals(password, manager.getPassword());
        assertEquals(email, manager.getEmail());
        assertEquals(restaurantId, manager.getRestaurantId());
    }
}
