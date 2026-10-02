package service;

import domain.Restaurant;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RestaurantServiceTest {

    @Test
    public void testGetOpenRestaurants() {
        RestaurantService service = new RestaurantService();
        
        Restaurant r1 = new Restaurant("1", "Pizza Place", true);
        Restaurant r2 = new Restaurant("2", "Burger Joint", false); 
        Restaurant r3 = new Restaurant("3", "Sushi Bar", true);   

        service.addRestaurant(r1);
        service.addRestaurant(r2);
        service.addRestaurant(r3);

        List<Restaurant> openRestaurants = service.getOpenRestaurants();

        assertEquals(2, openRestaurants.size(), "Only open restaurants should be displayed");
        assertTrue(openRestaurants.contains(r1));
        assertFalse(openRestaurants.contains(r2), "Closed restaurants should be hidden");
        assertTrue(openRestaurants.contains(r3));
    }
}
