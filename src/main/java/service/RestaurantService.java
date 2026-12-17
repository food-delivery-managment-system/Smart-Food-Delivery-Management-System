package service;

import domain.MenuItem;
import domain.Restaurant;
import java.util.List;
import java.util.stream.Collectors;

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

        return restaurant.getMenuItems().stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }
}