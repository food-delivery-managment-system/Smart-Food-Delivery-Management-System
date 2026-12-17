package domain;

public class Manager extends User {
    private String restaurantId;

    public Manager(String userId, String username, String password, String email, String restaurantId) {
        super(userId, username, password, email);
        this.restaurantId = restaurantId;
    }

    public String getRestaurantId() { return restaurantId; }
}