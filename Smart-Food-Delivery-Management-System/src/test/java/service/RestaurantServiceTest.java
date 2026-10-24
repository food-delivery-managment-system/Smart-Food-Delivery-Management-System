package service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.MenuItem;
import domain.Restaurant;

class RestaurantServiceTest {

	private RestaurantService restaurantService;

    @BeforeEach
    void setUp() {
        MenuItem availableItem = new MenuItem("I1", "Burger", 10.0, true);
        MenuItem unavailableItem = new MenuItem("I2", "Soup", 5.0, false);

        Restaurant openRest = new Restaurant("R1", "Open Place", true, 10.0, 10.0, Arrays.asList(availableItem, unavailableItem));
        Restaurant closedRest = new Restaurant("R2", "Closed Place", false, 10.0, 10.0, Arrays.asList(availableItem));

        restaurantService = new RestaurantService(Arrays.asList(openRest, closedRest));
    }

    @Test
    void getAvailableRestaurantsReturnsOnlyOpen() {
        // Act
        List<Restaurant> result = restaurantService.getAvailableRestaurants();

        // Assert
        assertEquals(1, result.size());
        assertEquals("R1", result.get(0).getRestaurantId());
    }

    @Test
    void getRestaurantMenuReturnsOnlyAvailableItems() {
        // Act
        List<MenuItem> menu = restaurantService.getRestaurantMenu("R1");

        // Assert
        assertEquals(1, menu.size());
        assertEquals("I1", menu.get(0).getItemId());
    }

}
