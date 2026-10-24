package domain;

public class Customer extends User {
    private String deliveryAddress;
    private double distanceToRestaurantKm;

    public Customer(String userId, String username, String password, String email, String deliveryAddress, double distanceToRestaurantKm) {
        super(userId, username, password, email);
        this.deliveryAddress = deliveryAddress;
        this.distanceToRestaurantKm = distanceToRestaurantKm;
    }

    public String getDeliveryAddress() { return deliveryAddress; }
    public double getDistanceToRestaurantKm() { return distanceToRestaurantKm; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setDistanceToRestaurantKm(double distanceToRestaurantKm) { this.distanceToRestaurantKm = distanceToRestaurantKm; }
}