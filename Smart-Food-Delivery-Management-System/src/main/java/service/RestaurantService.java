package service;
import domain.Restaurant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RestaurantService {
    private List<Restaurant> restaurants = new ArrayList<>();

    public void addRestaurant(Restaurant restaurant) {
        restaurants.add(restaurant);
    }

    public List<Restaurant> getOpenRestaurants() {
        return restaurants.stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }
}
