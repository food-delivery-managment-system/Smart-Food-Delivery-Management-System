package domain;

import java.util.List;
import java.util.stream.Collectors;

public class Restaurant {
    private String restaurantId;
    private String name;
    private boolean isOpen;
    private double maxDeliveryDistanceKm;
    private double minOrderValue;
    private List<MenuItem> menuItems;

    public Restaurant(String restaurantId, String name, boolean isOpen, double maxDeliveryDistanceKm, double minOrderValue, List<MenuItem> menuItems) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.isOpen = isOpen;
        this.maxDeliveryDistanceKm = maxDeliveryDistanceKm;
        this.minOrderValue = minOrderValue;
        this.menuItems = menuItems;
    }

    public String getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }
    public double getMaxDeliveryDistanceKm() { return maxDeliveryDistanceKm; }
    public double getMinOrderValue() { return minOrderValue; }
    public List<MenuItem> getMenuItems() { return menuItems; }

    public List<MenuItem> getAvailableMenuItems() {
        return menuItems.stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }
}