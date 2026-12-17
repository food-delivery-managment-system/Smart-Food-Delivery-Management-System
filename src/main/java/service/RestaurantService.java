package service;

import java.util.stream.Collectors;
import domain.MenuItem;
import domain.Restaurant;
import java.util.List;

public class RestaurantService {
    private List<Restaurant> restaurants;

    public RestaurantService(List<Restaurant> restaurants) {
        this.restaurants = restaurants;
    }

    public List<Restaurant> getAvailableRestaurants() {
        return restaurants.stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }

    public List<MenuItem> getRestaurantMenu(String restaurantId) {
        Restaurant restaurant = restaurants.stream()
                .filter(r -> r.getRestaurantId().equals(restaurantId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));

        return restaurant.getAvailableMenuItems();
    }
}