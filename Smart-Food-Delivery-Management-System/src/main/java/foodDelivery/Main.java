package foodDelivery;

import domain.Customer;
import domain.Restaurant;
import service.AuthService;
import service.RestaurantService;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Testing US1.1: Customer Login
        AuthService authService = new AuthService();
        Customer customer = new Customer("Bailasan", "bailasan@test.com", "123456");
        authService.register(customer);

        System.out.println("=== US1.1: Login Test ===");
        boolean loginSuccess = authService.login("bailasan@test.com", "123456");
        if (loginSuccess) {
            System.out.println("Login Successful! Welcome, Bailasan.");
        } else {
            System.out.println("Login Failed: Invalid credentials.");
        }

        System.out.println();

        // 2. Testing US1.2: View Available Restaurants
        RestaurantService restaurantService = new RestaurantService();
        restaurantService.addRestaurant(new Restaurant("1", "Pizza Palace", true));
        restaurantService.addRestaurant(new Restaurant("2", "Burger King", false));
        restaurantService.addRestaurant(new Restaurant("3", "Damascus Grill", true));

        System.out.println("=== US1.2: Available Open Restaurants ===");
        List<Restaurant> openRestaurants = restaurantService.getOpenRestaurants();
        for (Restaurant r : openRestaurants) {
            System.out.println("- " + r.getName() + " [Status: Open]");
        }
    }
}
