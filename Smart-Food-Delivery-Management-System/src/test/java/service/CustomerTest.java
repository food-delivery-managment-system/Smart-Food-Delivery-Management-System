package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import domain.Customer;

class CustomerTest {

	@Test
	void testCustomerGettersAndSetters() {
        // Arrange
        Customer customer = new Customer("C1", "Bailasan", "123", "b@test.com", "Camp Address", 2.0);

        // Act
        customer.setDeliveryAddress("New City Address");
        customer.setDistanceToRestaurantKm(5.5);

        // Assert
        assertEquals("C1", customer.getUserId());
        assertEquals("Bailasan", customer.getUsername());
        assertEquals("123", customer.getPassword());
        assertEquals("b@test.com", customer.getEmail());
        assertEquals("New City Address", customer.getDeliveryAddress());
        assertEquals(5.5, customer.getDistanceToRestaurantKm());
    }

}
